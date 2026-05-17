package com.guene.kivuagency.service;

import com.guene.kivuagency.dto.UssdSession;
import com.guene.kivuagency.entity.Transporter;
import com.guene.kivuagency.repository.TransporterRepository;
import com.guene.kivuagency.repository.UserRepository;
import com.guene.kivuagency.service.ServiceI.UssdStepHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UssdService {

    private final UserRepository userRepository;
    private final TransporterRepository transporterRepository;
    private final Map<String, UssdSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, UssdStepHandler> stepHandlers;


    public UssdService(UserRepository userRepository, TransporterRepository transporterRepository, List<UssdStepHandler> handlers) {
        this.userRepository = userRepository;
        this.transporterRepository = transporterRepository;
        this.stepHandlers = handlers.stream()
                .collect(Collectors.toMap(UssdStepHandler::getStepName, Function.identity()));
        log.info("Registered USSD handlers: {}", stepHandlers.keySet());
    }

    public String processUssdRequest(String sessionId, String phoneNumber, String text) {
        UssdSession session = sessions.get(sessionId);

        if (session == null) {
            Optional<Transporter> optTransporter = transporterRepository.findByPhoneNumber(phoneNumber);
            if (optTransporter.isPresent()) {
                session = new UssdSession();
                session.setSessionId(sessionId);
                session.setPhoneNumber(phoneNumber);
                session.setTransporterId(optTransporter.get().getId());
                session.setStep("TRANSPORTER_MAIN_MENU");
                session.setShowMenu(true);
                sessions.put(sessionId, session);
                return processUssdRequest(sessionId, phoneNumber, text);
            }

            // 2. Normal user flow
            boolean exists = userRepository.existsByPhoneNumber(phoneNumber);
            session = new UssdSession();
            session.setSessionId(sessionId);
            session.setPhoneNumber(phoneNumber);

            if (exists) {
                userRepository.findUserIdByPhoneNumber(phoneNumber).ifPresent(session::setUserId);
                session.setStep("MAIN_MENU");
                sessions.put(sessionId, session);


                UssdStepHandler handler = stepHandlers.get("MAIN_MENU");
                if (handler == null) {
                    log.error("MAIN_MENU handler missing!");
                    return "END Service unavailable.";
                }
                return handler.handle(session, "", "");
            } else {
                session.setStep("ASK_NAME");
                sessions.put(sessionId, session);
                UssdStepHandler handler = stepHandlers.get("ASK_NAME");
                if (handler == null) {
                    log.error("ASK_NAME handler missing!");
                    return "END Service unavailable.";
                }
                return handler.handle(session, "", "");
            }
        }


        String lastInput = extractLastInput(text);

        // Global "0" back navigation
        if ("0".equals(lastInput)) {
            UssdStepHandler handler = stepHandlers.get(session.getStep());
            if (handler == null) {
                log.error("No handler for step: {}", session.getStep());
                sessions.remove(sessionId);
                return "END An unexpected error occurred. Please try again.";
            }
            String response = handler.onBack(session);
            if (response == null) response = "";
            if (response.startsWith("END")) {
                sessions.remove(sessionId);
            } else if (response.isEmpty()) {
                return processUssdRequest(sessionId, phoneNumber, text);
            }
            return response;
        }

        // Normal step handling
        UssdStepHandler handler = stepHandlers.get(session.getStep());
        if (handler == null) {
            log.error("No handler for step: {}", session.getStep());
            sessions.remove(sessionId);
            return "END An unexpected error occurred. Please try again.";
        }

        String response = handler.handle(session, text, lastInput);

        if (response != null && response.isEmpty()) {
            return processUssdRequest(sessionId, phoneNumber, text);
        }

        if (response != null && response.startsWith("END")) {
            sessions.remove(sessionId);
        }

        return response;
    }

    private String extractLastInput(String text) {
        if (text == null || text.isEmpty()) return "";
        int lastStar = text.lastIndexOf('*');
        return lastStar >= 0 ? text.substring(lastStar + 1) : text;
    }
}