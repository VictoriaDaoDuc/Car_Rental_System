package com.example.carrental.controller;

import com.example.carrental.model.Transaction;
import com.example.carrental.service.TransactionService;
import com.example.carrental.service.UserService;
import com.example.carrental.utils.SecurityUtil;
import com.example.carrental.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/my-wallet")
public class MyWalletController {

    private final WalletService walletService;
    private final TransactionService transactionService;
    private final UserService userService;

    @GetMapping
    public String listMyWallet(Model model,
                               @AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam(required = false) LocalDate from,
                               @RequestParam(required = false) LocalDate to) {

        String role = SecurityUtil.getCurrentUserRole();
        Long currentUserId = userService.getIdByEmailAndRole(userDetails.getUsername(), role);
        if (currentUserId == null) {
            throw new RuntimeException("User not found for email " + userDetails.getUsername() + " and role " + role);
        }

        model.addAttribute("currentUserId", currentUserId);
        model.addAttribute("userRole", role);

        Double walletBalance = walletService.getWalletBalance(currentUserId, role);
        model.addAttribute("walletBalance", walletBalance);

        LocalDateTime startDate = null;
        LocalDateTime endDate = null;
        List<Transaction> transactionHistory;

        if (from != null || to != null) {
            startDate = (from != null) ? from.atStartOfDay() : null;
            endDate = (to != null) ? to.atTime(23, 59, 59) : null;

            transactionHistory = transactionService.getTransactionHistory(currentUserId, role, startDate, endDate);
        } else {
            transactionHistory = transactionService.getTransactionsByUser(currentUserId, role);
        }

        model.addAttribute("transactionList", transactionHistory);
        model.addAttribute("from", from);
        model.addAttribute("to", to);

        return "my-wallet";
    }

    @PostMapping("/top-up")
    public String handleTopUp(@RequestParam("amount") Double amount,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        try {

            String role = SecurityUtil.getCurrentUserRole();
            Long userId = userService.getIdByEmailAndRole(userDetails.getUsername(), role);

            walletService.topUpWallet(userId, role, amount);
            redirectAttributes.addFlashAttribute("successMessage", "Top-up succeed: " + amount + " USD.");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Top-up failed: " + e.getMessage());
        }

        return "redirect:/my-wallet";
    }


    @PostMapping("/withdraw")
    public String handleWithdraw(@RequestParam("amount") String amountString,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes redirectAttributes) {
        try {
            String role = SecurityUtil.getCurrentUserRole();
            Long userId = userService.getIdByEmailAndRole(userDetails.getUsername(), role);
            Double amount;


            if ("ALL_BALANCE".equals(amountString)) {
                amount = walletService.getWalletBalance(userId, role);
            } else {
                amount = Double.parseDouble(amountString);
            }

            if (amount <= 0) {
                throw new IllegalArgumentException("Money withdraw must be > 0");
            }

            walletService.withdrawWallet(userId, role, amount);
            redirectAttributes.addFlashAttribute("successMessage", "Withdraw succeed: " + amount + " USD.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Withdraw failed: " + e.getMessage());
        }

        return "redirect:/my-wallet";
    }
}
