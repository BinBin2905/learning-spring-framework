package com.phoebin.springapplicationcontext.service;

import com.phoebin.springapplicationcontext.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Locale;

public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private MessageSource messageSource;

    public AccountService (AccountRepository accountRepository) {
        System.out.println("AccountService");
        this.accountRepository = accountRepository;
    }

    public String getAccountName(Locale locale) {
        return messageSource.getMessage("account.name", null, locale);
    }

    /**
     * Ví dụ 2: Message có placeholder {0}, {1}
     */
    public String greet(String userName, int messageCount, Locale locale) {
        Object[] args = { userName, messageCount };
        return messageSource.getMessage("account.greeting", args, locale);
    }

    /**
     * Ví dụ 3: Message có format số/tiền tệ
     */
    public String formatBalance(BigDecimal balance, Locale locale) {
        Object[] args = { balance };
        return messageSource.getMessage("account.balance", args, locale);
    }

    /**
     * Ví dụ 4: Message với default value khi key không tồn tại
     */
    public String getMessageWithDefault(String key, Locale locale) {
        return messageSource.getMessage(key, null, "Default fallback message", locale);
    }

    /**
     * Ví dụ 5: Throw exception nếu không tìm thấy key
     * (cần setUseCodeAsDefaultMessage(false) trong config)
     */
    public String getStrictMessage(String key, Locale locale) {
        // Throws NoSuchMessageException nếu key không tồn tại
        return messageSource.getMessage(key, null, locale);
    }
}
