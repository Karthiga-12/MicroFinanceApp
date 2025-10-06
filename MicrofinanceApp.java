package JavaExperiments;
import java.util.*;
public class MicrofinanceApp {
static class Customer { private int id; private String name; private String email;
public Customer(int id, String name, String email) {
this.id = id; this.name = name; this.email = email;
}
public int getId() { return id; }
public String getName() { return name; }
public String getEmail() { return email; }
@Override
public String toString() {
return "Customer[ID=" + id + ", Name=" + name + ", Email=" + email + "]";
}
}
static class LoanProduct { private int id; private String name;
private double interestRate;
private int termMonths;

public LoanProduct(int id, String name, double interestRate, int termMonths)
{
this.id = id;
this.name = name; this.interestRate = interestRate; this.termMonths = termMonths;
}

public int getId() { return id; }
public String getName() { return name; }
public double getInterestRate() { return interestRate; }
public int getTermMonths() { return termMonths; }
@Override
public String toString() {
return "LoanProduct[ID=" + id + ", Name=" + name + ", Interest=" + interestRate +
"%, Term=" + termMonths + " months]";
}
}
static class Loan {
private int id;
private Customer customer; private LoanProduct product; private double principal; private boolean approved; private boolean disbursed;
private List<RepaymentSchedule> scheduleList = new ArrayList<>();
private String status = "Pending";
public Loan(int id, Customer customer, LoanProduct product, double principal)
{
this.id = id; this.customer = customer; this.product = product;
this.principal = principal;
}
public int getId() { return id; }
public Customer getCustomer() { return customer; } public LoanProduct getProduct() { return product; } public double getPrincipal() { return principal; } public boolean isApproved() { return approved; }
 
public boolean isDisbursed() { return disbursed; }
public String getStatus() { return status; }
public List<RepaymentSchedule> getScheduleList() { return scheduleList; }
public void approveLoan() { this.approved = true; this.status = "Approved";
}

public void disburseLoan() {
if (!approved) {
System.out.println("Loan must be approved before disbursement.");
return;
}
this.disbursed = true; this.status = "Active"; generateSchedule();
}

private void generateSchedule() {
double monthlyRate = product.getInterestRate() / 100 / 12;
int n = product.getTermMonths();
double emi = (principal * monthlyRate * Math.pow(1 + monthlyRate, n)) / (Math.pow(1 + monthlyRate, n) - 1);
double balance = principal;
for (int i = 1; i <= n; i++) {
double interest = balance * monthlyRate; double principalPart = emi - interest; balance -= principalPart;
scheduleList.add(new RepaymentSchedule(i, principalPart, interest,balance));
}
}
public void recordRepayment(double amount, int installmentNo) {
if (installmentNo <= 0 || installmentNo > scheduleList.size()) { System.out.println("Invalid installment number.");
return;
}
RepaymentSchedule rs = scheduleList.get(installmentNo - 1);
if (rs.isPaid()) {
System.out.println("Installment already paid.");
return;
}
if (amount < rs.getInstallmentAmount()) {
System.out.println("Partial payment detected. Penalty may apply."); rs.setPenalty(new Penalty(100)); // flat penalty
}
rs.setPaid(true);
if (installmentNo == scheduleList.size()) {
this.status = "Closed";
}
System.out.println("Repayment recorded successfully.");
}
 
@Override
public String toString() {
return "Loan[ID=" + id + ", Customer=" + customer.getName() + ", Principal=" + principal + ", Status=" + status + "]";
}
}
static class RepaymentSchedule { private int installmentNo; private double principal; private double interest; private double balance; private boolean paid = false; private Penalty penalty;
public RepaymentSchedule(int installmentNo, double principal, double
interest, double balance) {
this.installmentNo = installmentNo; this.principal = principal; this.interest = interest; this.balance = balance;
}
public double getInstallmentAmount() {
return principal + interest;
}

public boolean isPaid() { return paid; }
public void setPaid(boolean paid) { this.paid = paid; }
public void setPenalty(Penalty penalty) { this.penalty = penalty; } @Override
public String toString() {
return "Installment " + installmentNo +
" [Principal=" + String.format("%.2f", principal) + ", Interest=" + String.format("%.2f", interest) + ", Balance=" + String.format("%.2f", balance) +
", Paid=" + paid +
(penalty != null ? ", Penalty=" + penalty.getAmount() : "") + "]";
}
}
static class Penalty {
private double amount;
public Penalty(double amount) { this.amount = amount; }
public double getAmount() { return amount; }
}
public static void main(String[] args) {
 
Scanner sc = new Scanner(System.in); List<Customer> customers = new ArrayList<>(); List<LoanProduct> products = new ArrayList<>(); List<Loan> loans = new ArrayList<>();
int customerId = 1, productId = 1, loanId = 1;

while (true) {
System.out.println("\n--- Microfinance Loan System ---"); System.out.println("1. Add Customer"); System.out.println("2. Add Loan Product"); System.out.println("3. Approve Loan"); System.out.println("4. Disburse Loan"); System.out.println("5. Generate Schedule"); System.out.println("6. Record Repayment"); System.out.println("7. View Outstanding"); System.out.println("8. Exit");
System.out.print("Enter choice: ");
int choice = sc.nextInt(); sc.nextLine();

switch (choice) {
case 1:
System.out.print("Enter name: "); String name = sc.nextLine(); System.out.print("Enter email: "); String email = sc.nextLine();
customers.add(new Customer(customerId++, name, email)); System.out.println("Customer added.");
break;

case 2:
System.out.print("Enter product name: "); String pname = sc.nextLine(); System.out.print("Enter interest rate (%): "); double rate = sc.nextDouble(); System.out.print("Enter term (months): ");
int term = sc.nextInt();
products.add(new LoanProduct(productId++, pname, rate, term)); System.out.println("Loan product added.");
break;

case 3:
if (customers.isEmpty() || products.isEmpty()) { System.out.println("Add customer and product first."); break;
}
System.out.println("Select Customer ID: "); customers.forEach(System.out::println);
int cid = sc.nextInt();
System.out.println("Select Product ID: "); products.forEach(System.out::println);
int pid = sc.nextInt();
 
System.out.print("Enter principal amount: ");
double amount = sc.nextDouble();
Customer c = customers.stream().filter(x -> x.getId() == cid).findFirst().orElse(null);
LoanProduct p = products.stream().filter(x -> x.getId() == pid).findFirst().orElse(null);

if (c != null && p != null) {
Loan loan = new Loan(loanId++, c, p, amount); loan.approveLoan();
loans.add(loan);
System.out.println("Loan approved: " + loan);
}
break;

case 4:
System.out.println("Select Loan ID: "); loans.forEach(System.out::println);
int lid = sc.nextInt();
Loan loan = loans.stream().filter(x -> x.getId() == lid).findFirst().orElse(null);
if (loan != null) { loan.disburseLoan();
System.out.println("Loan disbursed.");
}
break;
case 5:
loans.forEach(l -> { System.out.println(l);
l.getScheduleList().forEach(System.out::println);
});
break;
case 6:
System.out.println("Enter Loan ID: ");
int loanid = sc.nextInt(); System.out.println("Enter installment no: "); int inst = sc.nextInt(); System.out.println("Enter amount: ");
double pay = sc.nextDouble();
Loan l = loans.stream().filter(x -> x.getId() == loanid).findFirst().orElse(null);
if (l != null) { l.recordRepayment(pay, inst);
}
break;
case 7:
loans.forEach(System.out::println);
break; case 8:
 
System.out.println("Exiting..."); sc.close();
return;
default:
System.out.println("Invalid choice.");
}
}
}
}
