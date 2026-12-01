
# Day 11 – AI Integration (Core Java)

## Topics Covered

### 1. Using AI for Java Development
- Using GitHub Copilot to generate Java boilerplate code.
- Generating POJOs, constructors, getters, setters, and collection logic.
- Understanding how AI can speed up Java development.

### 2. Prompt Engineering
- Difference between vague and specific prompts.
- Writing clear prompts with requirements and constraints.
- Comparing AI-generated code from different prompts.

### 3. Reviewing AI-Generated OOP Code
Learned to identify and fix common issues in AI-generated Java code:

- **Encapsulation:** Protecting fields using private access modifiers.
- **Internal List Exposure:** Avoiding direct returns of internal mutable collections.
- **equals() and hashCode():** Maintaining the contract between these methods.
- **Null Handling:** Preventing NullPointerException.
- **Collection Selection:** Choosing suitable collections such as ArrayList, HashSet, and HashMap.
- **Exception Handling:** Avoiding swallowed exceptions and handling errors properly.

## Hands-on Practice

### Prompt & Review Drill

1. Generate a `Student` POJO using a vague prompt.
2. Generate the same POJO using a specific prompt.
3. Compare both implementations.
4. Generate a `StudentService` class using AI.
5. Review the generated code and identify at least 5 issues.
6. Fix the identified issues and document the improvements.

## Deliverables

- `Student.java` – AI-generated POJO implementations.
- `StudentService.java` – AI-generated service class.
- `ReviewTable.md` – Comparison of AI-generated code issues and fixes.
- `AI-USAGE.md` – Record of at least 3 AI prompt and usage entries.

## Key Takeaways

- AI helps reduce repetitive Java coding.
- Specific prompts produce more relevant code.
- AI-generated code should never be accepted blindly.
- Always review OOP principles, data safety, null handling, and exception handling.
- Developers are responsible for code quality, correctness, and maintainability.

## Technologies Used

- Java
- GitHub Copilot / AI Coding Assistant
- Object-Oriented Programming (OOP)
- Java Collections Framework
