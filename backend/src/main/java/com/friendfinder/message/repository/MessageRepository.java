package com.friendfinder.message.repository;

import com.friendfinder.message.model.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query(value = """
            select m from Message m
            where (m.sender.userId = :firstUserId and m.receiver.userId = :secondUserId)
               or (m.sender.userId = :secondUserId and m.receiver.userId = :firstUserId)
            order by m.createdAt asc
            """,
            countQuery = """
            select count(m) from Message m
            where (m.sender.userId = :firstUserId and m.receiver.userId = :secondUserId)
               or (m.sender.userId = :secondUserId and m.receiver.userId = :firstUserId)
            """)
    Page<Message> findThread(
            @Param("firstUserId") Long firstUserId,
            @Param("secondUserId") Long secondUserId,
            Pageable pageable
    );

    List<Message> findBySenderUserIdAndReceiverUserIdAndReadAtIsNull(Long senderId, Long receiverId);

    long countByReceiverUserIdAndReadAtIsNull(Long receiverId);
}
