package com.lostpet.backend.report;


import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

interface ReportRepository
        extends CrudRepository<Report, Long>,
        PagingAndSortingRepository<Report, Long>,
        JpaSpecificationExecutor<Report> {
}
