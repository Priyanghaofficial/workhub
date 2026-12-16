package workhub.entity;

import java.math.BigDecimal;
public class PayrollRecord extends Entity {
    private Employee employee;
    private BigDecimal grossPay = BigDecimal.ZERO;
    private BigDecimal deductions = BigDecimal.ZERO;

    public PayrollRecord() {
    }

    public PayrollRecord(int id, Employee employee, BigDecimal grossPay, BigDecimal deductions) {
        setId(id);
        setEmployee(employee);
        setGrossPay(grossPay);
        setDeductions(deductions);
    }

    public int getPayrollId() {
        return getId();
    }

    public void setPayrollId(int id) {
        setId(id);
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public BigDecimal getGrossPay() {
        return grossPay;
    }

    public void setGrossPay(BigDecimal grossPay) {
        this.grossPay = grossPay;
    }

    public BigDecimal getDeductions() {
        return deductions;
    }

    public void setDeductions(BigDecimal deductions) {
        this.deductions = deductions;
    }

    @Override
    public String toString() {
        return "PayrollRecord #" + getId() + " | employee=" + employee + " | grossPay=" + grossPay + " | deductions=" + deductions;
    }

    public BigDecimal calculateNetPay() {
        return grossPay.subtract(deductions);
    }
}
