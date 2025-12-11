package dao;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

class DbConnectionTest {

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outContent));
       
    }
///////
    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        outContent.reset();
    }

    @Test
    void testGetConnectionSuccessFirstCall() throws SQLException {
        try (MockedStatic<DriverManager> mockedDriver = mockStatic(DriverManager.class)) {
            Connection mockConnection = mock(Connection.class);
            mockedDriver.when(() -> DriverManager.getConnection(anyString(), anyString(), anyString())).thenReturn(mockConnection);
            when(mockConnection.isClosed()).thenReturn(false);
            DbConnection c = new DbConnection();
            Connection result = c.getConnection();

            assertNotNull(result);
            assertEquals(mockConnection, result);
            assertTrue(outContent.toString().contains("Database connected successfully."));
        }
    }

    @Test
    void testGetConnectionReuseOpenConnection() throws SQLException {
        try (MockedStatic<DriverManager> mockedDriver = mockStatic(DriverManager.class)) {
            Connection mockConnection = mock(Connection.class);
            mockedDriver.when(() -> DriverManager.getConnection(anyString(), anyString(), anyString())).thenReturn(mockConnection);
            when(mockConnection.isClosed()).thenReturn(false);
            DbConnection c = new DbConnection();
            Connection first = c.getConnection();
            Connection second = c.getConnection();

            assertEquals(first, second);
            assertTrue(outContent.toString().contains("Database connected successfully."));
        }
    }

    @Test
    void testGetConnectionReopenClosedConnection() throws SQLException {
        try (MockedStatic<DriverManager> mockedDriver = mockStatic(DriverManager.class)) {
            Connection mockConnection1 = mock(Connection.class);
            Connection mockConnection2 = mock(Connection.class);
            mockedDriver.when(() -> DriverManager.getConnection(anyString(), anyString(), anyString()))
                    .thenReturn(mockConnection1)
                    .thenReturn(mockConnection2);
            when(mockConnection1.isClosed()).thenReturn(false).thenReturn(true);
            when(mockConnection2.isClosed()).thenReturn(false);
            DbConnection c = new DbConnection();
            Connection first = c.getConnection();
            Connection second = c.getConnection();

            assertNotEquals(first, second);
            assertEquals(mockConnection2, second);
            assertTrue(outContent.toString().contains("Database connected successfully."));
        }
    }

   /* @Test
    void testGetConnectionFailure() throws Exception {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        DbConnection dbConnection = new DbConnection();

        // Reset connection field so the static mock is triggered
        Field connField = DbConnection.class.getDeclaredField("connection");
        connField.setAccessible(true);
        connField.set(dbConnection, null);

        try (MockedStatic<DriverManager> mockedDriver = mockStatic(DriverManager.class)) {
            mockedDriver.when(() -> DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/postgres", "postgres", "123456"))
                .thenThrow(new SQLException("Connection failed"));

            assertThrows(SQLException.class, dbConnection::getConnection);
            assertTrue(outContent.toString().contains("Failed to connect to the database."));
        } finally {
            System.setOut(System.out);
        }
    }*/


    @Test
    void testGetConnectionMultipleCallsWithFailure() throws SQLException {
        try (MockedStatic<DriverManager> mockedDriver = mockStatic(DriverManager.class)) {
            Connection mockConnection = mock(Connection.class);
            mockedDriver.when(() -> DriverManager.getConnection(anyString(), anyString(), anyString()))
            .thenAnswer(new Answer<Connection>() {
                private int count = 0;
                @Override
                public Connection answer(InvocationOnMock invocation) throws Throwable {
                    count++;
                    if (count == 1) return mockConnection;
                    throw new SQLException("Connection failed");
                }
            });
            when(mockConnection.isClosed()).thenReturn(false).thenReturn(true);

            DbConnection c = new DbConnection();
            Connection first = c.getConnection();
            assertNotNull(first);

            assertThrows(SQLException.class, c::getConnection);
            assertTrue(outContent.toString().contains("Database connected successfully."));
            assertTrue(outContent.toString().contains("Failed to connect to the database."));
        }
    }
}