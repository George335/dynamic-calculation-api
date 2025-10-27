package com.example.dynamiccalc.application;

import com.example.dynamiccalc.domain.entity.CallHistory;
import reactor.core.publisher.Flux;

public interface HistoryUseCase {
    Flux<CallHistory> getHistory(int page, int size) ;
}
