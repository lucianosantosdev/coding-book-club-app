# User Stories — Technical Book Clubs

Each story has an ID (`EPIC-n`), a priority (**MVP** or **Later**), and acceptance criteria.
Each story is mirrored as a GitHub issue labelled `epic:<epic>` + `mvp`/`later`. This file is the
source of truth: change the story here first, then update the issue.

Roles used below:
- **Reader**: any signed-in user.
- **Member**: a reader who belongs to a club.
- **Moderator**: a member who can manage content and members of a club.
- **Owner**: the member who created the club (owner is also a moderator).

---

## AUTH — Account & profile

### AUTH-1 — Sign up and sign in
**Priority:** MVP

As a reader, I want to create an account and sign in with email, Google or Apple, so that my clubs and progress follow me across devices.

**Acceptance criteria**
- [ ] I can sign up / sign in with email + password, Google, and Apple (Apple is required on iOS when other social logins exist).
- [ ] My session persists across app restarts until I sign out.
- [ ] Clear error messages for wrong credentials, existing account, and no network.
- [ ] Password reset by email is available.

### AUTH-2 — Developer profile
**Priority:** MVP

As a reader, I want a profile with my name, avatar, short bio and tech interests (e.g. Kotlin, distributed systems), so that other members know who I am and clubs can be recommended to me.

**Acceptance criteria**
- [ ] I can edit display name, avatar, bio and a list of tech interest tags.
- [ ] Other members can view my public profile from a club's member list.
- [ ] Optional links (GitHub, personal site) are shown as tappable links.

### AUTH-3 — Sign out and delete account
**Priority:** MVP

As a reader, I want to sign out and permanently delete my account, so that I stay in control of my data.

**Acceptance criteria**
- [ ] Sign out clears local session and cached private data.
- [ ] Account deletion asks for confirmation and removes my profile and personal data (store requirement on both platforms).
- [ ] Clubs I own must be transferred or archived before deletion completes.

### AUTH-4 — Sign in with GitHub
**Priority:** Later

As a developer, I want to sign in with GitHub, so that I can use the identity I already use for code.

**Acceptance criteria**
- [ ] GitHub OAuth sign-in works on Android and iOS.
- [ ] Existing accounts with the same verified email can be linked.

---

## CLUB — Clubs

### CLUB-1 — Create a club
**Priority:** MVP

As a reader, I want to create a book club with a name, description, cover and visibility (public or private), so that I can gather people to read together.

**Acceptance criteria**
- [ ] Name is required; description and cover are optional.
- [ ] I choose public (discoverable, anyone can join) or private (invite / approval only).
- [ ] I become the club's owner.
- [ ] The club appears in my club list immediately.

### CLUB-2 — Discover public clubs
**Priority:** MVP

As a reader, I want to browse and search public clubs by name, book or topic, so that I can find a group that matches what I want to learn.

**Acceptance criteria**
- [ ] Search by club name, current book title and topic tags.
- [ ] Each result shows the current book, member count and reading pace.
- [ ] I can open a club preview before joining.

### CLUB-3 — Invite people with a link or code
**Priority:** MVP

As a member, I want to share an invite link or code, so that friends and colleagues can join my club easily.

**Acceptance criteria**
- [ ] A club has a shareable invite link and a short code.
- [ ] Opening the link in the app (deep link) shows the club and a join button.
- [ ] Moderators can regenerate the code to revoke old invites.

### CLUB-4 — Join a club
**Priority:** MVP

As a reader, I want to join a public club directly or request to join a private one, so that I can take part in its reading.

**Acceptance criteria**
- [ ] Public clubs: joining is immediate.
- [ ] Private clubs: joining via invite is immediate; otherwise a join request is sent to moderators.
- [ ] Moderators can approve or decline requests; the requester is notified.

### CLUB-5 — Leave a club
**Priority:** MVP

As a member, I want to leave a club, so that I stop receiving its updates.

**Acceptance criteria**
- [ ] Leaving asks for confirmation.
- [ ] The owner cannot leave without transferring ownership first.
- [ ] My past posts remain, attributed to my profile.

### CLUB-6 — Manage members and roles
**Priority:** MVP

As an owner, I want to promote members to moderators, remove members and transfer ownership, so that the club is well looked after.

**Acceptance criteria**
- [ ] Owner can promote/demote moderators and transfer ownership.
- [ ] Moderators can remove members (not other moderators or the owner).
- [ ] Removed members lose access to private content.

### CLUB-7 — Archive a club
**Priority:** Later

As an owner, I want to archive a club when it ends, so that its history is kept read-only.

**Acceptance criteria**
- [ ] Archived clubs are read-only and hidden from discovery.
- [ ] The owner can unarchive.

---

## BOOK — Books & reading plan

### BOOK-1 — Set the club's current book
**Priority:** MVP

As a moderator, I want to search for a book and set it as the club's current book, so that everyone knows what we are reading.

