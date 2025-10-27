package com.example.dynamiccalc.application.impl;

import com.example.dynamiccalc.application.HistoryUseCase;
import com.example.dynamiccalc.domain.entity.CallHistory;
import com.example.dynamiccalc.domain.service.CallHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
public class HistoryUseCaseImpl implements HistoryUseCase {

    private final CallHistoryService callHistoryService;

    @Override
    public Flux<CallHistory> getHistory(int page, int size)  {
        return callHistoryService.getRecentHistory(page, size);
    }
}
