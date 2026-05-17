package com.guene.kivuagency.service.reviews;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.entity.DeliveryRequest;
import com.guene.kivuagency.entity.Review;
import com.guene.kivuagency.enums.DeliveryRequestStatus;
import com.guene.kivuagency.repository.DeliveryRequestRepository;
import com.guene.kivuagency.repository.ReviewRepository;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DlvrReviewHandler implements UssdStepHandler {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final ReviewRepository reviewRepository;

    // Internal sub-steps
    private enum ReviewStep {
        TRACKING,
        RATING,
        COMMENT,
        CONFIRM
    }

    @Override
    public String getStepName() {
        return "DLVR_REVIEW";
    }

    @Override
    @Transactional
    public String handle(UssdSession session, String fullText, String lastInput) {
        if (session.isShowMenu()) {
            session.setShowMenu(false);
            session.setReviewStep(ReviewStep.TRACKING.name());
            session.setTempDeliveryId(null);
            session.setReviewRating(0);
            session.setReviewComment(null);
            return "CON Give Review\nEnter delivery tracking code:\n0. Back";
        }

        // First display (no input yet)
        if (lastInput.isEmpty()) {
            return promptForCurrentStep(session);
        }

        // Global back navigation
        if ("0".equals(lastInput)) {
            return handleBack(session);
        }


        ReviewStep step = ReviewStep.valueOf(session.getReviewStep());
        switch (step) {
            case TRACKING  -> { return processTrackingCode(session, lastInput); }
            case RATING    -> { return processRating(session, lastInput); }
            case COMMENT   -> { return processComment(session, lastInput); }
            case CONFIRM   -> { return processConfirmation(session, lastInput); }
            default        -> { return "END An error occurred."; }
        }
    }

    @Override
    public String onBack(UssdSession session) {
        return handleBack(session);
    }


    private String promptForCurrentStep(UssdSession session) {
        ReviewStep step = ReviewStep.valueOf(session.getReviewStep());
        return switch (step) {
            case TRACKING -> "CON Enter delivery tracking code:\n0. Back";
            case RATING   -> "CON Rate your experience (1-5):\n0. Back";
            case COMMENT  -> "CON Add a short comment (or press 0 to skip):\n0. Skip";
            case CONFIRM  -> buildConfirmMenu(session);
        };
    }

    private String handleBack(UssdSession session) {
        ReviewStep step = ReviewStep.valueOf(session.getReviewStep());
        switch (step) {
            case TRACKING -> {
                session.setReviewStep(null);
                session.setShowMenu(true);
                session.setStep("MAIN_MENU");
                return "";
            }
            case RATING -> {
                session.setReviewStep(ReviewStep.TRACKING.name());
                session.setTempDeliveryId(null);
                return "CON Enter delivery tracking code:\n0. Back";
            }
            case COMMENT -> {
                session.setReviewStep(ReviewStep.RATING.name());
                session.setReviewRating(0);
                return "CON Rate your experience (1-5):\n0. Back";
            }
            case CONFIRM -> {
                session.setReviewStep(ReviewStep.COMMENT.name());
                session.setReviewComment(null);
                return "CON Add a short comment (or press 0 to skip):\n0. Skip";
            }
            default -> {
                session.setShowMenu(true);
                session.setStep("MAIN_MENU");
                return "";
            }
        }
    }

    private String processTrackingCode(UssdSession session, String input) {
        String code = input.trim().toUpperCase();
        Optional<DeliveryRequest> opt = deliveryRequestRepository.findByTrackingCode(code);
        if (opt.isEmpty()) {
            return "CON Tracking code not found. Try again:\n0. Back";
        }
        DeliveryRequest delivery = opt.get();
        if (delivery.getStatus() != DeliveryRequestStatus.DELIVERED) {
            return "CON This delivery has not been delivered yet. You can only review delivered orders.\n0. Back";
        }
        if (reviewRepository.existsByDeliveryRequestId(delivery.getId())) {
            return "CON You have already reviewed this delivery. Thank you!\n0. Back";
        }
        session.setTempDeliveryId(delivery.getId());
        session.setReviewStep(ReviewStep.RATING.name());
        return "CON Rate your experience (1-5):\n0. Back";
    }

    private String processRating(UssdSession session, String input) {
        int rating;
        try {
            rating = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return "CON Invalid rating. Please enter a number between 1 and 5:\n0. Back";
        }
        if (rating < 1 || rating > 5) {
            return "CON Rating must be between 1 and 5. Please try again:\n0. Back";
        }
        session.setReviewRating(rating);
        session.setReviewStep(ReviewStep.COMMENT.name());
        return "CON Add a short comment (or press 0 to skip):\n0. Skip";
    }

    private String processComment(UssdSession session, String input) {
        if ("0".equals(input)) {
            session.setReviewComment(null);   // skip comment
        } else {
            String comment = input.trim();
            if (comment.length() > 200) {
                comment = comment.substring(0, 200);
            }
            session.setReviewComment(comment.isEmpty() ? null : comment);
        }
        session.setReviewStep(ReviewStep.CONFIRM.name());
        return buildConfirmMenu(session);
    }

    private String buildConfirmMenu(UssdSession session) {
        int rating = session.getReviewRating();
        String comment = session.getReviewComment();
        StringBuilder sb = new StringBuilder("CON Confirm Review\n");
        sb.append("Rating: ").append("⭐".repeat(Math.max(0, rating))).append("\n");
        if (comment != null && !comment.isEmpty()) {
            sb.append("Comment: ").append(comment).append("\n");
        }
        sb.append("1. Submit\n2. Cancel\n0. Back");
        return sb.toString();
    }

    private String processConfirmation(UssdSession session, String input) {
        if ("1".equals(input)) {
            // Save review
            Review review = Review.builder()
                    .deliveryRequest(deliveryRequestRepository.findById(session.getTempDeliveryId()).orElseThrow())
                    .rating(session.getReviewRating())
                    .comment(session.getReviewComment())
                    .build();
            reviewRepository.save(review);

            // Clean session and end
            session.setReviewStep(null);
            session.setTempDeliveryId(null);
            session.setReviewRating(0);
            session.setReviewComment(null);
            return "END Thank you for your review! We value your feedback.";
        } else if ("2".equals(input)) {
            session.setReviewStep(null);
            return "END Review cancelled.";
        } else {
            return "CON Invalid choice.\n" + buildConfirmMenu(session);
        }
    }
}
