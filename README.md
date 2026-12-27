# SupportTriage-AI-Java — AI Customer Support Triage & Guardrail Platform

Full-stack customer support triage and escalation platform built with **Java 17, Spring Boot 3, Spring Security (JWT), Spring Data JPA, Redis, PostgreSQL, Gemini/Claude LLM Triage, and React + TypeScript**.

## Key Capabilities
- **Ticket Lifecycle State Machine:** `AI_HANDLED`, `PENDING_REVIEW`, `HUMAN_ESCALATED`, `RESOLVED`.
- **Prompt-Injection & Sensitive-Action Guardrails:** Detects prompt-injection attempts and sensitive banking actions (`refund`, `wire reversal`, `kyc override`) before LLM/tool dispatch.
- **Confidence-Gated Escalation & Handover Summaries:** Auto-resolves high-confidence Tier-1 inquiries (`>= 0.72`) and prepares structured agent handover summaries for escalations.

## Run Locally
```powershell
cd backend && mvn spring-boot:run
cd ../frontend && npm install && npm run dev
```

## Demo Accounts
- `customer` / `customer123` (`CUSTOMER`)
- `agent` / `agent123` (`AGENT`)
