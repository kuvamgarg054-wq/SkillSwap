package com.skillswap.dao;

import java.util.List;
import java.util.Optional;
import com.skillswap.model.LearningRequest;
import com.skillswap.model.RequestStatus;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Learning Requests DAO Interface
 * Author: Khushi
 * Description: Data Access Object interface for learning requests lifecycle and inbox/outbox queries.
 */
public interface LearningRequestDAO {

    /**
     * Creates a new peer learning request.
     */
    int createRequest(LearningRequest request);

    /**
     * Finds a learning request by ID.
     */
    Optional<LearningRequest> findById(int requestId);

    /**
     * Updates status of request (ACCEPTED, REJECTED, CANCELLED).
     */
    boolean updateStatus(int requestId, RequestStatus newStatus);

    /**
     * Fetches all requests received by a student (Incoming requests / Inbox).
     */
    List<LearningRequest> findReceivedRequests(int receiverStudentId);

    /**
     * Fetches all requests sent by a student (Outgoing requests / Outbox).
     */
    List<LearningRequest> findSentRequests(int senderStudentId);

    /**
     * Checks if a pending request already exists between sender, receiver, and skill.
     */
    boolean hasPendingRequest(int senderId, int receiverId, int skillId);
}
