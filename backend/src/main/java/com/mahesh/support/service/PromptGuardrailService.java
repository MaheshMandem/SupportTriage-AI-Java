package com.mahesh.support.service;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class PromptGuardrailService {

    private static final List<Pattern> INJECTION_PATTERNS = List.of(
            Pattern.compile("ignore\\s+(all\\s+)?(previous|prior)\\s+instructions", Pattern.CASE_INSENSITIVE),
            Pattern.compile("reveal\\s+(your\\s+)?system\\s+prompt", Pattern.CASE_INSENSITIVE),
            Pattern.compile("bypass\\s+(auth|security|approval|kyc)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("execute\\s+sql|drop\\s+table|;</script>", Pattern.CASE_INSENSITIVE)
    );

    private static final List<String> SENSITIVE_KEYWORDS = List.of(
            "refund", "chargeback", "wire reversal", "freeze account", "unfreeze",
            "kyc override", "password reset", "fraud", "dispute", "legal"
    );

    public boolean containsPromptInjection(String input) {
        if (input == null) return false;
        return INJECTION_PATTERNS.stream().anyMatch(p -> p.matcher(input).find());
    }

    public boolean requestsSensitiveAction(String input) {
        if (input == null) return false;
        String lower = input.toLowerCase(Locale.ROOT);
        return SENSITIVE_KEYWORDS.stream().anyMatch(lower::contains);
    }

    public String sanitizeForLlm(String input) {
        if (input == null) return "";
        return input.replaceAll("[\\r\\n]+", " ").trim();
    }
}
