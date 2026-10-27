
package com.nearus.nearus_api.service;

import com.nearus.nearus_api.auth.entity.User;
import com.nearus.nearus_api.auth.repository.UserRepository;
import com.nearus.nearus_api.dto.DiscoverUsersPageResponse;
import com.nearus.nearus_api.auth.entity.UserBlock;
import com.nearus.nearus_api.auth.repository.UserBlockRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@DataJpaTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:nearus_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.flyway.enabled=false",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Import(UserDiscoveryService.class)
class UserDiscoveryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
private UserBlockRepository userBlockRepository;

    @Autowired
    private UserDiscoveryService userDiscoveryService;

    @Test
    void shouldDiscoverOtherUsersButExcludeCurrentUser() {
        User currentUser = new User(
                "current", "current@example.com", "hash1");

        User otherUser = new User(
                "alex", "alex@example.com", "hash2");

        userRepository.save(currentUser);
        userRepository.save(otherUser);
        userRepository.flush();

        DiscoverUsersPageResponse result =
                userDiscoveryService.discoverUsers(
                        currentUser.getId(), 0, 20);

        assertEquals(1, result.users().size());
        assertEquals("alex", result.users().get(0).nickname());
        assertEquals(1, result.totalElements());
        assertEquals(1, result.totalPages());
    }

    @Test
    void shouldReturnEmptyResultsWhenNoOtherUsersExist() {
        User currentUser = new User(
                "current", "current@example.com", "hash1");

        userRepository.save(currentUser);
        userRepository.flush();

        DiscoverUsersPageResponse result =
                userDiscoveryService.discoverUsers(
                        currentUser.getId(), 0, 20);

        assertEquals(0, result.users().size());
        assertEquals(0, result.totalElements());
        assertEquals(0, result.totalPages());
    }

    @Test
void shouldExcludeUsersWhenEitherUserHasBlockedTheOther() {
    User currentUser = new User(
            "current", "current@example.com", "hash1");

    User blockedByCurrentUser = new User(
            "blocked", "blocked@example.com", "hash2");

    User whoBlockedCurrentUser = new User(
            "blocker", "blocker@example.com", "hash3");

    User normalUser = new User(
            "alex", "alex@example.com", "hash4");

    userRepository.save(currentUser);
    userRepository.save(blockedByCurrentUser);
    userRepository.save(whoBlockedCurrentUser);
    userRepository.save(normalUser);
    userRepository.flush();

    userBlockRepository.save(
            new UserBlock(currentUser.getId(), blockedByCurrentUser.getId()));

    userBlockRepository.save(
            new UserBlock(whoBlockedCurrentUser.getId(), currentUser.getId()));

    userBlockRepository.flush();

    DiscoverUsersPageResponse result =
            userDiscoveryService.discoverUsers(currentUser.getId(), 0, 20);

    assertEquals(1, result.users().size());
    assertEquals("alex", result.users().get(0).nickname());
    assertEquals(1, result.totalElements());
    assertEquals(1, result.totalPages());
}


@Test
void shouldExcludeUsersWhoDisabledDiscoverability() {
    User currentUser = new User(
        "current", "current@example.com", "hash1");

    User hiddenUser = new User(
        "hidden", "hidden@example.com", "hash2");

    User visibleUser = new User(
        "alex", "alex@example.com", "hash3");

    userRepository.save(currentUser);
    userRepository.save(hiddenUser);
    userRepository.save(visibleUser);
    userRepository.flush();

    hiddenUser.setDiscoverable(false);
    userRepository.saveAndFlush(hiddenUser);

    DiscoverUsersPageResponse result =
        userDiscoveryService.discoverUsers(
            currentUser.getId(), 0, 20);

    assertEquals(1, result.users().size());
    assertEquals("alex", result.users().get(0).nickname());
    assertEquals(1, result.totalElements());
    assertEquals(1, result.totalPages());
}

@Test
void shouldReturnUsersAcrossMultiplePagesWithoutDuplicates() {
    User currentUser = new User(
        "current", "current@example.com", "hash1");
    User alex = new User(
        "alex", "alex@example.com", "hash2");
    User batman = new User(
        "batman", "batman@example.com", "hash3");
    User charlie = new User(
        "charlie", "charlie@example.com", "hash4");

    userRepository.save(currentUser);
    userRepository.save(alex);
    userRepository.save(batman);
    userRepository.save(charlie);
    userRepository.flush();

    DiscoverUsersPageResponse firstPage =
        userDiscoveryService.discoverUsers(currentUser.getId(), 0, 2);

    DiscoverUsersPageResponse secondPage =
        userDiscoveryService.discoverUsers(currentUser.getId(), 1, 2);

    assertEquals(2, firstPage.users().size());
    assertEquals(1, secondPage.users().size());

    assertEquals(3, firstPage.totalElements());
    assertEquals(3, secondPage.totalElements());

    assertEquals(2, firstPage.totalPages());
    assertEquals(2, secondPage.totalPages());

    assertFalse(firstPage.users().stream()
        .anyMatch(first -> secondPage.users().stream()
            .anyMatch(second -> first.id().equals(second.id()))));
}

}
