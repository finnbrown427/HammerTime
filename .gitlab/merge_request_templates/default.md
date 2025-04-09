Code and DOD Checklist:
- [ ] Make sure that the merge request **meets the DOD for tasks**.
- [ ] The code must also be **readable, usable, documented, and tested**.
- [ ] Any commented out sections and debugging statements must be **removed**.
- [ ] **Magic numbers** should be declared as **constants**. 

NFR Checklist (assess those that apply):
- [ ] NFR 1. There must be an **appropriate amount of sensical data including user accounts** to show all functionality works.
- [ ] NFR 2. The product must maintain a consistent and accessible look and feel. **Including responsiveness to screen sizes,** consistent colours, fonts and user experience. 
- [ ] NFR 3. The product must be both user friendly and fool-proof: users must be supported in their tasks by **explicitly highlighting all errors or fields that are invalid** and helping users to correct these mistakes. **If there are input mistakes entries/work-done must not be cleared** (except for passwords)
- [ ] NFR 4. The product must **accept all valid characters**, included accentuated letters such as macrons 
- [ ] NFR 5. When interacting with any highlightable element on the page (e.g., text fields, button), pressing tab must **move the user to the next element** in an **ordered manner**.