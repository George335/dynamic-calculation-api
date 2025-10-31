package com.example.dynamiccalc.application.mapper;

import com.example.dynamiccalc.application.dto.CallHistoryDTO;
import com.example.dynamiccalc.domain.entity.CallHistory;

public interface CallHistoryMapper {
    CallHistoryDTO toDTO(CallHistory entity);
}


