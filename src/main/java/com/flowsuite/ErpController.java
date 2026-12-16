package com.flowsuite;

import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@Controller
public class ErpController {
    private final AppUserRepo userRepo;
    private final ClientRepo clientRepo;
    private final ProjectRepo projectRepo;
    private final TaskRepo taskRepo;
    private final TimeLogRepo timeLogRepo;
    private final InvoiceRepo invoiceRepo;
    private final ExpenseRepo expenseRepo;
    private final PdfExportService pdfService;

    public ErpController(AppUserRepo userRepo, ClientRepo clientRepo, ProjectRepo projectRepo,
                         TaskRepo taskRepo, TimeLogRepo timeLogRepo, InvoiceRepo invoiceRepo,
                         ExpenseRepo expenseRepo, PdfExportService pdfService) {
        this.userRepo = userRepo; this.clientRepo = clientRepo; this.projectRepo = projectRepo;
        this.taskRepo = taskRepo; this.timeLogRepo = timeLogRepo; this.invoiceRepo = invoiceRepo;
        this.expenseRepo = expenseRepo; this.pdfService = pdfService;
    }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/")
    public String dashboard(Authentication auth, Model model) {
        AppUser currentUser = userRepo.findByUsername(auth.getName()).orElseThrow();
        model.addAttribute("user", currentUser);

        List<Project> projects;
        List<Invoice> invoices;
        if ("CLIENT".equals(currentUser.getRole()) && currentUser.getClientId() != null) {
            projects = projectRepo.findByClientId(currentUser.getClientId());
            invoices = invoiceRepo.findByClientId(currentUser.getClientId());
        } else {
            projects = projectRepo.findAll();
            invoices = invoiceRepo.findAll();
        }

        List<Client> clients = clientRepo.findAll();
        List<TaskItem> tasks = taskRepo.findAll();
        List<TimeLog> logs = timeLogRepo.findAll();
        List<Expense> expenses = expenseRepo.findAll();

        double paidRevenue = invoices.stream().filter(i -> "PAID".equals(i.getStatus())).mapToDouble(Invoice::getTotalAmount).sum();
        double unpaidRevenue = invoices.stream().filter(i -> !"PAID".equals(i.getStatus())).mapToDouble(Invoice::getTotalAmount).sum();
        double totalExpenses = expenses.stream().mapToDouble(Expense::getAmount).sum();
        double unbilledAmount = logs.stream().filter(l -> !l.isBilled()).mapToDouble(TimeLog::getAmount).sum();

        model.addAttribute("clients", clients);
        model.addAttribute("projects", projects);
        model.addAttribute("tasks", tasks);
        model.addAttribute("logs", logs);
        model.addAttribute("invoices", invoices);
        model.addAttribute("expenses", expenses);
        model.addAttribute("paidRevenue", paidRevenue);
        model.addAttribute("unpaidRevenue", unpaidRevenue);
        model.addAttribute("totalExpenses", totalExpenses);
        model.addAttribute("netProfit", paidRevenue - totalExpenses);
        model.addAttribute("unbilledAmount", unbilledAmount);
        model.addAttribute("today", LocalDate.now().toString());
        return "dashboard";
    }

    @PostMapping("/clients/add")
    public String addClient(@RequestParam String companyName, @RequestParam String contactPerson,
                            @RequestParam String email, @RequestParam String phone, @RequestParam String industry) {
        clientRepo.save(new Client(companyName, contactPerson, email, phone, industry));
        return "redirect:/";
    }

    @PostMapping("/projects/add")
    public String addProject(@RequestParam String name, @RequestParam Long clientId,
                             @RequestParam Double budget, @RequestParam Double hourlyRate,
                             @RequestParam String deadline, @RequestParam String description) {
        Client c = clientRepo.findById(clientId).orElseThrow();
        projectRepo.save(new Project(name, c.getId(), c.getCompanyName(), "ACTIVE", budget, hourlyRate, deadline, description));
        return "redirect:/";
    }

