package com.lostpet.backend.report;

import com.lostpet.backend.DateUtils;
import com.lostpet.backend.FileUtils;
import com.lostpet.backend.image.Image;
import com.lostpet.backend.image.ImageDTO;
import com.lostpet.backend.image.ImageMapper;
import com.lostpet.backend.image.ImageRepository;
import com.lostpet.backend.kafka.KafkaProducer;
import com.lostpet.backend.pet.Pet;
import com.lostpet.backend.pet.PetMapper;
import com.lostpet.backend.pet.PetRepository;
import com.lostpet.backend.pet.SimilarPetDTO;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.security.Principal;
import java.text.ParseException;
import java.util.Date;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@RestController
@CrossOrigin(exposedHeaders = "Location")
@RequestMapping("/reports")
class ReportController {
    private final ReportRepository reportRepository;
    private final ImageRepository imageRepository;
    private final PetRepository petRepository;
    private final com.lostpet.backend.AwsService awsService;
    private final KafkaProducer kafkaProducer;

    @Value("${app.storage.bucket}")
    private String bucketName;

    @Value("${app.storage.public-url}")
    private String storagePublicUrl;

    @Value("${app.storage.internal-url}")
    private String storageInternalUrl;

    @GetMapping("/{id}")
    private ResponseEntity<ReportDTO> findById(@PathVariable Long id, Principal principal) {
        Report report = findReport(id, principal);
        if (report != null) {
            ReportDTO response = ReportMapper.toDTO(report);
            Image image = imageRepository.findFirstByReportId(id);
            if (image != null) {
                response.setThumbnail(image.getThumbnail());
            }
            Pet p = petRepository.findFirstByImageId(image.getId());
            if (p != null) {
                List<SimilarPetDTO> lost = petRepository.findSimilarPetsLostBefore(p.getId(), 5, 20_000).stream().map(PetMapper::toApiDTO).toList();
                List<SimilarPetDTO> found = petRepository.findSimilarPetsFound(p.getId(), 5, 20_000).stream().map(PetMapper::toApiDTO).toList();
                response.setSuggestionsLost(lost);
                response.setSuggestionsFound(found);
            }
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.notFound().build();
        }
    }


    @PostMapping
    private ResponseEntity<Void> create(@RequestBody ReportDTO reportDTO, UriComponentsBuilder ucb, Principal principal) {
        Date now = new Date();
        Report report = ReportMapper.toEntity(reportDTO);
        report.setId(null);
        report.setCreatedAt(now);
        if (report.getReportedAt() == null)
            report.setReportedAt(now);
        Report saved = reportRepository.save(report);
        URI locationOfNew = ucb
                .path("reports/{id}")
                .buildAndExpand(saved.getId())
                .toUri();
        return ResponseEntity.created(locationOfNew).build();
    }

    @GetMapping
    private ResponseEntity<Page<ReportDTO>> findAll(
            @PageableDefault(value = 12, page = 0) Pageable pageable,
            @RequestParam(required = false, name = "date_from") String dateFromParam,
            @RequestParam(required = false, name = "center_lat") String centerLat,//Double
            @RequestParam(required = false, name = "center_lon") String centerLon,//Double
            @RequestParam(required = false, name = "distance") String distance,//int
            Principal principal) {
        var pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), pageable.getSortOr(Sort.by(Sort.Direction.DESC, "id")));
        Date dateFrom = null;
        try {
            dateFrom = dateFromParam == null ? null : DateUtils.ISO_DATE_FORMAT.parse(dateFromParam);
        } catch (ParseException e) {
            log.error("Can't parse", e);
        }
        Specification<Report> spec = Specification.where(null);
        if (dateFrom != null) {
            spec = spec.and(ReportSpecification.reportedAtGreaterOrEqualsTo(dateFrom));
        }
        if (centerLat != null && centerLon != null && distance != null) {
            double latitude = Double.parseDouble(centerLat);
            double longitude = Double.parseDouble(centerLon);
            int meters = Integer.parseInt(distance);
            spec = spec.and(ReportSpecification.withinDistance(latitude, longitude, meters));
        }
        Page<Report> page = reportRepository.findAll(spec, pageRequest);

        Page<ReportDTO> dtoPage = page.map(ReportMapper::toDTO);
        dtoPage.forEach(it -> {
            Image image = imageRepository.findFirstByReportId(it.getId());
            if (image != null) {
                it.setThumbnail(image.getThumbnail());
            }
        });
        return ResponseEntity.ok(dtoPage);
    }

    @PutMapping("/{id}")
    private ResponseEntity<Void> put(@PathVariable Long id, @RequestBody ReportDTO update, Principal principal) {
        Report report = findReport(id, principal);
        if (report != null) {
            Report updated = ReportMapper.toEntity(update);
            updated.setId(id);
            reportRepository.save(updated);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }


    @DeleteMapping("/{id}")
    private ResponseEntity<Void> deleteRequest(@PathVariable Long id, Principal principal) {
        // TODO rm images
        reportRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{reportId}/images")
    @SneakyThrows(IOException.class)
    public ResponseEntity<Void> attachImage(
            @PathVariable Long reportId,
            @RequestParam("file") MultipartFile file,
            Principal principal,
            UriComponentsBuilder ucb
    ) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        Report report = findReport(reportId, principal);
        if (report == null) {
            return ResponseEntity.notFound().build();
        }
        String fileName = FileUtils.getNameForS3(file.getOriginalFilename());
        String mediaFileName = "media/" + fileName;
        String thumbnailFileName = "thumb/" + fileName;
        String contentType = file.getContentType();
        long fileSize = file.getSize();
        InputStream inputStream = file.getInputStream();
        awsService.uploadFile(bucketName, mediaFileName, fileSize, contentType, inputStream);
        Image image = new Image();
        image.setId(null);
        image.setReportId(report.getId());
        image.setLat(report.getLat());
        image.setLon(report.getLon());
        image.setOriginalFile(storagePublicUrl + "/" + mediaFileName);
        image.setThumbnail(storagePublicUrl + "/" + thumbnailFileName);
        image.setCreatedAt(new Date());
        Image savedImage = imageRepository.save(image);
        URI locationOfNew = ucb
                .path("/{reportId}/images/{id}")
                .buildAndExpand(report.getId(), savedImage.getId())
                .toUri();
        kafkaProducer.sendMessage(
                "image-created",
                savedImage.getId().toString(),
                com.lostpet.backend.kafka.ImageDTO.builder()
                        .id(savedImage.getId())
                        .file(storageInternalUrl + "/" + mediaFileName)
                        .build()
        );
        return ResponseEntity.created(locationOfNew).build();
    }

    @GetMapping("/{reportId}/images")
    private ResponseEntity<List<ImageDTO>> findAll(
            Pageable pageable,
            @PathVariable Long reportId,
            Principal principal
    ) {
        Report report = findReport(reportId, principal);
        if (report == null) {
            return ResponseEntity.notFound().build();
        }
        Page<Image> page = imageRepository.findAllByReportId(
                PageRequest.of(
                        pageable.getPageNumber(),
                        pageable.getPageSize(),
                        pageable.getSortOr(Sort.by(Sort.Direction.ASC, "id"))
                ), reportId);
        Page<ImageDTO> dtoPage = page.map(ImageMapper::toDTO);
        return ResponseEntity.ok(dtoPage.getContent());
    }

    private Report findReport(Long id, Principal principal) {
        return reportRepository.findById(id).orElse(null);
    }
}