package com.cyberalcon.health;

import com.cyberalcon.health.HealthController;
import com.cyberalcon.health.SystemHealthService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class HealthControllerTest {

    @Test
    void testHealthStatusUpWhenDbConnected() throws Exception {

        // Mock DB connection
        DataSource mockDataSource = Mockito.mock(DataSource.class);
        Connection mockConn = Mockito.mock(Connection.class);
        Mockito.when(mockDataSource.getConnection()).thenReturn(mockConn);

        // Mock system health service
        SystemHealthService healthService = new SystemHealthService();

        // Controller object
        HealthController controller = new HealthController(mockDataSource, healthService);

        // Invoke health API
        var result = controller.getHealthStatus();

        assertEquals("UP", result.get("status"));
        assertEquals("CONNECTED", result.get("database"));
        assertNotNull(result.get("timestamp"));
    }
}
