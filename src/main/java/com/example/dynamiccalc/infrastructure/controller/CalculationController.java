package com.example.dynamiccalc.infrastructure.controller;

import com.example.dynamiccalc.application.CalculationUseCase;
import com.example.dynamiccalc.application.HistoryUseCase;
import com.example.dynamiccalc.application.dto.CalculationRequestDTO;
import com.example.dynamiccalc.application.dto.CalculationResponseDTO;
import com.example.dynamiccalc.application.dto.CallHistoryDTO;
import com.example.dynamiccalc.application.mapper.CallHistoryMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CalculationController {

    private final HistoryUseCase historyUseCase;
    private final CalculationUseCase calculationUseCase;
    private final CallHistoryMapper callHistoryMapper;

    @PostMapping("/calculate")
    public Mono<ResponseEntity<CalculationResponseDTO>> calculate(
            @Valid @RequestBody CalculationRequestDTO request) {

        return calculationUseCase.calculate(request.getNum1(), request.getNum2())
                .map(ResponseEntity::ok);
    }

    @GetMapping("/historys")
    public Flux<CallHistoryDTO> getHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return historyUseCase.getHistory(page, size)
                .map(callHistoryMapper::toDTO);
    }

}