    @PostMapping("/tasks/add")
    public String addTask(@RequestParam Long projectId, @RequestParam String title,
                          @RequestParam String assignee, @RequestParam String priority) {
        Project p = projectRepo.findById(projectId).orElseThrow();
        taskRepo.save(new TaskItem(p.getId(), p.getName(), title, assignee, priority, "TODO"));
        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/status")
    public String updateTaskStatus(@PathVariable Long id, @RequestParam String status) {
        taskRepo.findById(id).ifPresent(t -> { t.setStatus(status); taskRepo.save(t); });
        return "redirect:/";
    }

    @PostMapping("/timelogs/add")
    public String addTimeLog(Authentication auth, @RequestParam Long projectId,
                             @RequestParam String workDate, @RequestParam Double hours, @RequestParam String note) {
        AppUser u = userRepo.findByUsername(auth.getName()).orElseThrow();
        Project p = projectRepo.findById(projectId).orElseThrow();
        timeLogRepo.save(new TimeLog(p.getId(), p.getName(), u.getFullName(), workDate, hours, p.getHourlyRate(), note, false));
        return "redirect:/";
    }

    @PostMapping("/invoices/generate")
    public String generateInvoiceFromLogs(@RequestParam Long projectId, @RequestParam(defaultValue = "20") Double taxPercent) {
        Project p = projectRepo.findById(projectId).orElseThrow();
        List<TimeLog> unbilled = timeLogRepo.findByProjectIdAndBilledFalse(projectId);
        double subtotal = unbilled.stream().mapToDouble(TimeLog::getAmount).sum();
        if (subtotal <= 0) subtotal = p.getHourlyRate() * 5.0;
        for (TimeLog log : unbilled) { log.setBilled(true); timeLogRepo.save(log); }
        String invNum = "INV-" + LocalDate.now().getYear() + "-" + (1000 + invoiceRepo.count() + 1);
        invoiceRepo.save(new Invoice(invNum, p.getClientId(), p.getClientName(), p.getName(),
                LocalDate.now().toString(), LocalDate.now().plusDays(14).toString(), subtotal, taxPercent, "UNPAID"));
        return "redirect:/";
    }

    @PostMapping("/invoices/{id}/pay")
    public String markInvoicePaid(@PathVariable Long id) {
        invoiceRepo.findById(id).ifPresent(inv -> { inv.setStatus("PAID"); invoiceRepo.save(inv); });
        return "redirect:/";
    }

    @GetMapping("/invoices/{id}/pdf")
    public ResponseEntity<byte[]> downloadInvoicePdf(@PathVariable Long id) {
        Invoice inv = invoiceRepo.findById(id).orElseThrow();
        byte[] pdfBytes = pdfService.generateInvoicePdf(inv);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + inv.getInvoiceNumber() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @GetMapping("/reports/invoices.csv")
    public ResponseEntity<byte[]> exportInvoicesCsv() {
        StringBuilder sb = new StringBuilder("InvoiceNumber,Client,Project,IssueDate,DueDate,Subtotal,TaxPercent,TotalAmount,Status\n");
        for (Invoice i : invoiceRepo.findAll()) {
            sb.append(String.format("%s,\"%s\",\"%s\",%s,%s,%.2f,%.1f,%.2f,%s\n",
                    i.getInvoiceNumber(), i.getClientName(), i.getProjectName(), i.getIssueDate(),
                    i.getDueDate(), i.getSubtotal(), i.getTaxPercent(), i.getTotalAmount(), i.getStatus()));
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=flowsuite-financial-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    @PostMapping("/expenses/add")
    public String addExpense(@RequestParam String title, @RequestParam String category,
                             @RequestParam Double amount, @RequestParam String expenseDate) {
        expenseRepo.save(new Expense(title, category, amount, expenseDate));
        return "redirect:/";
    }
}
