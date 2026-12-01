# Sprint 7 Review Report

*Scrum Master: Kseniia Shlenskaia*

*Team: Kseniia Shlenskaia, Veikka Liukkonen and Luara Moreira Da Silva*

*Dates: 17.11. - 01.12.*

## Summary of Work Done

The team tested the application, fixed bugs, updated project documents, and set up Jenkins, Docker and SonarQube.

The team ran automated tests, completed User Acceptance Testing and carried out a heuristic evaluation. The issues found during UAT and the heuristic evaluation became bug cards in Trello and bugs in the [Bug Tracking](../Bug_Tracking.md) table. The team fixed the serious bugs and closed the cards after other team members reviewed and retested the fixes.

The team reviewed the Sprint 7 Trello backlog.

## Functional Task Details

### New Features and User Stories

The team updated the [User Story Map](../User_story_map.md) with localization user stories from Trello. The team reviewed the user stories and confirmed that they match the implemented features.

### Challenges

The GitHub Actions static analysis workflow failed on every run. The team fixed the workflow, and the checks now pass.

SonarCloud gave the project an E rating. The team fixed the reported issues, and the ratings are now A.

### Unit and Integration Testing

The team ran 367 automated unit, integration and JavaFX UI tests after code cleanup.

The team created and maintained the [Bug Tracking](../Bug_Tracking.md) table. The table contains each bug, steps to reproduce it, priority, owner, status and solution.

### SonarQube Report

The team used SonarQube, PMD, CPD, Checkstyle and SpotBugs. The SonarQube report shows Security A, Reliability A and Maintainability A.

![SonarQube report](../Sonar_Qube_Report.png)

## Non-functional Task Details

### Performance Testing

The team ran performance tests on a text with 100,000 words. The tests `testAnalyzeLargeTextPerformance` and `testSearchLargeTextPerformance` check that analysis and search finish in less than 5 seconds.

### Heuristic Evaluation

The team completed a heuristic evaluation and created a final [heuristic evaluation report](../Heuristic%20Evaluation%20Report.md). Serious usability issues were added to Trello and the [Bug Tracking](../Bug_Tracking.md) table as bugs, and the team fixed them (for example, the search field was not cleared when a new analysis started, some interface text was cut off, and the Tracked Words counter did not update).

### Acceptance Testing

The team created the [Acceptance Test Plan](../Acceptance_Test_Plan.md). It contains acceptance criteria, a coverage matrix, functional test cases, usability test cases, performance test cases and reliability test cases.

The team completed User Acceptance Testing based on Acceptance Test Plan. Each team member filled in a UAT test sheet. The team also created a shared UAT summary. The files are in [`Documents/uat`](../uat/).

The issues found during UAT were added as bug cards to Trello and as bugs to the [Bug Tracking](../Bug_Tracking.md) table (for example, Fuzzy and Whole word could be turned on at the same time).

Fixes for other UAT bugs are in review (a TXT file over 50 MB was not rejected, a damaged PDF showed a technical error message, and the Save Findings button still worked after logout).

### Security Testing

The team checked the code with SonarQube and SpotBugs. SonarQube found a database password written directly in the GitHub Actions workflow. The team moved the password to an environment variable. The Security rating improved from E to A.

UAT found that the Save Findings button still worked after the user logged out. A Trello card was created for this bug.

### UI/UX Improvements and Code Optimizations

The team improved the analysis screen based on the bugs found during UAT and the heuristic evaluation. The search field clears at the right time. Search options work together correctly. The tracked words counter updates. Interface text is no longer cut off. The team also fixed Japanese text that showed as empty squares in Docker.

The team cleaned up the code and fixed issues reported by SonarQube, PMD, CPD, Checkstyle and SpotBugs (for example, a paragraph-splitting regular expression that could crash on very large texts). The Reliability rating improved from C to A.

The team reviewed code before merging changes. Each bug fix was reviewed by another team member before the card was closed.

## Documentation Updates

- [Acceptance Test Plan](../Acceptance_Test_Plan.md)
- [Test Plan](../Test_Plan.md)
- UAT test sheets and [UAT summary](../uat/Sprint7_UAT_Team_Summary.pdf)
- [Heuristic evaluation report](../Heuristic%20Evaluation%20Report.md)
- [Bug Tracking](../Bug_Tracking.md) table
- SonarQube reports: each team member runs a local SonarQube analysis through Jenkins. The team also has a [published SonarCloud report](https://sonarcloud.io/project/overview?id=veiston_Alexandria-The-Text-Analysis-Tool) that GitHub Actions updates after every push. It helps the team check commits and pull requests right away.
- [User Story Map](../User_story_map.md)
- [Deployment](../Deployment%20Diagram.png), [package](../Package%20Diagram.png), [sequence](../Sequence%20Diagram.png), [class](../Class%20Diagram.png) and [activity](../Activity%20Diagram.png) diagrams
- [Jenkins setup documentation](../jenkins_setup.md). The Jenkins pipeline checks out `main`, builds the project, runs Maven tests, publishes JUnit and JaCoCo reports, sends the analysis to local SonarQube, builds the Docker image and pushes it to Docker Hub.

## Team Contributions

| Team Member Name | Assigned Tasks | Time Spent (hrs) | In-class tasks |
|---|---|---|---|
| Kseniia Shlenskaia | Heuristic evaluation of the project; Heuristic evaluation summary; Acceptance Test Plan; Review and confirmation of user story accuracy; SonarQube issues; Review of the Tracked Words counter fix; Review of the Fuzzy and Whole word fix | 6 h 40 min | UAT: Submitted<br><br>Heuristic evaluation: Submitted |
| Veikka Liukkonen | Test Plan; SonarCloud E rating; Fix for the failing static analysis workflow; Fix for the search field not clearing between analyses; Fix for cut-off interface text; Fix for Fuzzy and Whole word being on at the same time; Fix for the Tracked Words counter not updating; Heuristic evaluation of the project | > 4 h 10 min | UAT: Not Submitted<br><br>Heuristic evaluation: Submitted |
| Luara Moreira Da Silva | Heuristic evaluation of the project; User Acceptance Testing; Review and fix of the damaged PDF error message; Review and fix of files over 50 MB; Fix for the Save Findings button working after logout | N/A | UAT: Submitted<br><br>Heuristic evaluation: Submitted |
