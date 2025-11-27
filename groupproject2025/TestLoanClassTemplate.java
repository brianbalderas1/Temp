package groupproject2025;

import java.util.Scanner;

public class TestLoanClassTemplate {

    /** Main method */
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        // Ask for loan info
        System.out.print("Enter annual interest rate, for example, 5: ");
        double annualInterestRate = input.nextDouble();

        System.out.print("Enter number of years as an integer: ");
        int numberOfYears = input.nextInt();

        System.out.print("Enter loan amount, for example, 20000.00: ");
        double loanAmount = input.nextDouble();

        System.out.print("Enter extra payment amount, for example, 1000.00: ");
        double extraPaymentAmount = input.nextDouble();

        // Create LoanTemplate object
        LoanTemplate loan = new LoanTemplate(annualInterestRate, numberOfYears, loanAmount);

        // Base loan (no extra payment)
        System.out.printf(
                "%n=== Base loan (no extra payment) ===%n" +
                "Loan date:       %s%n" +
                "Monthly payment: $%.2f%n" +
                "Total payment:   $%.2f%n" +
                "Total interest:  $%.2f%n%n",
                loan.getLoanDate().toString(),
                loan.getMonthlyPayment(),
                loan.getTotalPayment(),
                loan.getTotalInterest()
        );

        // Case 1: no extra (for the table)
        System.out.println("=== No extra payment ===");
        System.out.printf("Original interest: $%.2f%n", loan.getTotalInterest());
        System.out.printf("Current interest:  $%.2f%n", loan.getTotalInterest());
        System.out.printf("Interest saved:    $%.2f%n", 0.0);
        System.out.printf("Total months:      %d%n%n", numberOfYears * 12);

        // Case 2: extra payment first month only
        System.out.printf("=== Extra payment ONLY in first month: $%.2f ===%n",
                extraPaymentAmount);
        extraPayFirstMonth(loan, extraPaymentAmount);
        System.out.println();

        // Case 3: extra payment every month
        System.out.printf("=== Extra payment EVERY month: $%.2f ===%n",
                extraPaymentAmount);
        extraPayEveryMonth(loan, extraPaymentAmount);

        input.close();
    }

    /**
     * Extra payment first month only.
     * Month 1: regular monthly payment + extraPay
     * After that: only the regular monthly payment.
     */
    public static void extraPayFirstMonth(LoanTemplate l, double extraPay) {
        double myLoanAmount = l.getLoanAmount();
        double myMonthlyInterestRate = l.getAnnualInterestRate() / 1200;
        double myMonthlyPayment = l.getMonthlyPayment();

        int month = 0;
        double interest;
        double principal;
        double totalInterest = 0.0;

        // Pay regular payments until remaining balance is < regular payment
        while (myLoanAmount >= myMonthlyPayment) {
            // Interest for this month
            interest = myLoanAmount * myMonthlyInterestRate;

            // Only first month gets the extra payment
            double extraThisMonth = (month == 0) ? extraPay : 0.0;

            // Money that actually reduces the balance this month
            principal = myMonthlyPayment - interest + extraThisMonth;

            // New balance
            myLoanAmount -= principal;

            // Track interest + month
            totalInterest += interest;
            month++;
        }

        // Final small month if a little balance remains
        if (myLoanAmount > 0) {
            interest = myLoanAmount * myMonthlyInterestRate;
            totalInterest += interest;
            month++;
            myLoanAmount = 0;
        }

        double originalInterest = l.getTotalInterest();
        double interestSaved = originalInterest - totalInterest;

        System.out.printf("Original interest: $%.2f%n", originalInterest);
        System.out.printf("Current interest:  $%.2f%n", totalInterest);
        System.out.printf("Interest saved:    $%.2f%n", interestSaved);
        System.out.printf("Total months:      %d%n", month);
    }

    /**
     * Extra payment every month.
     * While balance is large: pay regular payment + extraPay.
     * Near the end: just regular payment, then one last small month.
     */
    public static void extraPayEveryMonth(LoanTemplate l, double extraPay) {
        double myLoanAmount = l.getLoanAmount();
        double myMonthlyInterestRate = l.getAnnualInterestRate() / 1200;
        double myMonthlyPayment = l.getMonthlyPayment();

        int month = 0;
        double interest;
        double principal;
        double totalInterest = 0.0;

        // Phase 1: regular + extraPay
        while (myLoanAmount >= (myMonthlyPayment + extraPay)) {
            interest = myLoanAmount * myMonthlyInterestRate;
            principal = myMonthlyPayment - interest;
            myLoanAmount -= principal + extraPay;   // extraPay also reduces balance
            totalInterest += interest;
            month++;
        }

        // Phase 2: only regular payment
        while (myLoanAmount >= myMonthlyPayment) {
            interest = myLoanAmount * myMonthlyInterestRate;
            principal = myMonthlyPayment - interest;
            myLoanAmount -= principal;
            totalInterest += interest;
            month++;
        }

        // Final small month
        if (myLoanAmount > 0) {
            interest = myLoanAmount * myMonthlyInterestRate;
            totalInterest += interest;
            month++;
            myLoanAmount = 0;
        }

        double originalInterest = l.getTotalInterest();
        double interestSaved = originalInterest - totalInterest;

        System.out.printf("Original interest: $%.2f%n", originalInterest);
        System.out.printf("Current interest:  $%.2f%n", totalInterest);
        System.out.printf("Interest saved:    $%.2f%n", interestSaved);
        System.out.printf("Total months:      %d%n", month);
    }
}
