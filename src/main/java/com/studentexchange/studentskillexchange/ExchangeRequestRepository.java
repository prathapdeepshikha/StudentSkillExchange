
package com.studentexchange.studentskillexchange;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExchangeRequestRepository
        extends JpaRepository<ExchangeRequest, Long> {

    // Find requests sent by a student
    List<ExchangeRequest> findByRequesterEmail(String requesterEmail);

    // Find requests received by a student
    List<ExchangeRequest> findByReceiverEmail(String receiverEmail);

    // Find requests by their current status
    List<ExchangeRequest> findByReceiverEmailAndStatus(
            String receiverEmail, String status);
}
