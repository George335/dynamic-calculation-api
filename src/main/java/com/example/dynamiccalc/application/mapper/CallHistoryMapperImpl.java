package com.example.dynamiccalc.application.mapper;

import com.example.dynamiccalc.application.dto.CallHistoryDTO;
import com.example.dynamiccalc.domain.entity.CallHistory;
import org.springframework.stereotype.Component;

@Component
public class CallHistoryMapperImpl implements CallHistoryMapper {

    @Override
    public CallHistoryDTO toDTO(CallHistory entity) {
        if (entity == null) return null;
        return CallHistoryDTO.builder()
                .id(entity.getId())
                .endpoint(entity.getEndpoint())
                .parameters(entity.getParameters())
                .response(entity.getResponse())
                .error(entity.getError())
                .timestamp(entity.getTimestamp())
                .build();
    }
}
