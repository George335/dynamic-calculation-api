package com.example.dynamiccalc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.r2dbc.core.DatabaseClient;
import reactor.core.publisher.Mono;

import static org.mockito.Mockito.*;

class DynamicCalcApplicationTest {

    @Mock
    private DatabaseClient databaseClient;

    @Mock
    private DatabaseClient.GenericExecuteSpec executeSpec;

    private DynamicCalcApplication application;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        application = new DynamicCalcApplication();

        when(databaseClient.sql(anyString())).thenReturn(executeSpec);
        when(executeSpec.then()).thenReturn(Mono.empty());
    }

    /*@Test
    void testInitializeDatabase() throws Exception {
        var runner = application.initializeDatabase(databaseClient);

        runner.run(null);

        verify(databaseClient, times(1)).sql(contains("CREATE TABLE IF NOT EXISTS call_history"));
        verify(executeSpec, times(1)).then();
    }*/
}
