package com.example.dynamiccalc.mapper;

import com.example.dynamiccalc.application.dto.CallHistoryDTO;
import com.example.dynamiccalc.application.mapper.CallHistoryMapperImpl;
import com.example.dynamiccalc.domain.entity.CallHistory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CallHistoryMapperImplTest {

    private CallHistoryMapperImpl mapper;

    @BeforeEach
    void setup() {
        mapper = new CallHistoryMapperImpl();
    }

    @Test
    void testToDTO_WithValidEntity() {
        LocalDateTime now = LocalDateTime.now();
        CallHistory entity = CallHistory.builder()
                .id(1)
                .endpoint("/api/test")
                .parameters("{param=1}")
                .response("result")
                .error(null)
                .timestamp(now)
                .build();

        CallHistoryDTO dto = mapper.toDTO(entity);

        assertNotNull(dto);
        assertEquals(entity.getId(), dto.getId());
        assertEquals(entity.getEndpoint(), dto.getEndpoint());
        assertEquals(entity.getParameters(), dto.getParameters());
        assertEquals(entity.getResponse(), dto.getResponse());
        assertEquals(entity.getError(), dto.getError());
        assertEquals(entity.getTimestamp(), dto.getTimestamp());
    }

    @Test
    void testToDTO_WithNullEntity() {
        CallHistoryDTO dto = mapper.toDTO(null);
        assertNull(dto);
    }

}
