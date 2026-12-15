package com.titanforge.gym.controller;
import org.junit.jupiter.api.Test;
import javax.sql.DataSource;
import java.sql.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class HealthControllerTest {
 @Test void readyConnectionIsClosedAndNoMetadataIsPublished() throws Exception {
  var source=mock(DataSource.class);var connection=mock(Connection.class);
  when(source.getConnection()).thenReturn(connection);when(connection.isValid(2)).thenReturn(true);
  MockMvcBuilders.standaloneSetup(new HealthController(source)).build().perform(get("/api/health"))
   .andExpect(status().isOk()).andExpect(content().json("{\"status\":\"UP\"}"))
   .andExpect(header().string("Cache-Control","no-store"));
  verify(connection).close();verify(connection,never()).getMetaData();
 }
 @Test void unavailableDatabaseDoesNotExposeDiagnosticText() throws Exception {
  var source=mock(DataSource.class);when(source.getConnection()).thenThrow(new SQLException("private connection details"));
  MockMvcBuilders.standaloneSetup(new HealthController(source)).build().perform(get("/api/health"))
   .andExpect(status().isServiceUnavailable()).andExpect(content().string("{\"status\":\"DOWN\"}"));
 }
}
