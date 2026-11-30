# Heuristic Evaluation Summary Report

## Evaluation Overview

We evaluated Alexandria Text Analysis using Nielsen’s ten usability heuristics. Each team member evaluated the application individually. We then combined the results into one report.

Each issue was rated on a severity scale from 0 to 4, and possible improvements were suggested.

## Severity Rating Scale

- 0 - Not a usability problem
- 1 - Cosmetic problem
- 2 - Minor usability problem
- 3 - Major usability problem
- 4 - Usability catastrophe

## Evaluation Findings

| Heuristic | Description of the Issue | Severity | Suggested Improvement |
|---|---|---|---|
| H1-1: Simple & natural dialog | It is unclear how to create and save a term analysis. The Save findings button does not explain which types of analysis will be saved. | 2 | Make the process clearer and add separate options for saving text and term analyses. |
| | The Paste Text form requires a project name and a file name, even though the user does not upload a file. | 2 | Remove the File Name field or make it optional. |
| | The Open button in the Archive only shows a read-only summary. Users cannot go from it back to the document. | 2 | Add a button that opens the saved analysis in Analyze or Compare. |
| H1-2: Speak the users’ language | Some analysis terms and features are difficult to understand without reading the User Guide. | 1 | Add tooltips with short explanations of terms and features. |
| | The shared words panel asks users to run a comparison, even though the comparison is already complete. | 2 | Show "No shared words found" when there are no shared words. |
| | The meaning of "Open with" and "Manual" in the Library is unclear. | 1 | Use clearer names, such as "Open in..." and "Pasted text". |
| | Short forms such as "Para" and "Doc A", and file sizes in "MiB", are harder to understand than full words and "MB". | 1 | Use full words where there is space and write file sizes in MB. |
| H1-3: Minimize users’ memory load | Users must press Enter to start a search. There is no visible search button. | 2 | Add a search button and keep the Enter shortcut. |
| | The Compare screen shows shortened file names instead of project names. Users need to remember which document belongs to which project. | 2 | Show project names and full file names in tooltips. |
| | Users cannot see the current zoom level of the document. | 1 | Show the zoom percentage between the zoom buttons. |
| | The Create Account form does not show the password rules. Users learn that 8 characters are needed only after an error. | 1 | Show a hint such as "At least 8 characters" under the password field. |
| H1-4: Consistency | The application uses different terms for the same actions, such as "Run" and "Open", or "Select" and "Choose". | 1 | Use the same terms in buttons, messages, and instructions. |
| | When deleting a project, the confirmation message refers to an analysis. | 2 | Change the message to refer to the project. |
| | The Analyze and Compare screens have different header layouts and heading styles. | 1 | Use the same header and heading styles on both screens. |
| | The application uses both British and American spelling. | 1 | Use one spelling standard in all English texts. |
| | The Archive uses different names than Analyze for the same results, such as "Important fragments" instead of "Key Paragraphs". | 1 | Use the same names on all screens. |
| H1-5: Feedback | If saving, editing, or deleting a quotation fails, the user receives no error message. The error only appears in the console. | 3 | Show error messages when an action fails and confirmation messages when it succeeds. |
| | The Tracked Words counter did not update when search filters returned zero results. | 2 | Fixed during Sprint 7. The counter now updates correctly. |
| | When the user is not logged in, Save findings on the Analyze screen does nothing. The error only appears in the console, and nothing warns that the work will not be saved. | 3 | Show the error on screen with a Log In link, and show a notice when the user is not logged in. |
| H1-6: Clearly marked exits | Users cannot undo the deletion of texts, saved analyses, or accounts. | 2 | Consider adding an Undo option or a temporary trash folder. |
| | Quotations are deleted immediately, without confirmation or an Undo option. | 2 | Add an Undo option or a confirmation, like other delete actions. |
| H1-7: Shortcuts | Users cannot close modal windows by pressing Esc. | 1 | Allow users to close modal windows with Esc. |
| | Users cannot go directly to a specific document page. | 2 | Allow users to enter a page number on the Analyze and Compare screens. |
| | Common actions, such as creating a project and saving findings, have no keyboard shortcuts. | 2 | Add keyboard shortcuts for common actions and show them in tooltips. |
| | Opening a text from the Library always takes two clicks. Double-clicking the card does nothing. | 1 | Open the text in Analyze when the card is double-clicked. |
| H1-8: Precise & constructive error messages | Some error messages contain technical details. Others do not explain what went wrong or how to fix it. | 2 | Use simple error messages that explain the problem and what to do next. Keep technical details in the logs. |
| | Form errors appear one at a time below the form, not next to the field. The "... is required" message is not translated. | 2 | Show each error next to its field and translate all messages. |
| H1-9: Prevent errors | Users could select Fuzzy and Whole word at the same time, which caused confusing search results. | 2 | Fixed during Sprint 7. Selecting one option now clears the other. |
| | Log Out and Delete Account are both in the Danger Zone and look similar. | 1 | Move Log Out outside the Danger Zone and change its button style. |
| | The Create Account form has no Confirm Password field, so a typo can lock the user out of a new account. | 2 | Add a Confirm Password field or a button to show the password. |
| H1-10: Help and documentation | The onboarding guide has 26 steps, so users may skip it. | 2 | Shorten the main guide and add separate guides for each page. |
| | Empty states do not always explain clearly what users should do next. | 1 | Add clearer instructions and links to the relevant features. |
| | Some instructions and screenshots in the User Guide do not match the current interface. | 1 | Update the instructions and screenshots. |
| | The User Guide has no search, and the screens do not link to the related guide section. | 1 | Add a search field and "?" links from each screen. |

## Evaluation Results

We identified 34 usability issues across all ten heuristics.

| Severity | Description | Number of Issues |
|---|---|---:|
| 1 | Cosmetic problem | 15 |
| 2 | Minor usability problem | 17 |
| 3 | Major usability problem | 2 |
| 4 | Usability catastrophe | 0 |
| | Total | 34 |

Two issues were fixed during Sprint 7.

## Conclusion

Most of the issues are cosmetic or minor usability problems. Two major problems were found: users receive no feedback when quotation actions fail, and Save findings on the Analyze screen fails silently when the user is not logged in.

The main suggested improvements are:

- Make the analysis and saving process easier to understand.
- Use consistent terminology and interface design.
- Improve feedback and error messages.
- Add more keyboard shortcuts and direct page navigation.
- Make registration and deletion safer, for example with a Confirm Password field and an Undo option.
- Improve the User Guide and shorten the onboarding process.

The two feedback issues should have the highest priority. Other issues can be fixed based on their importance and the time available.