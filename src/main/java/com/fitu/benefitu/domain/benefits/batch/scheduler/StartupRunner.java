package com.fitu.benefitu.domain.benefits.batch.scheduler;

import com.fitu.benefitu.domain.benefits.batch.service.BatchService;
import com.fitu.benefitu.domain.benefits.entity.Benefits;
import com.fitu.benefitu.domain.benefits.repository.BenefitsRepository;
import com.fitu.benefitu.domain.benefits.service.BenefitsInnerService;
import com.fitu.benefitu.domain.users.entity.Users;
import com.fitu.benefitu.domain.users.repository.UsersRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Profile("init")    // 'init' 프로필로 스프링을 실행할 때만 이 클래스가 활성화
@RequiredArgsConstructor
public class StartupRunner {

    private final BatchService batchService;
    private final BenefitsInnerService benefitsInnerService;
    private final UsersRepository usersRepository;
    private final BenefitsRepository benefitsRepository;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void onApplicationReady() {
        log.info("[StartupRunner] 초기 데이터 수집 배치를 시작합니다.");
        // 1. 공공 데이터 수집 배치 실행
        batchService.batchAll();
        log.info("[StartupRunner] 공공 데이터 수집 완료");

        // 2. 사용자별 신청 가능 혜택 연산 및 저장
        List<Users> users = usersRepository.findAll();
        List<Benefits> benefits = benefitsRepository.findAll();
        log.info("[StartupRunner] 연산 대상 - 사용자: {}명, 혜택: {}건", users.size(), benefits.size());

        benefitsInnerService.updateAllUsersAppliedBenefits(users, benefits);
        log.info("[StartupRunner] 모든 UsersAppliedBenefits 등록을 마쳤습니다.");
    }
}

