# SmartSpend
A small Java command-line expense tracker. Tracks category totals and budgets for the current calendar month, ranks spending and saves data locally. No external dependencies.

## BlueJ
Create a new project, add classes named SmartSpend and SmartSpendTest, and replace their contents with the corresponding Java files. Compile, then right-click SmartSpend and run main with {}. Run SmartSpendTest.main the same way to execute tests. Java 8 or newer is required.

## Terminal
`javac SmartSpend.java SmartSpendTest.java`

`java SmartSpend`

`java SmartSpendTest`

## Features and limitations
Category aggregation, exact decimal arithmetic, input validation, ranked summaries, monthly budget, local properties-file persistence. Each month uses a separate file in the working directory. No individual transaction history, editing, authentication or historical-month browsing. A zero budget is treated as unset for warnings. Do not publish personal expense files.

## Contributions
This version was generated with ChatGPT assistance. The user previously ran the initial version in BlueJ, tested repeated food expenses and identified an invalid numeric category through testing. The final version was tested in the assistant's Java environment; local BlueJ testing and publication remain to be completed by the user. Update this section with actual further contributions only.

## Suggested resume description (after local verification)
SmartSpend | AI-assisted Java project: Tested a command-line expense tracker featuring category aggregation, monthly budgets, ranked spending and local persistence; identified input-validation issues and verified program behavior.
