package com.linkvault.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.linkvault.entity.Url;

public interface UrlRepository extends JpaRepository<Url, Long> {

    // save(), findById(), findAll(), delete() come from JpaRepository.
    // Only the search by text needs to be declared here.
    Page<Url> findByOriginalUrlContainingIgnoreCase(String search, Pageable pageable);
}