**Acceptance criteria**
- [ ] Search by title, author or ISBN using an external catalogue; results show cover, authors and edition.
- [ ] If a book is not found, I can add it manually (title, author, chapters).
- [ ] The current book is shown at the top of the club screen.

### BOOK-2 — Define the book's chapters
**Priority:** MVP

As a moderator, I want to define or edit the list of chapters/sections of the current book, so that progress and discussions can be organised by chapter.

**Acceptance criteria**
- [ ] I can add, rename, reorder and remove chapters, with optional page ranges.
- [ ] Chapters can be imported from catalogue data when available.

### BOOK-3 — Reading plan with deadlines
**Priority:** MVP

As a moderator, I want to create a reading plan (which chapters by which date), so that the group reads at a shared pace.

**Acceptance criteria**
- [ ] I can assign chapters to milestones with target dates, or generate a plan from a pace (e.g. 1 chapter/week).
- [ ] Members see the current milestone and the next deadline.
- [ ] Changing the plan notifies members.

### BOOK-4 — Book history
**Priority:** MVP

As a member, I want to see the books the club has read before, so that I can revisit past discussions.

**Acceptance criteria**
- [ ] Finishing a book moves it to the club's history, with its discussions kept.
- [ ] Past books can be opened read-only.

### BOOK-5 — Vote on the next book
**Priority:** Later

As a member, I want to propose and vote on the next book, so that the group chooses together.

**Acceptance criteria**
- [ ] Members can propose books; moderators open and close a poll.
- [ ] The winner can be set as the current book in one action.

---

## PROG — Progress

### PROG-1 — Update my reading progress
**Priority:** MVP

As a member, I want to mark chapters as read (or set page/percentage), so that I can track where I am.

**Acceptance criteria**
- [ ] I can mark a chapter as read/unread or set a page number.
- [ ] Progress updates work offline and sync later.
- [ ] My progress is shown as a percentage of the book.

### PROG-2 — Group progress overview
**Priority:** MVP

As a member, I want to see the group's overall progress against the reading plan, so that I know how the club is doing.

**Acceptance criteria**
- [ ] The club screen shows the average/median progress and the current milestone.
- [ ] A per-member list shows each member's progress (members can hide theirs; see PROG-4).

### PROG-3 — Deadline reminders
**Priority:** MVP

As a member, I want a reminder before a reading deadline when I'm behind, so that I can catch up.

**Acceptance criteria**
- [ ] A push notification is sent N days before a milestone if my progress is behind it (N configurable, default 2).
- [ ] No reminder if I'm on track.

### PROG-4 — Progress privacy
**Priority:** Later

As a member, I want to hide my individual progress from others, so that I don't feel pressured.

**Acceptance criteria**
- [ ] When hidden, my progress still counts in group aggregates but isn't shown individually.

### PROG-5 — Reading streaks and stats
**Priority:** Later

As a member, I want to see stats such as streaks and books finished, so that I stay motivated.

**Acceptance criteria**
- [ ] Profile shows books finished, chapters read and current streak.

---

## DISC — Discussions

### DISC-1 — Chapter discussion threads
**Priority:** MVP

As a member, I want each chapter to have a discussion space where I can start threads, so that conversations stay organised.

**Acceptance criteria**
- [ ] Each chapter has a list of threads; any member can start one.
- [ ] Threads show the author, time and reply count, and update in real time.
- [ ] There is also a general (non-chapter) discussion space per club.

### DISC-2 — Reply and react
**Priority:** MVP

As a member, I want to reply to posts and react to them, so that I can take part in discussions quickly.

**Acceptance criteria**
- [ ] I can reply in a thread, and edit or delete my own posts.
- [ ] I can add emoji reactions.
- [ ] Posts support basic Markdown (bold, italic, lists, links, inline code).

### DISC-3 — Spoiler protection
**Priority:** MVP

As a member, I want discussions for chapters I haven't reached yet to be hidden or blurred, so that I'm not spoiled.

**Acceptance criteria**
- [ ] Threads for chapters beyond my progress are blurred with a "reveal" action.
- [ ] This can be turned off in settings.

### DISC-4 — Share code snippets
**Priority:** MVP

As a member, I want to post code snippets with a language and syntax highlighting, so that we can discuss the book's examples.

**Acceptance criteria**
- [ ] A post can contain one or more code blocks with a chosen language.
- [ ] Code is rendered monospaced with syntax highlighting and horizontal scroll.
- [ ] A "copy" action copies the snippet to the clipboard.

### DISC-5 — Share notes
**Priority:** MVP

As a member, I want to write notes linked to a chapter and choose whether they are private or shared with the club, so that I can keep and share my learnings.

**Acceptance criteria**
- [ ] Notes are linked to a chapter (and optionally a page).
- [ ] Private notes are visible only to me; shared notes are visible to club members.
- [ ] I can browse all my notes for a book.

### DISC-6 — Share resources
**Priority:** MVP

As a member, I want to share useful links (articles, repos, videos) on a chapter, so that the group can go deeper.

