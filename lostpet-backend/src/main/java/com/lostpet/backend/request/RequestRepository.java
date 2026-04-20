package com.lostpet.backend.request;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;

interface RequestRepository
        extends JpaRepository<Request, Long>,
        PagingAndSortingRepository<Request, Long>,
        JpaSpecificationExecutor<Request> {
}
