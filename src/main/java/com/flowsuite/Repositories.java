package com.flowsuite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

interface AppUserRepo extends JpaRepository<AppUser, Long> { Optional<AppUser> findByUsername(String username); }
interface ClientRepo extends JpaRepository<Client, Long> {}
interface ProjectRepo extends JpaRepository<Project, Long> { List<Project> findByClientId(Long clientId); }
interface TaskRepo extends JpaRepository<TaskItem, Long> {}
interface TimeLogRepo extends JpaRepository<TimeLog, Long> { List<TimeLog> findByProjectIdAndBilledFalse(Long projectId); }
interface InvoiceRepo extends JpaRepository<Invoice, Long> { List<Invoice> findByClientId(Long clientId); }
interface ExpenseRepo extends JpaRepository<Expense, Long> {}