**Acceptance criteria**
- [ ] Links show a preview (title, site, image when available).
- [ ] Each chapter has a "Resources" list collecting shared links.

### DISC-7 — Mention members
**Priority:** Later

As a member, I want to @mention other members, so that I can bring them into a conversation.

**Acceptance criteria**
- [ ] Typing `@` suggests club members.
- [ ] Mentioned members receive a notification.

---

## MEET — Meetings

### MEET-1 — Schedule a meeting
**Priority:** MVP

As a moderator, I want to schedule a meeting with a date, time, duration and a video link (Meet, Zoom, Discord…), so that the club can discuss live.

**Acceptance criteria**
- [ ] Meetings have a title, date/time (shown in each member's timezone), duration and an external link.
- [ ] Upcoming meetings are shown on the club screen.
- [ ] Tapping "Join" opens the external link.

### MEET-2 — Recurring meetings
**Priority:** MVP

As a moderator, I want to make a meeting recur (weekly, every two weeks, monthly), so that I don't have to create each one.

**Acceptance criteria**
- [ ] I can set a recurrence rule and an end date.
- [ ] Editing one occurrence or the whole series is supported.

### MEET-3 — Meeting agenda linked to chapters
**Priority:** MVP

As a moderator, I want to link a meeting to the chapters it will cover, so that members know what to read beforehand.

**Acceptance criteria**
- [ ] A meeting can reference one or more chapters and an agenda text.
- [ ] The meeting screen links to those chapters' discussions.

### MEET-4 — RSVP and add to calendar
**Priority:** MVP

As a member, I want to RSVP and add the meeting to my device calendar, so that I don't forget it.

**Acceptance criteria**
- [ ] I can answer going / maybe / not going; counts are visible.
- [ ] "Add to calendar" creates an event with the video link in the device calendar.

### MEET-5 — Meeting reminder
**Priority:** MVP

As a member, I want a push reminder before a meeting starts, so that I join on time.

**Acceptance criteria**
- [ ] Reminder sent at a configurable time before the start (default 15 min) to members who did not decline.

### MEET-6 — Meeting notes / recap
**Priority:** Later

As a member, I want to see a recap and notes after a meeting, so that people who missed it can catch up.

**Acceptance criteria**
- [ ] A meeting has a notes thread that opens when the meeting ends.

---

## CODE — Code execution

### CODE-1 — Run a snippet
**Priority:** Later

As a member, I want to run a code snippet in a supported language and see its output, so that I can try the book's examples without leaving the app.

**Acceptance criteria**
- [ ] A "Run" button appears on snippets in supported languages.
- [ ] Execution happens in a remote, sandboxed runner with time, memory and network limits.
- [ ] stdout, stderr and exit status are shown; errors are reported clearly.
- [ ] A security review is done before release.

### CODE-2 — Edit and fork a snippet
**Priority:** Later

As a member, I want to copy someone's snippet into an editor, change it and run it, so that I can experiment.

**Acceptance criteria**
- [ ] "Fork" opens the snippet in an editor; I can run it and post the result as a reply.

---

## NOTIF — Notifications

### NOTIF-1 — Activity push notifications
**Priority:** MVP

As a member, I want push notifications for replies to my threads, new join requests (moderators), plan changes and meetings, so that I stay in the loop.

**Acceptance criteria**
- [ ] Notifications deep-link to the related screen.
- [ ] Permission is requested in context, not on first launch.

### NOTIF-2 — Per-club notification settings
**Priority:** MVP

As a member, I want to choose which notifications I get from each club, so that I'm not overwhelmed.

**Acceptance criteria**
- [ ] Per-club toggles: all activity, only mentions/replies, meetings and deadlines only, muted.

### NOTIF-3 — In-app activity feed
**Priority:** Later

As a member, I want an in-app activity feed, so that I can catch up on what I missed.

**Acceptance criteria**
- [ ] Feed lists recent activity across my clubs, with unread indicators.

---

## MOD — Moderation & safety

### MOD-1 — Report content
**Priority:** MVP

As a member, I want to report a post or user, so that moderators can deal with abuse.

**Acceptance criteria**
- [ ] Report action on posts, snippets, notes and profiles, with a reason.
- [ ] Club moderators see a queue of reports (store requirement for user-generated content).

### MOD-2 — Remove content
**Priority:** MVP

As a moderator, I want to remove posts that break the club rules, so that the space stays healthy.

**Acceptance criteria**
- [ ] Moderators can delete any post in their club; the author is notified.

### MOD-3 — Block a user
**Priority:** MVP

As a reader, I want to block another user, so that I no longer see their content.

**Acceptance criteria**
- [ ] Blocked users' posts are hidden from me and they can't mention me.

### MOD-4 — Club rules
**Priority:** Later

As an owner, I want to publish club rules that members accept when joining, so that expectations are clear.

**Acceptance criteria**
- [ ] Rules text shown on the club page and accepted at join time.
