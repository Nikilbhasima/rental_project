package com.my_housing.rental_backend.core.complaint.repo;

import com.my_housing.rental_backend.core.complaint.entity.Complaint;
import com.my_housing.rental_backend.core.complaint.entity.ComplaintUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintUpdateRepository extends JpaRepository<ComplaintUpdate, Long> {

    List<ComplaintUpdate> findByComplaintOrderByIdAsc(Complaint complaint);
}
