package com.skillswap.service;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import com.skillswap.dao.LearningRequestDAO;
import com.skillswap.dao.SkillDAO;
import com.skillswap.dao.impl.LearningRequestDAOImpl;
import com.skillswap.dao.impl.SkillDAOImpl;
import com.skillswap.exception.RequestException;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.LearningRequest;
import com.skillswap.model.NotificationType;
import com.skillswap.model.RequestStatus;
import com.skillswap.model.Skill;
import com.skillswap.util.ValidationUtil;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Learning Requests Service
 * Author: Khushi
 * Description: Manages sending, viewing, accepting, rejecting, and cancelling peer learning requests.
 *              Demonstrates Collections: Queue and LinkedList for request processing pipeline.
 */
public class LearningRequestService {

    private final LearningRequestDAO requestDAO;
    private final SkillDAO skillDAO;
    private final NotificationService notificationService;

    public LearningRequestService() {
        this.requestDAO = new LearningRequestDAOImpl();
        this.skillDAO = new SkillDAOImpl();
        this.notificationService = new NotificationService();
    }

    public LearningRequestService(LearningRequestDAO requestDAO, SkillDAO skillDAO) {
        this.requestDAO = requestDAO;
        this.skillDAO = skillDAO;
        this.notificationService = new NotificationService();
    }

    /**
     * Sends a new learning request from sender to receiver for a specific skill.
     */
    public LearningRequest sendRequest(int senderId, int receiverId, int skillId, String message)
            throws RequestException, ValidationException {

        if (senderId == receiverId) {
            throw new RequestException("You cannot send a learning exchange request to yourself.");
        }

        ValidationUtil.requireNonEmpty(message, "Request message");

        Optional<Skill> skillOpt = skillDAO.findSkillById(skillId);
        if (skillOpt.isEmpty()) {
            throw new RequestException("Selected skill ID " + skillId + " does not exist.");
        }

        if (requestDAO.hasPendingRequest(senderId, receiverId, skillId)) {
            throw new RequestException("You already have an active pending request to this student for '"
                    + skillOpt.get().getSkillName() + "'.");
        }

        LearningRequest request = new LearningRequest();
        request.setSenderStudentId(senderId);
        request.setReceiverStudentId(receiverId);
        request.setSkillId(skillId);
        request.setMessage(message);
        request.setStatus(RequestStatus.PENDING);

        int requestId = requestDAO.createRequest(request);
        request.setRequestId(requestId);
        request.setSkillName(skillOpt.get().getSkillName());

        notificationService.sendNotification(receiverId, NotificationType.REQUEST_NEW,
                "New Learning Request",
                "Student #" + senderId + " requested to learn '" + skillOpt.get().getSkillName() + "'.");

        return request;
    }

    /**
     * Accepts a received learning request.
     */
    public boolean acceptRequest(int requestId, int receiverStudentId) throws RequestException {
        LearningRequest req = getValidatedRequest(requestId, receiverStudentId);
        if (req.getStatus() != RequestStatus.PENDING) {
            throw new RequestException("Only PENDING requests can be accepted. Current status: " + req.getStatus());
        }
        boolean ok = requestDAO.updateStatus(requestId, RequestStatus.ACCEPTED);
        if (ok) {
            notificationService.sendNotification(req.getSenderStudentId(), NotificationType.REQUEST_ACCEPTED,
                    "Learning Request Accepted",
                    req.getReceiverName() + " accepted your request for '" + req.getSkillName() + "'.");
        }
        return ok;
    }

    /**
     * Rejects a received learning request.
     */
    public boolean rejectRequest(int requestId, int receiverStudentId) throws RequestException {
        LearningRequest req = getValidatedRequest(requestId, receiverStudentId);
        if (req.getStatus() != RequestStatus.PENDING) {
            throw new RequestException("Only PENDING requests can be rejected. Current status: " + req.getStatus());
        }
        boolean ok = requestDAO.updateStatus(requestId, RequestStatus.REJECTED);
        if (ok) {
            notificationService.sendNotification(req.getSenderStudentId(), NotificationType.REQUEST_REJECTED,
                    "Learning Request Declined",
                    req.getReceiverName() + " declined your request for '" + req.getSkillName() + "'.");
        }
        return ok;
    }

    /**
     * Cancels an outgoing request previously sent by the current student.
     */
    public boolean cancelSentRequest(int requestId, int senderStudentId) throws RequestException {
        Optional<LearningRequest> opt = requestDAO.findById(requestId);
        if (opt.isEmpty()) {
            throw new RequestException("Request #" + requestId + " not found.");
        }
        LearningRequest req = opt.get();
        if (req.getSenderStudentId() != senderStudentId) {
            throw new RequestException("You are not the sender of this request.");
        }
        if (req.getStatus() != RequestStatus.PENDING) {
            throw new RequestException("Only PENDING requests can be cancelled. Current status: " + req.getStatus());
        }
        return requestDAO.updateStatus(requestId, RequestStatus.CANCELLED);
    }

    /**
     * Fetches received requests (Inbox) formatted into a Queue for sequential review.
     */
    public Queue<LearningRequest> getReceivedRequestQueue(int receiverStudentId) {
        List<LearningRequest> list = requestDAO.findReceivedRequests(receiverStudentId);
        // Using LinkedList as concrete implementation of Queue interface
        return new LinkedList<>(list);
    }

    /**
     * Fetches sent requests (Outbox).
     */
    public List<LearningRequest> getSentRequests(int senderStudentId) {
        return requestDAO.findSentRequests(senderStudentId);
    }

    /**
     * Finds request by ID.
     */
    public Optional<LearningRequest> getRequestById(int requestId) {
        return requestDAO.findById(requestId);
    }

    private LearningRequest getValidatedRequest(int requestId, int receiverStudentId) throws RequestException {
        Optional<LearningRequest> opt = requestDAO.findById(requestId);
        if (opt.isEmpty()) {
            throw new RequestException("Request #" + requestId + " was not found.");
        }
        LearningRequest req = opt.get();
        if (req.getReceiverStudentId() != receiverStudentId) {
            throw new RequestException("Access denied. You are not authorized to respond to request #" + requestId);
        }
        return req;
    }
}
