package finance.main;

import finance.model.Account;
import finance.model.BudgetGoal;
import finance.model.BudgetStatus;
import finance.model.Category;
import finance.service.budgeting.BudgetService;
import finance.service.logging.ApplicationLogger;
import finance.service.reporting.CategorySummary;
import finance.service.reporting.CategorySummaryService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Small console demo for report and budget services that are intentionally not shown in the minimal GUI.
 */
public class FinanceReportDemo {
    private static final Logger LOGGER = ApplicationLogger.getLogger();
    private static final int REPORT_YEAR = 2026;
    private static final int REPORT_MONTH = 4;
    private static final long SALARY_AMOUNT = 3000;
    private static final long GROCERIES_AMOUNT = 250;
    private static final long LUNCH_AMOUNT = 150;
    private static final long TRANSPORT_AMOUNT = 80;
    private static final long FOOD_BUDGET_LIMIT = 350;

    /**
     * Runs the console report demo.
     */
    public static void main(final String[] args) {
        new FinanceReportDemo().run();
    }

    private void run() {
        LOGGER.info("Finance report demo started");

        Account account = createDemoAccount();
        printCategoryReport(account);
        printBudgetStatus(account);
    }

    private Account createDemoAccount() {
        Account account = new Account("Report demo");
        account.addIncome(
                BigDecimal.valueOf(SALARY_AMOUNT),
                LocalDate.of(REPORT_YEAR, REPORT_MONTH, 1),
                "Salary",
                Category.SAVINGS
        );
        account.addExpense(
                BigDecimal.valueOf(GROCERIES_AMOUNT),
                LocalDate.of(REPORT_YEAR, REPORT_MONTH, 2),
                "Groceries",
                Category.FOOD
        );
        account.addExpense(
                BigDecimal.valueOf(LUNCH_AMOUNT),
                LocalDate.of(REPORT_YEAR, REPORT_MONTH, 7),
                "Lunch",
                Category.FOOD
        );
        account.addExpense(
                BigDecimal.valueOf(TRANSPORT_AMOUNT),
                LocalDate.of(REPORT_YEAR, REPORT_MONTH, 9),
                "Bus card",
                Category.TRANSPORT
        );
        account.addBudgetGoal(new BudgetGoal(
                "April food",
                Category.FOOD,
                BigDecimal.valueOf(FOOD_BUDGET_LIMIT),
                YearMonth.of(REPORT_YEAR, REPORT_MONTH)
        ));
        return account;
    }

    private void printCategoryReport(final Account account) {
        CategorySummaryService summaryService = new CategorySummaryService();
        Map<Category, CategorySummary> summaries = summaryService.summarizeByCategory(account.getTransactions());

        System.out.println("=== Category Report ===");
        for (CategorySummary summary : summaries.values()) {
            System.out.printf("%-10s income=%7.2f expenses=%7.2f net=%7.2f%n",
                    summary.getCategory(),
                    summary.getIncome(),
                    summary.getExpenses(),
                    summary.getNetAmount());
        }
    }

    private void printBudgetStatus(final Account account) {
        BudgetService budgetService = new BudgetService();

        System.out.println("\n=== Budget Status ===");
        for (BudgetGoal budgetGoal : account.getBudgetGoals()) {
            BudgetStatus status = budgetService.evaluate(account.getTransactions(), budgetGoal);
            String state = status.isOverBudget() ? "OVER" : "OK";

            System.out.printf("%s: spent=%s remaining=%s status=%s%n",
                    budgetGoal.getName(),
                    status.getSpent(),
                    status.getRemaining(),
                    state);
        }
    }
}
