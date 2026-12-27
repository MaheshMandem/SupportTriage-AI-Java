package com.mahesh.support.security;

import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class DemoSupportUsers {

    private record DemoAccount(String password, SupportUser user) {}

    private static final Map<String, DemoAccount> ACCOUNTS = Map.of(
            "customer", new DemoAccount("customer123",
                    new SupportUser("customer", "Corporate Banking Client", "CUSTOMER")),
            "agent", new DemoAccount("agent123",
                    new SupportUser("agent", "Tier-2 Support Engineer", "AGENT"))
    );

    public Optional<SupportUser> authenticate(String username, String password) {
        if (username == null || password == null) return Optional.empty();
        DemoAccount acc = ACCOUNTS.get(username.trim().toLowerCase());
        if (acc != null && acc.password().equals(password)) {
            return Optional.of(acc.user());
        }
        return Optional.empty();
    }
}
