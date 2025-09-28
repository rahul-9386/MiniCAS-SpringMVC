package runner;

import com.myminicas.dao.CustomerDAO;
import com.myminicas.dao.LoanDAO;
import com.myminicas.model.Customer;
import com.myminicas.model.LoanApplication;
import com.myminicas.service.MakerService;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;


import static org.mockito.Mockito.*;

public class MakerServiceTest {

    private MakerService makerService;
    private LoanDAO loanDAO;
    private CustomerDAO customerDAO;

    @BeforeMethod
    public void setUp() {
        loanDAO = mock(LoanDAO.class);
        customerDAO = mock(CustomerDAO.class);
        makerService = new MakerService();
        try {
            java.lang.reflect.Field loanDAOField = MakerService.class.getDeclaredField("loanDAO");
            loanDAOField.setAccessible(true);
            loanDAOField.set(makerService, loanDAO);

            java.lang.reflect.Field customerDAOField = MakerService.class.getDeclaredField("customerDAO");
            customerDAOField.setAccessible(true);
            customerDAOField.set(makerService, customerDAO);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetLoansByMaker() {
        LoanApplication loan1 = new LoanApplication();
        LoanApplication loan2 = new LoanApplication();
        when(loanDAO.getLoansByMaker(1)).thenReturn(Arrays.asList(loan1, loan2));

        List<LoanApplication> result = makerService.getLoansByMaker(1);
        Assert.assertEquals(result.size(), 2);
    }

    @Test
    public void testSaveCustomer_Success() throws Exception {
        Customer customer = new Customer();
        when(customerDAO.addCustomer(customer)).thenReturn(100);
        int customerId = makerService.saveCustomer(customer);
        Assert.assertEquals(customerId, 100);
    }

    @Test(expectedExceptions = Exception.class)
    public void testSaveCustomer_Failure() throws Exception {
        Customer customer = new Customer();
        when(customerDAO.addCustomer(customer)).thenThrow(new Exception("Duplicate email"));
        makerService.saveCustomer(customer);
    }

    @Test
    public void testSaveLoan_Success() {
        LoanApplication loan = new LoanApplication();
        when(loanDAO.addLoan(loan)).thenReturn(200);
        int loanId = makerService.saveLoan(loan);
        Assert.assertEquals(loanId, 200);
    }

    @Test
    public void testDeleteLoan() {
        makerService.deleteLoan(300);
        verify(loanDAO, times(1)).deleteLoan(300);
    }
}