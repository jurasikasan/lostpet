package com.lostpet.backend.image;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;

public interface ImageRepository
        extends CrudRepository<Image, Long>,
        PagingAndSortingRepository<Image, Long> {

    Page<Image> findAllByRequestId(Pageable pageable, final Long requestId);

    Image findFirstByRequestId(final Long requestId);

    Page<Image> findAllByReportId(Pageable pageable, final Long reportId);

    List<Image> findAllByStatus(final Short status);

    Image findFirstByReportId(final Long reportId);
}
