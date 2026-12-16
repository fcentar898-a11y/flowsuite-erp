package com.flowsuite;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedData(AppUserRepo users, ClientRepo clients, ProjectRepo projects,
                               TaskRepo tasks, TimeLogRepo logs, InvoiceRepo invoices,
                               ExpenseRepo expenses, PasswordEncoder encoder) {
        return args -> {
            if (users.count() > 0) return;

            Client c1 = clients.save(new Client("Apex FinTech Corp", "Marcus Sterling", "m.sterling@apexfintech.io", "+1 415-890-2210", "Financial Technology"));
            Client c2 = clients.save(new Client("Nordic Health Group", "Dr. Astrid Lind", "astrid@nordichealth.se", "+46 8 555 1200", "Healthcare & MedTech"));

            users.save(new AppUser("admin", encoder.encode("admin123"), "Alex Mercer (Agency Owner)", "ADMIN", 150.0, null));
            users.save(new AppUser("member", encoder.encode("member123"), "Elena Vance (Senior Developer)", "MEMBER", 95.0, null));
            users.save(new AppUser("client", encoder.encode("client123"), "Marcus Sterling (Apex FinTech)", "CLIENT", 0.0, c1.getId()));

            Project p1 = projects.save(new Project("Core Banking API & Client Portal", c1.getId(), c1.getCompanyName(), "ACTIVE", 18500.0, 120.0, "2026-12-30", "Enterprise REST API integration and customer dashboard."));
            Project p2 = projects.save(new Project("Telemedicine Scheduling Platform", c2.getId(), c2.getCompanyName(), "ACTIVE", 12000.0, 110.0, "2027-01-20", "HIPAA-ready patient booking and video consultation portal."));

            tasks.save(new TaskItem(p1.getId(), p1.getName(), "OAuth2 & Role-Based Security Audit", "Elena Vance", "HIGH", "DONE"));
            tasks.save(new TaskItem(p1.getId(), p1.getName(), "Automated PDF Statement Generator", "Alex Mercer", "HIGH", "IN_PROGRESS"));
            tasks.save(new TaskItem(p2.getId(), p2.getName(), "Patient Appointment Calendar UI", "Elena Vance", "MEDIUM", "TODO"));

            logs.save(new TimeLog(p1.getId(), p1.getName(), "Elena Vance", "2026-12-14", 6.5, 120.0, "Implemented JWT & role permissions", false));
            logs.save(new TimeLog(p1.getId(), p1.getName(), "Alex Mercer", "2026-12-15", 4.0, 120.0, "Database schema optimization", false));
            logs.save(new TimeLog(p2.getId(), p2.getName(), "Elena Vance", "2026-12-15", 5.0, 110.0, "Wireframes & REST endpoints", true));

            invoices.save(new Invoice("INV-2026-1001", c1.getId(), c1.getCompanyName(), p1.getName(), "2026-12-01", "2026-12-15", 4200.0, 20.0, "PAID"));
            invoices.save(new Invoice("INV-2026-1002", c2.getId(), c2.getCompanyName(), p2.getName(), "2026-12-10", "2026-12-25", 2750.0, 20.0, "UNPAID"));

            expenses.save(new Expense("AWS Production Cluster & RDS", "Cloud Infrastructure", 340.0, "2026-12-05"));
            expenses.save(new Expense("JetBrains & CI/CD Pipeline Licenses", "Software & Tools", 180.0, "2026-12-08"));
        };
    }
}
