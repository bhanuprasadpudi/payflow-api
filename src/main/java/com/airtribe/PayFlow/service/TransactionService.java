package com.airtribe.PayFlow.service;

import com.airtribe.PayFlow.entity.Transaction;
import com.airtribe.PayFlow.entity.User;
import com.airtribe.PayFlow.repository.TransactionRepository;
import com.airtribe.PayFlow.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    // Ensure balance updates and transaction persist atomically
    @Transactional
    public Transaction sendMoney(Transaction transaction) {
        String senderUpi = transaction.getSenderUpiId();
        String receiverUpi = transaction.getReceiverUpiId();
        BigDecimal amount = transaction.getAmount();

        if (senderUpi == null || receiverUpi == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "senderUpiId and receiverUpiId are required");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be positive");
        }

        User sender = userRepository.findByUpiId(senderUpi)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "sender not found"));
        User receiver = userRepository.findByUpiId(receiverUpi)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "receiver not found"));

        if (sender.getBalance() == null) sender.setBalance(BigDecimal.ZERO);
        if (receiver.getBalance() == null) receiver.setBalance(BigDecimal.ZERO);

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "insufficient balance");
        }

        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        userRepository.save(sender);
        userRepository.save(receiver);

        return transactionRepository.save(transaction);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }
}
