package runner;

import com.myminicas.dao.CustomerDAO;
import com.myminicas.dao.LoanDAO;
import com.myminicas.model.Customer;
import com.myminicas.model.LoanApplication;
import com.myminicas.service.CheckerService;
import org.example.exceptions.LoanNotApprovedException;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

public class CheckerServiceTest {

    private CheckerService checkerService;
    private LoanDAO loanDAO;
    private CustomerDAO customerDAO;

    @BeforeMethod
    public void setUp() {
        loanDAO = mock(LoanDAO.class);
        customerDAO = mock(CustomerDAO.class);
        checkerService = new CheckerService();
        // Use reflection to set private fields
        try {
            java.lang.reflect.Field loanDAOField = CheckerService.class.getDeclaredField("loanDAO");
            loanDAOField.setAccessible(true);
            loanDAOField.set(checkerService, loanDAO);

            java.lang.reflect.Field customerDAOField = CheckerService.class.getDeclaredField("customerDAO");
            customerDAOField.setAccessible(true);
            customerDAOField.set(checkerService, customerDAO);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetPendingLoans() {
        LoanApplication pendingLoan1 = new LoanApplication();
        LoanApplication pendingLoan2 = new LoanApplication();
        when(loanDAO.getPendingLoans()).thenReturn(Arrays.asList(pendingLoan1, pendingLoan2));

        List<LoanApplication> result = checkerService.getPendingLoans();
        Assert.assertEquals(result.size(), 2);
    }

    @Test(expectedExceptions = LoanNotApprovedException.class)
    public void testProcessLoanApproval_Failure_HomeLoan_Age() throws LoanNotApprovedException {
        Customer customer = new Customer();
        customer.setDob("1960-01-01"); // Age > 60
        when(customerDAO.getCustomerById(1)).thenReturn(customer);

        LoanApplication loan = new LoanApplication();
        loan.setCustomerId(1);
        loan.setLoanType("HOME_LOAN");
        loan.setAssetValue(2000000.0);
        loan.setAmount(1000000.0);
        loan.setMonthlyDebt(10000.0);
        loan.setMonthlyIncome(100000.0);
        loan.setEmploymentStatus("EMPLOYED");

        checkerService.processLoanApproval(loan);
    }

    @Test(expectedExceptions = LoanNotApprovedException.class)
    public void testProcessLoanApproval_Failure_VehicleLoan_Tenure() throws LoanNotApprovedException {
        Customer customer = new Customer();
        customer.setDob("1990-01-01");
        when(customerDAO.getCustomerById(1)).thenReturn(customer);

        LoanApplication loan = new LoanApplication();
        loan.setCustomerId(1);
        loan.setLoanType("VEHICLE_LOAN");
        loan.setTenureMonths(90); // Tenure > 84 months
        loan.setAssetValue(500000.0);
        loan.setAmount(400000.0);
        loan.setMonthlyDebt(5000.0);
        loan.setMonthlyIncome(30000.0);
        loan.setEmploymentStatus("EMPLOYED");

        checkerService.processLoanApproval(loan);
    }

    @Test(expectedExceptions = LoanNotApprovedException.class)
    public void testProcessLoanApproval_Failure_EducationLoan_UnderAge() throws LoanNotApprovedException {
        Customer customer = new Customer();
        customer.setDob("2015-01-01"); // Age < 18
        when(customerDAO.getCustomerById(1)).thenReturn(customer);

        LoanApplication loan = new LoanApplication();
        loan.setCustomerId(1);
        loan.setLoanType("EDUCATION_LOAN");
        loan.setAmount(50000.0);
        loan.setCourseFee(60000.0);
        loan.setEmploymentStatus("STUDENT");

        checkerService.processLoanApproval(loan);
    }

    @Test
    public void testProcessLoanApproval_Success_HousingLoan() throws LoanNotApprovedException {
        LoanApplication loan = new LoanApplication();
        loan.setLoanType("HOUSING_LOAN");
        loan.setAmount(5000000.0);
        loan.setEmploymentStatus("EMPLOYED");

        checkerService.processLoanApproval(loan);

    }

    @Test
    public void testProcessLoanApproval_Failure_HighAmountForEducationLoan() throws LoanNotApprovedException {
        LoanApplication loan = new LoanApplication();
        loan.setLoanType("EDUCATION_LOAN");
        loan.setAmount(1500000.0);
        loan.setEmploymentStatus("STUDENT");

        checkerService.processLoanApproval(loan);


    }

    @Test
    public void testProcessLoanApproval_Failure_UnemployedStatus() throws LoanNotApprovedException {
        LoanApplication loan = new LoanApplication();
        loan.setLoanType("PERSONAL_LOAN");
        loan.setAmount(50000.0);
        loan.setEmploymentStatus("UNEMPLOYED");


        checkerService.processLoanApproval(loan);


    }

    @Test
    public void testProcessLoanApproval_Failure_NegativeLoanAmount() throws LoanNotApprovedException {
        LoanApplication loan = new LoanApplication();
        loan.setLoanType("PERSONAL_LOAN");
        loan.setAmount(-100.0);
        loan.setEmploymentStatus("EMPLOYED");

        CheckerService.processLoanApproval(loan);


    }

    @Test
    public void testProcessLoanApproval_Success_PersonalLoan() throws LoanNotApprovedException {
        LoanApplication loan = new LoanApplication();
        loan.setLoanType("PERSONAL_LOAN");
        loan.setAmount(100000.0);
        loan.setEmploymentStatus("EMPLOYED");


        CheckerService.processLoanApproval(loan);

    }

}
