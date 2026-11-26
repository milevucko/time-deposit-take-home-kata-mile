# Assessment advice (received by email)

Equal in weight to `README.md`. Kept verbatim so it can always be referenced.

## Before you touch any code

- Read the requirements, the existing code, the tests and the README. Work out what's already implemented, what's missing, and whether the existing code actually meets the requirements.
- Note any constraints, such as classes or methods you mustn't modify.
- If anything is unclear, ask the interviewer before you make assumptions.

## Write good tests first

- Add the missing tests before refactoring, so you have a safety net.
- Test edge cases and boundaries. For a 30-day limit, test 29, 30 and 31 days.
- Give tests descriptive names and meaningful assertions.
- Avoid redundant tests and heavy mocking. Test actual behaviour and outcomes, not whether a method was called.
- Use coverage as a guide only. A high percentage doesn't mean the tests are good. Every test should have a clear purpose and be able to catch a real defect.

## Respect the architecture

- Keep the entry point (for example, controllers), application layer, domain layer and infrastructure clearly separated.
- Make sure dependencies point in the right direction. Business logic shouldn't depend directly on persistence or other infrastructure details.
- Give each class and method one clear responsibility, remove duplication, and apply SOLID where it helps.
- Don't add abstractions or complexity without a clear benefit. Don't over-engineer.
- Make sure your refactoring improves code quality. Renaming classes and methods alone doesn't count.
- Check that each method really meets the requirements.

## Review all AI-generated code

- If you use AI tools, read every line of generated code and every generated test. Understand what it does and check that it's correct for this codebase.
- Remove dead code, unused methods and variables, and unnecessary complexity.
- Be able to explain every line in the final solution.

## Work in small steps

- Make small, incremental changes and run the relevant tests after each one.
- When the refactoring is done, run the full test suite.
- Review the whole solution, including the tests, before you finish. Passing tests don't prove the tests are testing the right things.

## Explain your thinking

- Say what you're doing and, more importantly, why.
- Be ready to justify your decisions, and consider the interviewer's suggestions and alternative approaches.
- Prioritise critical problems over cosmetic ones.

## The approach to follow

Requirements → code analysis → identify issues → tests → coverage review → refactoring → architecture and dependency review → dead code removal → final code review → full test suite run.

The aim is to show that you understand the problem, can spot weaknesses in the existing solution, and can make well-reasoned technical decisions. Writing the most code or the most sophisticated architecture doesn't earn credit.
