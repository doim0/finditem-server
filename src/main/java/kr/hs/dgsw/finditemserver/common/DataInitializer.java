package kr.hs.dgsw.finditemserver.common;

import kr.hs.dgsw.finditemserver.item.entity.FoundItem;
import kr.hs.dgsw.finditemserver.item.entity.LostItem;
import kr.hs.dgsw.finditemserver.item.repository.FoundItemRepository;
import kr.hs.dgsw.finditemserver.item.repository.LostItemRepository;
import kr.hs.dgsw.finditemserver.user.entity.User;
import kr.hs.dgsw.finditemserver.user.entity.UserRole;
import kr.hs.dgsw.finditemserver.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            UserRepository userRepository,
            LostItemRepository lostItemRepository,
            FoundItemRepository foundItemRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            User demoUser = userRepository.save(new User(
                    "demo@finditem.com",
                    passwordEncoder.encode("password123"),
                    "데모사용자",
                    UserRole.ROLE_USER
            ));

            User manager = userRepository.save(new User(
                    "manager@finditem.com",
                    passwordEncoder.encode("password123"),
                    "관리자",
                    UserRole.ROLE_ADMIN
            ));

            lostItemRepository.save(new LostItem(
                    demoUser,
                    "검은색 지갑을 잃어버렸습니다",
                    "학생증과 교통카드가 들어있는 검은색 반지갑입니다.",
                    "https://example.com/images/black-wallet.jpg",
                    "학교 급식실",
                    LocalDate.now().minusDays(2)
            ));

            lostItemRepository.save(new LostItem(
                    demoUser,
                    "무선 이어폰 케이스 분실",
                    "흰색 무선 이어폰 충전 케이스를 운동장 근처에서 잃어버렸습니다.",
                    "https://example.com/images/earbuds-case.jpg",
                    "운동장",
                    LocalDate.now().minusDays(1)
            ));

            foundItemRepository.save(new FoundItem(
                    manager,
                    "파란색 우산 습득",
                    "손잡이에 이름표가 없는 파란색 장우산입니다.",
                    "https://example.com/images/blue-umbrella.jpg",
                    "본관 1층",
                    "교무실",
                    LocalDate.now()
            ));

            foundItemRepository.save(new FoundItem(
                    manager,
                    "학생증 습득",
                    "2학년 학생증을 복도에서 발견했습니다.",
                    "https://example.com/images/student-card.jpg",
                    "2층 복도",
                    "분실물 보관함",
                    LocalDate.now().minusDays(1)
            ));
        };
    }
}
