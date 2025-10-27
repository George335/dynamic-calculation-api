package com.example.dynamiccalc.domain.service;

import com.example.dynamiccalc.domain.entity.CallHistory;
import com.example.dynamiccalc.domain.repository.CallHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

import java.util.Comparator;

@Slf4j
@Service
@RequiredArgsConstructor
public class CallHistoryService {

    private final CallHistoryRepository repository;

    public Mono<Void> logSuccess(String endpoint, Map<String, Object> params, Object response) {
        return repository.save(CallHistory.success(endpoint, params, response))
                .doOnSuccess(saved -> log.info("✅ Historial guardado exitosamente: {}", saved))
                .then();
    }

    public Mono<Void> logFailure(String endpoint, Map<String, Object> params, String errorMessage) {
        CallHistory history = new CallHistory();
        history.setEndpoint(endpoint);
        history.setParameters(params.toString());
        history.setError(errorMessage);
        history.setTimestamp(LocalDateTime.now());
        return repository.save(history)
                .doOnSuccess(saved -> log.warn("💾 Error registrado en historial: {}", saved))
                .then();
    }


    public Flux<CallHistory> getRecentHistory(int page, int size)  {
        int skip = page * size;
        return repository.findAll()
                .sort(Comparator.comparing(CallHistory::getTimestamp).reversed())
                .skip(skip)
                .take(size);

    }
}
