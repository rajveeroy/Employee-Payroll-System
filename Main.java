import java.util.Scanner;
import java.util.*;

class InvalidSalaryException extends Exception {
    public InvalidSalaryException(String message) {
        super(message);
    }
}

class EmployeeNotFoundException extends Exception {
    public EmployeeNotFoundException(String message) {
        super(message);
    }
}

abstract class Employee {
    protected int id;
    protected String name;
    protected double basicSalary;
    protected double bonus;
    protected double overtime;

    public Employee(int id, String name, double basicSalary, double bonus, double overtime) {
        this.id = id;
        this.name = name;
        this.basicSalary = basicSalary;
        this.bonus = bonus;
        this.overtime = overtime;
    }

    public abstract double calculateSalary() throws InvalidSalaryException;

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }
}

class PermanentEmployee extends Employee {
    public PermanentEmployee(int id, String name, double basicSalary, double bonus, double overtime) {
        super(id, name, basicSalary, bonus, overtime);
    }

    @Override
    public double calculateSalary() throws InvalidSalaryException {
        double salary = basicSalary + bonus + (overtime * 200);
        if (salary < 0) throw new InvalidSalaryException("Salary cannot be negative!");
        return salary;
    }
}

class ContractualEmployee extends Employee {
    public ContractualEmployee(int id, String name, double basicSalary, double bonus, double overtime) {
        super(id, name, basicSalary, bonus, overtime);
    }

    @Override
    public double calculateSalary() throws InvalidSalaryException {
        double salary = basicSalary + (overtime * 100); // Contractual gets no bonus
        if (salary < 0) throw new InvalidSalaryException("Salary cannot be negative!");
        return salary;
    }
}

class Department {
    private String deptName;
    public Department(String deptName) {
        this.deptName = deptName;
    }

    public String getDeptName() {
        return deptName;
    }
}

class Payroll {
    private List<Employee> employees = new ArrayList<>();

    public void addEmployee(Employee emp) {
        employees.add(emp);
    }

    public Employee findEmployee(int id) throws EmployeeNotFoundException {
        return employees.stream()
                .filter(e -> e.getId() == id)
                .findFirst()
                .orElseThrow(() -> new EmployeeNotFoundException("Employee with ID " + id + " not found."));
    }

    public void exportMonthlyReport() {
        System.out.println("\n------ Monthly Payroll Report ------");
        for (Employee emp : employees) {
            try {
                System.out.println(emp.getId() + " | " + emp.getName() +
                        " | Salary: " + emp.calculateSalary());
            } catch (InvalidSalaryException e) {
                System.out.println(emp.getId() + " | " + emp.getName() + " | ERROR: " + e.getMessage());
            }
        }
    }
}

 class PayrollSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Payroll payroll = new Payroll();

        System.out.print("Enter number of employees: ");
        int n = sc.nextInt();
        sc.nextLine();

        for (int i = 0; i < n; i++) {
            System.out.println("\nEnter details for Employee " + (i + 1) + ":");
            System.out.print("ID: ");
            int id = sc.nextInt();
            sc.nextLine();
            System.out.print("Name: ");
            String name = sc.nextLine();
            System.out.print("Basic Salary: ");
            double basic = sc.nextDouble();
            System.out.print("Bonus: ");
            double bonus = sc.nextDouble();
            System.out.print("Overtime Hours: ");
            double overtime = sc.nextDouble();

            System.out.print("Type (1 = Permanent, 2 = Contractual): ");
            int type = sc.nextInt();

            Employee emp;
            if (type == 1) {
                emp = new PermanentEmployee(id, name, basic, bonus, overtime);
            } else {
                emp = new ContractualEmployee(id, name, basic, bonus, overtime);
            }
            payroll.addEmployee(emp);
        }

        payroll.exportMonthlyReport();

        System.out.print("\nEnter Employee ID to search: ");
        int searchId = sc.nextInt();
        try {
            Employee emp = payroll.findEmployee(searchId);
            System.out.println("Found Employee: " + emp.getName());
        } catch (EmployeeNotFoundException ex) {
             System.out.println(ex.getMessage());
        }

        sc.close();
    }
}