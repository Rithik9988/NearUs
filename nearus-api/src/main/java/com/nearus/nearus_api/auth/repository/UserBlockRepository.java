
package com.nearus.nearus_api.auth.repository;

import com.nearus.nearus_api.auth.entity.UserBlock;
import com.nearus.nearus_api.auth.entity.UserBlockId;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserBlockRepository
        extends JpaRepository<UserBlock, UserBlockId> {

    boolean existsByIdBlockerIdAndIdBlockedId(
            Long blockerId,
            Long blockedId);

    long deleteByIdBlockerIdAndIdBlockedId(
            Long blockerId,
            Long blockedId);

  boolean existsByIdBlockerIdAndIdBlockedIdOrIdBlockerIdAndIdBlockedId(
        Long blocker1,
        Long blocked1,
        Long blocker2,
        Long blocked2);
}
