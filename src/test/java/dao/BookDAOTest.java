package dao;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.*;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import modl.Book;

public class BookDAOTest {

    @Mock
    private Connection con;

    @Mock
    private PreparedStatement ps;

    @Mock
    private ResultSet rs;

    @InjectMocks
    private BookDAO dao;

    @BeforeEach
    public void setup() throws Exception {
        MockitoAnnotations.openMocks(this);

        dao = Mockito.spy(new BookDAO());
        doReturn(con).when(dao).getConnection();
    }

    @Test
    public void testInsertBook() throws Exception {

        Book book = new Book("Java", "Masa", "111", "Programming", 5);

        when(con.prepareStatement(anyString())).thenReturn(ps);
        when(ps.executeUpdate()).thenReturn(1);

        boolean inserted = dao.insertBook(book);

        assertTrue(inserted);
        verify(ps).setString(1, "Java");
        verify(ps).setString(2, "Masa");
        verify(ps).setString(3, "111");
        verify(ps).setString(4, "Programming");
        verify(ps).setInt(5, 5);
    }

    @Test
    public void testFindByTitleAndId_found() throws Exception {

        when(con.prepareStatement(anyString())).thenReturn(ps);
        when(ps.executeQuery()).thenReturn(rs);

        when(rs.next()).thenReturn(true);

        when(rs.getString("title")).thenReturn("Java");
        when(rs.getString("author")).thenReturn("Masa");
        when(rs.getString("isbn")).thenReturn("111");
        when(rs.getString("category")).thenReturn("Programming");
        when(rs.getInt("available_copies")).thenReturn(5);
        when(rs.getInt("book_id")).thenReturn(10);

        Book b = dao.findByTitleAndId("Java", 10);

        assertNotNull(b);
        assertEquals("Java", b.getTitle());
        verify(ps).setString(1, "Java");
        verify(ps).setInt(2, 10);
    }
}