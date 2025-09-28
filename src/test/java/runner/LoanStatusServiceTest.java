package runner;

import com.myminicas.dao.LoanDAO;
import com.myminicas.model.LoanApplication;
import com.myminicas.service.LoanStatusService;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class LoanStatusServiceTest {

    private LoanStatusService loanStatusService;
    private LoanDAO loanDAO;

    @BeforeMethod
    public void setUp() {
        loanDAO = mock(LoanDAO.class);
        loanStatusService = new LoanStatusService();
        try {
            java.lang.reflect.Field loanDAOField = LoanStatusService.class.getDeclaredField("loanDAO");
            loanDAOField.setAccessible(true);
            loanDAOField.set(loanStatusService, loanDAO);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetLoanByNumber_Success() {
        LoanApplication loan = new LoanApplication();
        loan.setLoanNumber("LOAN20250917160252");
        when(loanDAO.getLoanByNumber("LOAN20250917160252")).thenReturn(loan);

        LoanApplication result = loanStatusService.getLoanByNumber("LOAN123");
        Assert.assertNotNull(result);
        Assert.assertEquals(result.getLoanNumber(), "LOAN123");
    }

    @Test
    public void testGetLoanByNumber_Failure_NotFound() {
        when(loanDAO.getLoanByNumber("LOAN_INVALID")).thenReturn(null);

        LoanApplication result = loanStatusService.getLoanByNumber("LOAN_INVALID");
        Assert.assertNull(result);
    }
}