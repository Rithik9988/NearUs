
package com.nearus.nearus_api.service;

import com.nearus.nearus_api.auth.entity.UserBlock;
import com.nearus.nearus_api.auth.repository.UserBlockRepository;
import com.nearus.nearus_api.auth.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserBlockService {

    private final UserBlockRepository userBlockRepository;
    private final UserRepository userRepository;

    public UserBlockService(
            UserBlockRepository userBlockRepository,
            UserRepository userRepository) {
        this.userBlockRepository = userBlockRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void blockUser(Long blockerId, Long blockedId) {

        if (blockerId.equals(blockedId)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "You cannot block yourself"
            );
        }

        if (!userRepository.existsById(blockerId)
                || !userRepository.existsById(blockedId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found"
            );
        }

        boolean alreadyBlocked =
            userBlockRepository.existsByIdBlockerIdAndIdBlockedId(
                blockerId, blockedId);

        if (!alreadyBlocked) {
            userBlockRepository.save(
                new UserBlock(blockerId, blockedId));
        }
    }

    @Transactional
    public void unblockUser(Long blockerId, Long blockedId) {

        if (blockerId.equals(blockedId)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "You cannot unblock yourself"
            );
        }

        userBlockRepository
            .deleteByIdBlockerIdAndIdBlockedId(blockerId, blockedId);
    }
}
