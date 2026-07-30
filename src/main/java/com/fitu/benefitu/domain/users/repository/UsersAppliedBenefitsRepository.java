package com.fitu.benefitu.domain.users.repository;

import com.fitu.benefitu.domain.benefits.entity.Benefits;
import com.fitu.benefitu.domain.users.entity.Users;
import com.fitu.benefitu.domain.users.entity.UsersAppliedBenefits;
import com.fitu.benefitu.domain.users.type.ApplyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UsersAppliedBenefitsRepository extends JpaRepository<UsersAppliedBenefits, Long> {

    boolean existsByUserAndBenefit(Users user, Benefits benefit);

    UsersAppliedBenefits findByUserAndBenefit(Users user, Benefits benefit);

    // 혜택(Benefits) 엔티티를 한 번에 조인해서 가져와 N+1 방지
    @Query("SELECT uab FROM UsersAppliedBenefits uab " +
            "JOIN FETCH uab.benefit " +
            "WHERE uab.user = :user")
    List<UsersAppliedBenefits> findByUser(@Param("user") Users user);

    // 혜택(Benefits) 엔티티를 한 번에 조인해서 가져와 N+1 방지
    @Query("SELECT uab FROM UsersAppliedBenefits uab " +
            "JOIN FETCH uab.benefit " +
            "WHERE uab.user = :user AND uab.status = :status")
    List<UsersAppliedBenefits> findByUserAndStatus(@Param("user") Users user, @Param("status") ApplyStatus status);

    List<UsersAppliedBenefits> findByBenefit(Benefits benefit);
}