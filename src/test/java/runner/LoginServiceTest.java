package runner;

import com.myminicas.model.*;
import com.myminicas.dao.UserDAO;
import com.myminicas.service.LoginService;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.Assert;

import static org.mockito.Mockito.*;

public class LoginServiceTest {

    private LoginService loginService;
    private UserDAO userDAO;

    @BeforeMethod
    public void setUp() {
        userDAO = mock(UserDAO.class);
        loginService = new LoginService();
        // Use reflection to set the private userDAO field
        try {
            java.lang.reflect.Field field = LoginService.class.getDeclaredField("userDAO");
            field.setAccessible(true);
            field.set(loginService, userDAO);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testValidateUser_Success_Maker() {
        User makerUser = new User();
        makerUser.setUsername("maker");
        makerUser.setPassword("maker_pass");
        makerUser.setRole("MAKER");
        when(userDAO.validateUser("maker", "maker_pass")).thenReturn(makerUser);

        User result = loginService.validateUser("maker", "maker_pass");
        Assert.assertNotNull(result);
        Assert.assertEquals(result.getRole(), "MAKER");
    }

    @Test
    public void testValidateUser_Success_Checker() {
        User checkerUser = new User();
        checkerUser.setUsername("checker");
        checkerUser.setPassword("checker_pass");
        checkerUser.setRole("CHECKER");
        when(userDAO.validateUser("checker", "checker_pass")).thenReturn(checkerUser);

        User result = loginService.validateUser("checker", "checker_pass");
        Assert.assertNotNull(result);
        Assert.assertEquals(result.getRole(), "CHECKER");
    }

    @Test
    public void testValidateUser_Failure_InvalidPassword() {
        when(userDAO.validateUser("maker", "wrong_pass")).thenReturn(null);
        User result = loginService.validateUser("maker", "wrong_pass");
        Assert.assertNull(result);
    }

    @Test
    public void testValidateUser_Failure_InvalidUsername() {
        when(userDAO.validateUser("unknown_user", "password")).thenReturn(null);
        User result = loginService.validateUser("unknown_user", "password");
        Assert.assertNull(result);
    }
}

