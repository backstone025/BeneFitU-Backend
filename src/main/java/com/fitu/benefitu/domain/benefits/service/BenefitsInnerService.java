package com.fitu.benefitu.domain.benefits.service;

import com.fitu.benefitu.domain.benefits.entity.BenefitTargetConditions;
import com.fitu.benefitu.domain.benefits.entity.Benefits;
import com.fitu.benefitu.domain.benefits.repository.BenefitTargetConditionsRepository;
import com.fitu.benefitu.domain.benefits.repository.BenefitsRepository;
import com.fitu.benefitu.domain.benefits.type.ResidenceType;
import com.fitu.benefitu.domain.benefits.type.SchoolType;
import com.fitu.benefitu.domain.users.entity.Users;
import com.fitu.benefitu.domain.users.entity.UsersAppliedBenefits;
import com.fitu.benefitu.domain.users.errors.UsersException;
import com.fitu.benefitu.domain.users.repository.UsersAppliedBenefitsRepository;
import com.fitu.benefitu.domain.users.type.ApplyStatus;
import com.fitu.benefitu.global.error.exception.GeneralException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class BenefitsInnerService {
    private final BenefitsRepository benefitRepository;
    private final UsersAppliedBenefitsRepository usersAppliedBenefitsRepository;
    private final BenefitTargetConditionsRepository benefitTargetConditionsRepository;

    /**
     * 한 사용자에 대한 업데이트
     */
    public void updateUsersAppliedBenefitsForUser(Users users) {
        List<Benefits> allBenefits = benefitRepository.findAll();
        List<UsersAppliedBenefits> usersAppliedBenefitsList = new ArrayList<>();

        // 1. 루프 밖에서 전체 TargetConditions를 한 번에 조회하여 Map으로 캐싱 (N+1 방지)
        List<BenefitTargetConditions> allTargets = benefitTargetConditionsRepository.findAll();
        log.info("[DEBUG] 전체 타겟 조건 개수: {}", allTargets.size());
        Map<Benefits, BenefitTargetConditions> targetMap = allTargets.stream()
                .collect(Collectors.toMap(BenefitTargetConditions::getBenefit, target -> target, (a, b) -> a));

        // 2. 기존 DB 신청 내역 전체를 한 번에 조회하여 Set으로 메모리 캐싱 (N+1 방지)
        List<UsersAppliedBenefits> appliedBenefits = usersAppliedBenefitsRepository.findAll();
        Set<String> appliedBenefitsKeys = appliedBenefits.stream()
                .map(e -> e.getUser().getId() + "-" + e.getBenefit().getId())
                .collect(Collectors.toSet());

        for (Benefits benefit : allBenefits) {
            // DB 조회 대신 미리 준비한 Map 메모리에서 쏙 꺼내오기
            BenefitTargetConditions target = targetMap.get(benefit);

            if (target == null || !canApplyBenefits(users, target)) {
                continue;
            }

            // DB exists 쿼리 대신 메모리의 Set.contains()로 검증
            String key = users.getId() + "-" + benefit.getId();
            if (appliedBenefitsKeys.contains(key)) {
                continue;
            }

            UsersAppliedBenefits appliedBenefit = new UsersAppliedBenefits(
                    users,
                    benefit,
                    LocalDate.now(),
                    ApplyStatus.NOT_APPLIED
            );
            usersAppliedBenefitsList.add(appliedBenefit);

        }
        log.info("[DEBUG] 최종 저장될 UsersAppliedBenefits 개수: {}", usersAppliedBenefitsList.size());
        usersAppliedBenefitsRepository.saveAll(usersAppliedBenefitsList);

        usersAppliedBenefitsRepository.flush();
    }

    /**
     * 배치 혹은 전체 업데이트 시 사용 (N+1 쿼리 최적화 버전)
     **/
    public void updateAllUsersAppliedBenefits(List<Users> allUsers, List<Benefits> allBenefits) {
        List<UsersAppliedBenefits> usersAppliedBenefitsList = new ArrayList<>();

        // 1. 루프 밖에서 전체 TargetConditions를 한 번에 조회하여 Map으로 캐싱 (N+1 방지)
        List<BenefitTargetConditions> allTargets = benefitTargetConditionsRepository.findAll();
        log.info("[DEBUG] 전체 타겟 조건 개수: {}", allTargets.size());
        Map<Benefits, BenefitTargetConditions> targetMap = allTargets.stream()
                .collect(Collectors.toMap(BenefitTargetConditions::getBenefit, target -> target, (a, b) -> a));

        // 2. 기존 DB 신청 내역 전체를 한 번에 조회하여 Set으로 메모리 캐싱 (N+1 방지)
        List<UsersAppliedBenefits> appliedBenefits = usersAppliedBenefitsRepository.findAll();
        Set<String> appliedBenefitsKeys = appliedBenefits.stream()
                .map(e -> e.getUser().getId() + "-" + e.getBenefit().getId())
                .collect(Collectors.toSet());


        for (Users user : allUsers) {
            for (Benefits benefit : allBenefits) {
                BenefitTargetConditions target = targetMap.get(benefit);

                if (target == null || !canApplyBenefits(user, target)) {
                    continue;
                }

                // DB exists 쿼리 대신 메모리의 Set.contains()로 검증
                String key = user.getId() + "-" + benefit.getId();
                if (appliedBenefitsKeys.contains(key)) {
                    continue;
                }

                UsersAppliedBenefits appliedBenefit = new UsersAppliedBenefits(
                        user,
                        benefit,
                        LocalDate.now(),
                        ApplyStatus.NOT_APPLIED
                );
                usersAppliedBenefitsList.add(appliedBenefit);
            }
        }
        log.info("[DEBUG] 최종 저장될 UsersAppliedBenefits 개수: {}", usersAppliedBenefitsList.size());
        usersAppliedBenefitsRepository.saveAll(usersAppliedBenefitsList);

        usersAppliedBenefitsRepository.flush();
    }

    /**
     * 사용자가 직접 특정 혜택 하나를 신청할 때 사용하는 단건 메서드
     **/
    public UsersAppliedBenefits createUsersAppliedBenefits(Users users, Benefits benefits) {
        BenefitTargetConditions target = benefitTargetConditionsRepository.findByBenefit(benefits);

        if (target == null || !canApplyBenefits(users, target)) {
            throw new GeneralException(UsersException.INVALID_INFO_BAD_REQUEST);
        }

        if (usersAppliedBenefitsRepository.existsByUserAndBenefit(users, benefits)) {
            throw new GeneralException(UsersException.ALREADY_INSERTED_CONFLICT);
        }

        UsersAppliedBenefits usersAppliedBenefits = new UsersAppliedBenefits(
                users,
                benefits,
                LocalDate.now(),
                ApplyStatus.NOT_APPLIED
        );

        return usersAppliedBenefitsRepository.save(usersAppliedBenefits);
    }

    // 단건 루프 지연 대신 deleteAllInBatch를 사용하여 단 한 번의 쿼리로 삭제 성능 업그레이드
    public void deleteAllUsersAppliedBenefitsByUsers(Users users) {
        List<UsersAppliedBenefits> usersAppliedBenefits = usersAppliedBenefitsRepository.findByUser(users);
        usersAppliedBenefitsRepository.deleteAllInBatch(usersAppliedBenefits);
    }

    public void deleteAllUsersAppliedBenefitsByBenefits(Benefits benefits) {
        List<UsersAppliedBenefits> usersAppliedBenefits = usersAppliedBenefitsRepository.findByBenefit(benefits);
        usersAppliedBenefitsRepository.deleteAllInBatch(usersAppliedBenefits);
    }

    private boolean canApplyBenefits(Users users, BenefitTargetConditions target) {
        // 학교 검증
        SchoolType userSchool = SchoolType.getSchoolTypeBySchoolName(users.getSchoolName());
        if (userSchool == null) return false;

        if (!target.getSchoolType().equals(SchoolType.STANDARD)) {
            if (!userSchool.equals(target.getSchoolType())) return false;
        }

        // 학과 검증
        SchoolType.Department userDepartment = SchoolType.getDepartmentByDepartmentName(users.getDepartment());
        if (userDepartment == null) return false;

        if (!target.getDepartmentType().equals(SchoolType.STANDARD.getDepartmentByCode("0011009"))) {
            if (!userDepartment.equals(target.getDepartmentType())) return false;
        }

        // 학년 검증
        if (target.getGrade() > users.getGrade()) return false;

        // 나이(생년월일) 검증
        LocalDate maxBirthDay = LocalDate.now().minusYears(target.getMinAge());
        LocalDate minBirthDay = LocalDate.now().minusYears(target.getMaxAge() + 1).plusDays(1);

        if (users.getBirthDate().isBefore(minBirthDay) || users.getBirthDate().isAfter(maxBirthDay)) {
            return false;
        }

        // 거주지역 검증
        ResidenceType usersResidence = ResidenceType.getResidenceTypeByResidenceName(users.getResidence());
        if (usersResidence == null) return false;

        if (!target.getResidenceType().equals(usersResidence)) return false;

        // 모든 가드 조건(Guard Clause)을 무사히 통과했다면 true
        return true;
    }
}