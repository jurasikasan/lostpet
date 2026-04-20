package com.lostpet.backend.request;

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
@RequestMapping("/requests")
class RequestController {
    private final RequestRepository requestRepository;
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
    private ResponseEntity<RequestDTO> findById(@PathVariable Long id, Principal principal) {
        Request request = findrequest(id, principal);
        if (request != null) {
            RequestDTO response = RequestMapper.toResponse(request);
            Image image = imageRepository.findFirstByRequestId(id);
            if (image != null) {
                response.setThumbnail(image.getThumbnail());
            }
            Pet p = petRepository.findFirstByImageId(image.getId());
            if (p != null) {
                List<SimilarPetDTO> lost = petRepository.findSimilarPetsLost(p.getId(), 5, 200_000).stream().map(PetMapper::toApiDTO).toList();
                List<SimilarPetDTO> found = petRepository.findSimilarPetsFoundAfter(p.getId(), 5, 200_000).stream().map(PetMapper::toApiDTO).toList();
                response.setSuggestionsLost(lost);
                response.setSuggestionsFound(found);
            }
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    private ResponseEntity<Void> createRequest(@RequestBody RequestDTO requestDTO, UriComponentsBuilder ucb, Principal principal) {
        Date now = new Date();
        Request request = RequestMapper.toEntity(requestDTO);
        request.setId(null);
        request.setStatus(Status.NEW.name());
        request.setResolution(null);
        request.setCreatedAt(now);
        if (request.getReportedAt() == null)
            request.setReportedAt(now);
        request.setClosedAt(null);
        Request savedrequest = requestRepository.save(request);
        URI locationOfNewRequest = ucb.path("requests/{id}").buildAndExpand(savedrequest.getId()).toUri();
        return ResponseEntity.created(locationOfNewRequest).build();
    }

    @GetMapping
    private ResponseEntity<Page<RequestDTO>> findAll(
            @PageableDefault(value = 12, page = 0) Pageable pageable,
            @RequestParam(required = false, name = "date_from") String dateFromParam,
            @RequestParam(required = false, name = "status") String status,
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
        Specification<Request> spec = Specification.where(null);
        if (dateFrom != null) {
            spec = spec.and(RequestSpecification.reportedAtGreaterOrEqualsTo(dateFrom));
        }
        if (status != null) {
            spec = spec.and(RequestSpecification.statusEquals(status));
        }
        if (centerLat != null && centerLon != null && distance != null) {
            double latitude = Double.parseDouble(centerLat);
            double longitude = Double.parseDouble(centerLon);
            int meters = Integer.parseInt(distance);
            spec = spec.and(RequestSpecification.withinDistance(latitude, longitude, meters));
        }
        Page<Request> page = requestRepository.findAll(spec, pageRequest);
        Page<RequestDTO> dtoPage = page.map(RequestMapper::toResponse);
        dtoPage.forEach(it -> {
            Image image = imageRepository.findFirstByRequestId(it.getId());
            if (image != null) {
                it.setThumbnail(image.getThumbnail());
            }
        });
        return ResponseEntity.ok(dtoPage);
    }

    @PutMapping("/{requestedId}")
    private ResponseEntity<Void> putRequest(@PathVariable Long requestedId, @RequestBody RequestDTO requestUpdate, Principal principal) {
        Request request = findrequest(requestedId, principal);
        if (request != null) {
            Request updatedrequest = RequestMapper.toEntity(requestUpdate);
            updatedrequest.setId(requestedId);
            requestRepository.save(updatedrequest);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{requestedId}")
    private ResponseEntity<Void> deleteRequest(@PathVariable Long requestedId, Principal principal) {
        // TODO rm images
        requestRepository.deleteById(requestedId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{requestedId}/images")
    @SneakyThrows(IOException.class)
    public ResponseEntity<Void> attachImage(@PathVariable Long requestedId, @RequestParam("file") MultipartFile file, Principal principal, UriComponentsBuilder ucb) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        Request request = findrequest(requestedId, principal);
        if (request == null) {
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
        image.setRequestId(request.getId());
        image.setLat(request.getLat());
        image.setLon(request.getLon());
        image.setOriginalFile(storagePublicUrl + "/" + mediaFileName);
        image.setThumbnail(storagePublicUrl + "/" + thumbnailFileName);
        image.setCreatedAt(new Date());
        Image savedImage = imageRepository.save(image);
        URI locationOfNewRequest = ucb
                .path("/{requestId}/images/{id}")
                .buildAndExpand(request.getId(), savedImage.getId())
                .toUri();
        kafkaProducer.sendMessage(
                "image-created",
                savedImage.getId().toString(),
                com.lostpet.backend.kafka.ImageDTO.builder()
                        .id(savedImage.getId())
                        .file(storageInternalUrl + "/" + mediaFileName)
                        .build()
        );
        return ResponseEntity.created(locationOfNewRequest).build();
    }

    @GetMapping("/{requestedId}/images")
    private ResponseEntity<List<ImageDTO>> findAll(Pageable pageable, @PathVariable Long requestedId, Principal principal) {
        Request request = findrequest(requestedId, principal);
        if (request == null) {
            return ResponseEntity.notFound().build();
        }
        Page<Image> page = imageRepository.findAllByRequestId(PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), pageable.getSortOr(Sort.by(Sort.Direction.ASC, "id"))), requestedId);
        Page<ImageDTO> dtoPage = page.map(ImageMapper::toDTO);
        return ResponseEntity.ok(dtoPage.getContent());
    }

    private Request findrequest(Long requestedId, Principal principal) {
        return requestRepository.findById(requestedId).orElse(null);
    }
}
