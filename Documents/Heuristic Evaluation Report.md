# Heuristic Evaluation Summary Report

## Evaluation Overview

We evaluated Alexandria Text Analysis using Nielsen’s ten usability heuristics. Each team member evaluated the application individually. We then combined the results into one report.

Each issue was rated on a severity scale from 0 to 4, and possible improvements were suggested.

## Severity Rating Scale

- 0 – Not a usability problem
- 1 – Cosmetic problem
- 2 – Minor usability problem
- 3 – Major usability problem
- 4 – Usability catastrophe

## Evaluation Findings

| Heuristic | Description of the Issue | Screenshot | Severity | Suggested Improvement |
|---|---|---|---|---|
| H1-1: Simple & natural dialog | It is unclear how to create and save a term analysis. The Save findings button does not explain which types of analysis will be saved. | | 2 | Make the process clearer and add separate options for saving text and term analyses. |
| H1-1: Simple & natural dialog | The Paste Text form requires a project name and a file name, even though the user does not upload a file. | | 2 | Remove the File Name field or make it optional. |
| H1-2: Speak the users’ language | Some analysis terms and features are difficult to understand without reading the User Guide. | | 1 | Add tooltips with short explanations of terms and features. |
| H1-2: Speak the users’ language | The shared words panel asks users to run a comparison, even though the comparison is already complete. | | 2 | Show "No shared words found" when there are no shared words. |
| H1-2: Speak the users’ language | The meaning of "Open with" and "Manual" in the Library is unclear. | | 1 | Use clearer names, such as "Open in..." and "Pasted text". |
| H1-3: Minimize users’ memory load | Users must press Enter to start a search. There is no visible search button. | | 2 | Add a search button and keep the Enter shortcut. |
| H1-3: Minimize users’ memory load | The Compare screen shows shortened file names instead of project names. Users need to remember which document belongs to which project. | | 2 | Show project names and full file names in tooltips. |
| H1-3: Minimize users’ memory load | Users cannot see the current zoom level of the document. | | 1 | Show the zoom percentage between the zoom buttons. |
| H1-4: Consistency | The application uses different terms for the same actions, such as "Run" and "Open", or "Select" and "Choose". | | 1 | Use the same terms in buttons, messages, and instructions. |
| H1-4: Consistency | When deleting a project, the confirmation message refers to an analysis. | | 2 | Change the message to refer to the project. |
| H1-4: Consistency | The Analyze and Compare screens have different header layouts and heading styles. | | 1 | Use the same header and heading styles on both screens. |
| H1-4: Consistency | The application uses both British and American spelling. | | 1 | Use one spelling standard in all English texts. |
| H1-5: Feedback | If saving, editing, or deleting a quotation fails, the user receives no error message. The error only appears in the console. | | 3 | Show error messages when an action fails and confirmation messages when it succeeds. |
| H1-5: Feedback | The Tracked Words counter did not update when search filters returned zero results. | | 2 | Fixed during Sprint 7. The counter now updates correctly. |
| H1-6: Clearly marked exits | Users cannot undo the deletion of texts, saved analyses, or accounts. | | 2 | Consider adding an Undo option or a temporary trash folder. |
| H1-7: Shortcuts | Users cannot close modal windows by pressing Esc. | | 1 | Allow users to close modal windows with Esc. |
| H1-7: Shortcuts | Users cannot go directly to a specific document page. | | 2 | Allow users to enter a page number on the Analyze and Compare screens. |
| H1-7: Shortcuts | Common actions, such as creating a project and saving findings, have no keyboard shortcuts. | | 2 | Add keyboard shortcuts for common actions and show them in tooltips. |
| H1-8: Precise & constructive error messages | Some error messages contain technical details. Others do not explain what went wrong or how to fix it. | | 2 | Use simple error messages that explain the problem and what to do next. Keep technical details in the logs. |
| H1-9: Prevent errors | Users could select Fuzzy and Whole word at the same time, which caused confusing search results. | | 2 | Fixed during Sprint 7. Selecting one option now clears the other. |
| H1-9: Prevent errors | Log Out and Delete Account are both in the Danger Zone and look similar. | | 1 | Move Log Out outside the Danger Zone and change its button style. |
| H1-10: Help and documentation | The onboarding guide has 26 steps, so users may skip it. | | 2 | Shorten the main guide and add separate guides for each page. |
| H1-10: Help and documentation | Empty states do not always explain clearly what users should do next. | | 1 | Add clearer instructions and links to the relevant features. |
| H1-10: Help and documentation | Some instructions and screenshots in the User Guide do not match the current interface. | | 1 | Update the instructions and screenshots. |

## Evaluation Results

We identified 24 usability issues across all ten heuristics.

| Severity | Description | Number of Issues |
|---|---|---:|
| 1 | Cosmetic problem | 10 |
| 2 | Minor usability problem | 13 |
| 3 | Major usability problem | 1 |
| 4 | Usability catastrophe | 0 |
| | Total | 24 |

Two issues were fixed during Sprint 7.

## Conclusion

Most of the issues are cosmetic or minor usability problems. One major problem was found: users receive no feedback when quotation actions fail.

The main suggested improvements are:

- Make the analysis and saving process easier to understand.
- Use consistent terminology and interface design.
- Improve feedback and error messages.
- Add more keyboard shortcuts and direct page navigation.
- Improve the User Guide and shorten the onboarding process.

The quotation feedback issue should have the highest priority. Other issues can be fixed based on their importance and the time available.