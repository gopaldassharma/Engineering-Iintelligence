---
name: java-security-review
description: Review Java and Spring Boot code for security vulnerabilities and recommend fixes.
---

# Java Security Review

When invoked:

1. Inspect the relevant Java source files.
2. Identify authentication and authorization weaknesses.
3. Check input validation and exception handling.
4. Identify hardcoded credentials and sensitive data exposure.
5. Recommend secure alternatives using Spring Security where appropriate.

## Output Format

Provide:

- Affected class and method
- Security issue
- Severity
- Recommended fix

## Rules

- Base findings only on inspected code.
- Do not invent vulnerabilities.
- Do not modify source files.
- Do not expose credentials or secrets.