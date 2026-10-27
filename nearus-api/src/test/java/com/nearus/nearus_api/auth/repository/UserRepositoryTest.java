
package com.nearus.nearus_api.auth.repository;

import com.nearus.nearus_api.auth.entity.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

@DataJpaTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:nearus_repository_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.flyway.enabled=false",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldExcludeCurrentUserFromDiscoveryResults() {
        User currentUser = new User(
            "current", "current@example.com", "hash1"
        );
        User otherUser = new User(
            "alex", "alex@example.com", "hash2"
        );

        userRepository.save(currentUser);
        userRepository.save(otherUser);
        userRepository.flush();

        Page<User> result = userRepository.findAllByIdNotAndDiscoverableTrueOrderByIdAsc(
            currentUser.getId(),
            PageRequest.of(0, 20)
        );

        assertEquals(1, result.getTotalElements());
        assertEquals("alex", result.getContent().get(0).getNickname());
    }

    @Test
    void shouldReturnEmptyPageWhenNoOtherUsersExist() {
        User currentUser = new User(
            "current", "current@example.com", "hash1"
        );

        userRepository.save(currentUser);
        userRepository.flush();

        Page<User> result = userRepository.findAllByIdNotAndDiscoverableTrueOrderByIdAsc(
            currentUser.getId(),
            PageRequest.of(0, 20)
        );

        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getTotalPages());
        assertEquals(0, result.getContent().size());
    }
    
@Test
void shouldReturnUsersAcrossPagesInAscendingIdOrder() {
    User currentUser = new User("current", "current@example.com", "hash0");
    User alex = new User("alex", "alex@example.com", "hash1");
    User ben = new User("ben", "ben@example.com", "hash2");
    User chris = new User("chris", "chris@example.com", "hash3");
    User dan = new User("dan", "dan@example.com", "hash4");
    User eli = new User("eli", "eli@example.com", "hash5");

    userRepository.save(currentUser);
    userRepository.save(alex);
    userRepository.save(ben);
    userRepository.save(chris);
    userRepository.save(dan);
    userRepository.save(eli);
    userRepository.flush();

    Page<User> page0 = userRepository.findAllByIdNotAndDiscoverableTrueOrderByIdAsc(
        currentUser.getId(), PageRequest.of(0, 2));
    Page<User> page1 = userRepository.findAllByIdNotAndDiscoverableTrueOrderByIdAsc(
        currentUser.getId(), PageRequest.of(1, 2));
    Page<User> page2 = userRepository.findAllByIdNotAndDiscoverableTrueOrderByIdAsc(
        currentUser.getId(), PageRequest.of(2, 2));

    assertEquals(5, page0.getTotalElements());
    assertEquals(3, page0.getTotalPages());

    assertEquals(List.of("alex", "ben"),
        page0.getContent().stream().map(User::getNickname).toList());

    assertEquals(List.of("chris", "dan"),
        page1.getContent().stream().map(User::getNickname).toList());

    assertEquals(List.of("eli"),
        page2.getContent().stream().map(User::getNickname).toList());
}

@Test
void shouldExcludeUndiscoverableUsersFromDiscovery() {
    User currentUser = new User(
        "current", "current@example.com", "hash0");
    User visibleUser = new User(
        "visible", "visible@example.com", "hash1");
    User hiddenUser = new User(
        "hidden", "hidden@example.com", "hash2");

    hiddenUser.setDiscoverable(false);

    userRepository.save(currentUser);
    userRepository.save(visibleUser);
    userRepository.save(hiddenUser);
    userRepository.flush();

    Page<User> result =
        userRepository.findAllByIdNotAndDiscoverableTrueOrderByIdAsc(
            currentUser.getId(), PageRequest.of(0, 10));

    assertEquals(1, result.getTotalElements());
    assertEquals(
        List.of("visible"),
        result.getContent().stream()
            .map(User::getNickname)
            .toList());
}

}
