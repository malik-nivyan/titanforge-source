package com.titanforge.gym.controller;

import com.titanforge.gym.dto.FavoriteGymItem;
import com.titanforge.gym.model.FavoriteGym;
import com.titanforge.gym.model.Gym;
import com.titanforge.gym.model.PlatformMember;
import com.titanforge.gym.repository.FavoriteGymRepository;
import com.titanforge.gym.repository.GymRepository;
import com.titanforge.gym.repository.PlatformMemberRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

// Requires ROLE_MEMBER (see SecurityConfig). Same identity pattern as
// SubscriptionController/CheckInController - the member comes from the
// JWT, never from anything the client sends.
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteGymRepository favoriteRepository;
    private final GymRepository gymRepository;
    private final PlatformMemberRepository memberRepository;

    public FavoriteController(FavoriteGymRepository favoriteRepository,
                              GymRepository gymRepository,
                              PlatformMemberRepository memberRepository) {
        this.favoriteRepository = favoriteRepository;
        this.gymRepository = gymRepository;
        this.memberRepository = memberRepository;
    }

    @GetMapping("/me")
    public List<FavoriteGymItem> myFavorites(Principal principal) {
        PlatformMember member = currentMember(principal);

        return favoriteRepository.findByMemberIdOrderBySavedAtDesc(member.getMemberId()).stream()
                .map(fav -> {
                    Gym gym = gymRepository.findById(fav.getGymId()).orElse(null);
                    return new FavoriteGymItem(
                            fav.getGymId(),
                            gym != null ? gym.getName() : "Unknown Gym",
                            gym != null ? gym.getCity() : "",
                            fav.getSavedAt()
                    );
                })
                .collect(Collectors.toList());
    }

    @GetMapping("/me/ids")
    public List<Integer> myFavoriteIds(Principal principal) {
        PlatformMember member = currentMember(principal);
        return favoriteRepository.findByMemberIdOrderBySavedAtDesc(member.getMemberId()).stream()
                .map(FavoriteGym::getGymId)
                .collect(Collectors.toList());
    }

    @PostMapping("/{gymId}")
    public ResponseEntity<?> addFavorite(@PathVariable Integer gymId, Principal principal) {
        PlatformMember member = currentMember(principal);

        if (!gymRepository.existsById(gymId)) {
            return ResponseEntity.badRequest().body("That gym doesn't exist.");
        }

        // Idempotent - if it's already saved, just confirm rather than duplicate
        if (!favoriteRepository.existsByMemberIdAndGymId(member.getMemberId(), gymId)) {
            FavoriteGym fav = FavoriteGym.builder()
                    .memberId(member.getMemberId())
                    .gymId(gymId)
                    .savedAt(LocalDateTime.now())
                    .build();
            favoriteRepository.save(fav);
        }

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{gymId}")
    public ResponseEntity<?> removeFavorite(@PathVariable Integer gymId, Principal principal) {
        PlatformMember member = currentMember(principal);

        favoriteRepository.findByMemberIdAndGymId(member.getMemberId(), gymId)
                .ifPresent(favoriteRepository::delete);

        return ResponseEntity.noContent().build();
    }

    private PlatformMember currentMember(Principal principal) {
        return memberRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Member not found for token."));
    }
}