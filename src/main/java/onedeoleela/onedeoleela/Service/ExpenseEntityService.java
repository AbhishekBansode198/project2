package onedeoleela.onedeoleela.Service;


import onedeoleela.onedeoleela.Entity.ExpenseEntity;
import onedeoleela.onedeoleela.Repository.ExpenseEntityRepository;

import onedeoleela.onedeoleela.Repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExpenseEntityService {

    private final ExpenseEntityRepository expenseRepository;
    private final UserRepository userRepository;

    public ExpenseEntityService(ExpenseEntityRepository expenseRepository, UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
    }

    public ExpenseEntity saveExpense(ExpenseEntity expense) {
        return expenseRepository.save(expense);
    }

    public List<ExpenseEntity> getExpensesByDriverAndVehicle(String eCode, String vehicleNumber) {
        return expenseRepository.findByDriverECodeAndVehicleNumberOrderByDateDesc(eCode, vehicleNumber);
    }

    public List<ExpenseEntity> getAllExpensesByDriver(String eCode) {
        return expenseRepository.findByDriverECodeOrderByDateDesc(eCode);
    }
    public List<ExpenseEntity> findByVehicleNumber(String vehicleNumber) {
        return expenseRepository.findByVehicleNumber(vehicleNumber);
    }
    public List<ExpenseEntity> getExpensesByVehicleNumberWithDriverName(String vehicleNumber) {
        List<ExpenseEntity> expenses = expenseRepository.findByVehicleNumber(vehicleNumber);

        for (ExpenseEntity expense : expenses) {
            try {
                // Fetch driver full name by driverECode
                userRepository.findByeCode(Long.parseLong(expense.getDriverECode()))
                        .ifPresent(user -> {
                            // Dynamically set driver full name
                            expense.setDriverECode(user.getFullName());
                        });
            } catch (NumberFormatException e) {
                // If driverECode is invalid
                expense.setDriverECode("Unknown Driver");
            }
        }

        return expenses;
    }
}