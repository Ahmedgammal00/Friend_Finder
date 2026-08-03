package com.friendfinder.user.seed;

import com.friendfinder.user.model.AppUser;
import com.friendfinder.post.model.Friendship;
import com.friendfinder.post.repository.FriendshipRepository;
import com.friendfinder.user.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Stream;

@Component
@Profile("!test")
@RequiredArgsConstructor
public class DemoUserSeeder implements CommandLineRunner {

    private static final String DEMO_PASSWORD = "FriendFinder@123";

    private final AppUserRepository userRepository;
    private final FriendshipRepository friendshipRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        allSeedUsers().forEach(demoUser -> {
            userRepository.findByUsernameIgnoreCase(demoUser.username()).ifPresentOrElse(existingUser -> {
                if (existingUser.getProfilePhotoUrl() == null || existingUser.getProfilePhotoUrl().isBlank()) {
                    existingUser.setProfilePhotoUrl(demoUser.profilePhotoUrl());
                    userRepository.save(existingUser);
                }
            }, () -> {
                if (userRepository.existsByEmailIgnoreCase(demoUser.email())) {
                    return;
                }
                AppUser newUser = new AppUser(
                        demoUser.username(),
                        demoUser.email(),
                        passwordEncoder.encode(DEMO_PASSWORD),
                        demoUser.fullName()
                );
                newUser.setProfilePhotoUrl(demoUser.profilePhotoUrl());
                userRepository.save(newUser);
            });
        });
        createDemoFriendships();
    }

    private void createDemoFriendships() {
        List<AppUser> accountOwners = List.of("ahmed", "fahd").stream()
                .map(userRepository::findByUsernameIgnoreCase)
                .flatMap(java.util.Optional::stream)
                .toList();

        if (accountOwners.isEmpty()) {
            return;
        }

        demoUsers().stream()
                .map(demoUser -> userRepository.findByUsernameIgnoreCase(demoUser.username()))
                .flatMap(java.util.Optional::stream)
                .forEach(demoUser -> accountOwners.forEach(accountOwner -> linkAsFriends(accountOwner, demoUser)));
    }

    private void linkAsFriends(AppUser firstUser, AppUser secondUser) {
        if (firstUser.getUserId().equals(secondUser.getUserId())) {
            return;
        }

        AppUser userOne = firstUser.getUserId() < secondUser.getUserId() ? firstUser : secondUser;
        AppUser userTwo = userOne == firstUser ? secondUser : firstUser;
        friendshipRepository.findBetween(userOne.getUserId(), userTwo.getUserId())
                .orElseGet(() -> friendshipRepository.save(new Friendship(userOne, userTwo)));
    }

    private List<DemoUser> demoUsers() {
        return List.of(
                new DemoUser("sarah.clark", "sarah.clark@friendfinder.local", "Sarah Clark", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=240&q=80"),
                new DemoUser("khaled.mostafa", "khaled.mostafa@friendfinder.local", "Khaled Mostafa", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=240&q=80"),
                new DemoUser("nour.ahmed", "nour.ahmed@friendfinder.local", "Nour Ahmed", "https://images.unsplash.com/photo-1488426862026-3ee34a7d66df?auto=format&fit=crop&w=240&q=80"),
                new DemoUser("youssef.ali", "youssef.ali@friendfinder.local", "Youssef Ali", "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=240&q=80"),
                new DemoUser("mariam.hassan", "mariam.hassan@friendfinder.local", "Mariam Hassan", "https://images.unsplash.com/photo-1504593811423-6dd665756598?auto=format&fit=crop&w=240&q=80"),
                new DemoUser("omar.salem", "omar.salem@friendfinder.local", "Omar Salem", "https://images.unsplash.com/photo-1531123897727-8f129e1688ce?auto=format&fit=crop&w=240&q=80"),
                new DemoUser("salma.adel", "salma.adel@friendfinder.local", "Salma Adel", "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=240&q=80"),
                new DemoUser("karim.essam", "karim.essam@friendfinder.local", "Karim Essam", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=240&q=80"),
                new DemoUser("layla.mohamed", "layla.mohamed@friendfinder.local", "Layla Mohamed", "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=240&q=80"),
                new DemoUser("amr.elsayed", "amr.elsayed@friendfinder.local", "Amr ElSayed", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=240&q=80")
        );
    }

    private List<DemoUser> suggestionUsers() {
        return List.of(
                new DemoUser("hany.samir", "hany.samir@friendfinder.local", "Hany Samir", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=240&q=80"),
                new DemoUser("jana.emad", "jana.emad@friendfinder.local", "Jana Emad", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=240&q=80"),
                new DemoUser("tarek.nabil", "tarek.nabil@friendfinder.local", "Tarek Nabil", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=240&q=80"),
                new DemoUser("maya.ashraf", "maya.ashraf@friendfinder.local", "Maya Ashraf", "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=240&q=80"),
                new DemoUser("seif.adel", "seif.adel@friendfinder.local", "Seif Adel", "https://images.unsplash.com/photo-1531123897727-8f129e1688ce?auto=format&fit=crop&w=240&q=80")
        );
    }

    private List<DemoUser> allSeedUsers() {
        return Stream.concat(demoUsers().stream(), suggestionUsers().stream()).toList();
    }

    private record DemoUser(String username, String email, String fullName, String profilePhotoUrl) {
    }
}
