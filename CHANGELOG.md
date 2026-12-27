Change Log
==========

## Version 0.15.0

### Highlights
- **Material 3 Expressive Redesign**: Refreshed colors, Chinese-optimized typography, transitions, and layouts across topics, subjects, statuses, login, and settings.
- **Appearance Settings**: Added Light, Dark, and System theme modes with Dynamic Color support.
- **Redesigned Interests**: Rebuilt with status tabs and switchable grid/list views (https://github.com/Bumblebee202111/doubean-public/issues/53, https://github.com/Bumblebee202111/doubean-public/issues/55).

### Improvements & Fixes
- **Topics, Doulists & Notifications**: Unified the topic action bar with synced reaction counts, and upgraded jump-to-comment, DouList collection, and group notification preferences to bottom sheets.
- **Performance**: Faster startup and smoother UI by offloading main-thread I/O and deferring WebView initialization.
- **Stability**: Improved session handling, token refresh, and account sync, and fixed paging, WebView, search input, status card, and layout bugs.

## Version 0.15.0-beta.2

- **Interests**: Redesigned with status tabs (Done / Doing / Wish), list & cover-grid toggle, and
  personal ratings, dates, and comments (https://github.com/Bumblebee202111/doubean-public/issues/53, https://github.com/Bumblebee202111/doubean-public/issues/55)
- **Visual Polish
  **: Unified Material 3 tonal surfaces, added subtle group-colored headers and badges across Group and Topic screens, and refreshed top-3 rank badges
- **Navigation & Motion
  **: Refined drawer layout, dual-state bottom bar icons, smoother screen transitions, top bar scroll feedback, and fixed snackbars overlapping the bottom bar
- **Fixes
  **: Fixed stretched cover images, loading layout jumps, text contrast, and music status order

## Version 0.15.0-beta.1

- **Appearance**: Added Light / Dark / System theme toggle and Dynamic Color support (Android 12+)
  in Settings.
- **UI & Typography**: Refreshed design with Material 3 `1.5.0`, CJK-tuned typography, unified
  shapes, and button press morphing.
- **Navigation & Headers**: Unified top app bars and drawer access across tabs; redesigned Group and
  Profile headers with adaptive tonal surfaces.
- **Feedback & Viewer**: Removed duplicate error snackbars, unified paging footers, and updated
  Image Viewer with a black backdrop.

## Version 0.14.4

- Support viewing full subject metadata sheet (e.g., book publication info) by tapping the header
  info summary (https://github.com/Bumblebee202111/doubean-public/issues/29)

## Version 0.14.3

- Fixed phone verification screen not opening during password
  login ([#51](https://github.com/Bumblebee202111/doubean-public/issues/51))

## Version 0.14.2

### Bug Fixes

- Fixed a crash when opening rank lists or
  DouLists ([#52](https://github.com/Bumblebee202111/doubean-public/issues/52))

## Version 0.14.1

### Features

- **Subjects**: Support viewing celebrity/personage details (bio, representative works, photos, and
  collaborators) from movie/TV credits and deep
  links ([#49](https://github.com/Bumblebee202111/doubean-public/issues/49))

## Version 0.14.0

- Improved loading performance and memory management for topic and review content views.

### Important changes since 0.13.x

- **Subjects:** Added in-app review reader for full movie, TV, book, and music
  reviews (https://github.com/Bumblebee202111/doubean-public/issues/46).
- **Topics:** Switched post rendering to the dynamic hybrid web engine, improving layout fidelity
  for polls and rich media.
- **Navigation:** Improved support for opening Douban links in-app and major under-the-hood
  refactoring.

## Version 0.14.0-beta3

- **Subjects**: Added in-app review reader for full movie, book, and music
  reviews (https://github.com/Bumblebee202111/doubean-public/issues/46).

## Version 0.14.0-beta2

- **Topics**: Switched post rendering to the dynamic hybrid web engine, improving layout fidelity
  for polls and rich media.

## Version 0.14.0-beta1

- 🔗 Improved support for opening Douban links in-app.
- 🛠️ Major under-the-hood codebase refactoring and navigation update.

## Version 0.13.2

- Fixed an error that prevented loading details for subjects with no credit
  information (https://github.com/Bumblebee202111/doubean-public/issues/48).

## Version 0.13.1

### ✨ Features

* **Subjects:** Added "Book Series" (丛书系列) and "Other Versions" (本书的其他版本) to the Book
  detail screen (https://github.com/Bumblebee202111/doubean-public/issues/30).

### 🛠️ Refactoring & Under the Hood

* Migrated various domain models, mappers, paging sources, and repositories into feature-specific
  packages for better architectural cohesion.

## Version 0.13.0

- Support hidden or deleted status items and hide title of fallback status content if blank

### Important changes since 0.12.x

The Statuses tab is back online. It is still a work in progress, but the core experience is now much
more stable.

- **Restored:** Pull-to-refresh and infinite scrolling for the home timeline.
- **Smoother Navigation:** Tapping avatars, images, and links now routes seamlessly.
- **Cleaner UI:** Fixed oversized subject covers and added clean web/Douban previews for unsupported
  content types.

## Version 0.13.0-beta1

The Statuses tab is back online. It is still a work in progress, but the core experience is now much
more stable.

- **Restored:** Pull-to-refresh and infinite scrolling for the home timeline.
- **Smoother Navigation:** Tapping avatars, images, and links now routes seamlessly.
- **Cleaner UI:** Fixed oversized subject covers and added clean web previews for unsupported
  content types.

## Version 0.12.3

### Bug Fixes

- Fix an issue where an error UI is shown for subjects without celebrity information (https://github.com/Bumblebee202111/doubean-public/issues/41).
- Hide empty intro and trailer sections on the subject details screen.

## Version 0.12.2

- **Fixes**: Fix data parsing error in Music tab. (
  Resolves https://github.com/Bumblebee202111/doubean-public/issues/40)

## Version 0.12.1

- **Fixes**: Fix app crash when opening Music archives from the User Profile. (
  Resolves https://github.com/Bumblebee202111/doubean-public/issues/39)

## Version 0.12.0

- feat: support music subjects in user profile, feed timeline, and search results
- fix: fix music "like recommend" title in Subject screen
- feat: update Chinese translations for subjects
- refactor: reorganize internal network models to match Douban

### Important changes since 0.11.x

- **Music:** Added basic support for Music. You can now browse the Music screen, search for music,
  view details and tracks, and see music items in your timeline and profile.
- **Improvements:** Adjusted info text format for Movies, TVs, and Books to better match the
  official app. Fixed crashes caused by unknown subject types and disabled actions for unsupported
  types.

## Version 0.12.0-beta2

### Features

- **Music:** Add basic support for Music. You can now browse the Music screen and view music
  details. *(Note: Music support is still limited for now).*
- **Profile:** Move Subject Archives from the Subjects screen to the User Profile.

### Improvements & Fixes

- Adjust the info text format for Movies, TVs, and Books to better match the official app.
- Fix app crashes caused by unknown subject types.
- Disable marking and collecting actions for unsupported subject types.

## Version 0.12.0-beta1

- **Improvements:** Major under-the-hood rewrite of the subject screens (movies, TVs, books) to lay
  the groundwork for upcoming music support.
- **Fixes:** Resolved a crash when viewing celebrities with multiple roles, and fixed data parsing
  issues in subject home tabs. (Fixes https://github.com/Bumblebee202111/doubean-public/issues/37)

## Version 0.11.0

**Important changes since 0.10.x**

- **New:** Rate subjects (Movies, Books, TVs) when marking them as "Doing" or "Done", and view your
  personal rating directly in the subject
  header. ([#31](https://github.com/Bumblebee202111/doubean-public/issues/31))

## Version 0.11.0-beta1

- **New:** You can now rate subjects (Movies, Books, TVs) when marking them as "Doing"/"Done". Your
  personal rating is also displayed in the subject header. (
  Addresses [#31](https://github.com/Bumblebee202111/doubean-public/issues/31))

## Version 0.10.3

- **Fixed:** Image saving now works correctly on Android 10 devices. (
  Resolves [#35](https://github.com/Bumblebee202111/doubean-public/issues/35))

## Version 0.10.2

- **Improved:** Movie and TV details now display richer celebrity information, including actor
  photos, roles, and characters. (Partially
  resolves [#24](https://github.com/Bumblebee202111/doubean-public/issues/24), [#34](https://github.com/Bumblebee202111/doubean-public/issues/34)
- **Improved:** Long reviews and interests are now collapsed by default and can be expanded. (
  Resolves [#27](https://github.com/Bumblebee202111/doubean-public/issues/27))
- **Improved:** Increased the number of displayed photos in subject details to 18. (Partially
  resolves [#24](https://github.com/Bumblebee202111/doubean-public/issues/24))
- **UI:** Refined overall app shapes (corner radii) and shortened navigation bar for a sleeker,
  less "bubbly" Material 3 look.
- **UI:** Minor layout and text optimizations on the Login screen.

## Version 0.10.1

- **Fixed:** Resolved a critical crash (`SIGSEGV`) that occurred when scrolling away from topics
  with very long image lists ([#19](https://github.com/Bumblebee202111/doubean-public/issues/19)).
- **Fixed:** Scroll position no longer jumps when navigating back to a topic with many images.
- **Fixed:** App no longer resets to the default startup tab when rotating the screen.

## Version 0.10.0

- **Improved:** Refined Chinese translations for a more natural settings experience.

**Important changes since 0.9.x**

- **New:** Customize your bottom navigation in Settings—choose your default startup tab and hide any
  tabs you don't use ([#16](https://github.com/Bumblebee202111/doubean-public/issues/16)).
- **Improved:** Major under-the-hood navigation rewrite  (Navigation 3).
- **Updated:** Android 15 ready (Target SDK 35).

## Version 0.10.0-beta2

- **Feature:** Added bottom navigation customization. You can now hide unused tabs and select your
  default startup tab in Settings. (
  Resolves https://github.com/Bumblebee202111/doubean-public/issues/16)
- **Fix:** Pressing the system "Back" button now correctly closes the side menu instead of
  navigating away from the current screen.
- **Fix:** Subject reviews sheet being initially fully expanded (Regression).
- **Fix:** TV nav impl.

## Version 0.10.0-beta1

- **Smoother Navigation:** Major under-the-hood rewrite (Navigation 3).
- **Android 15 Ready:** Updated target SDK to 35.

## Version 0.9.21

- Implemented lightweight trailer playback on the subject detail screen
  - Fixed [comment in #15](https://github.com/Bumblebee202111/doubean-public/issues/15#issuecomment-3317936337)

## Version 0.9.20

- Added an author-only mode for topic comments. (Part
  of [#21](https://github.com/Bumblebee202111/doubean-public/issues/21))
- Fix phone verification not working after solving captcha.

## Version 0.9.19

- Added support for displaying vendors (播放源/在线观看) in movie and TV subject details.

## Version 0.9.18

- **Improved Image Viewer**:
  - Double-tap to zoom in and out.
  - Pinch-to-zoom is now smoother and no longer rotates the image.
  - Panning is more responsive and fluid.
  - (Partially
    fixes [#21](https://github.com/Bumblebee202111/doubean-public/issues/21), [#24](https://github.com/Bumblebee202111/doubean-public/issues/24))

## Version 0.9.17

- Added support for toggling default or hot interests in subject
  details ([#22](https://github.com/Bumblebee202111/doubean-public/issues/22))
- Updated interest status logic to match official behavior based on release state in subject details
- Fixed subject reviews sheet being initially fully
  expanded ([#22](https://github.com/Bumblebee202111/doubean-public/issues/22))

## Version 0.9.16

- ([#21](https://github.com/Bumblebee202111/doubean-public/issues/21)) Optimized jumping to comments
  with smoother paging.
- Fixed phone verification captcha issues during login.
- General performance and stability improvements.

## Version 0.9.15

- **Bumped Douban version to `7.105.1(328)`**
    - Includes support for URI-based topic navigation and `spm_id` tracking.
    - Updated topic styles to match the latest version.
- Fixed topic image loading issues by implementing Rexxar User-Agent.
- Updated project dependencies.

## Version 0.9.14

**Improvements**

- **Enhanced Error Handling:** Added "Retry" buttons and clearer error messages across all screens.
- **Better Loading States:** Improved loading indicators for smoother transitions.
- **Code Cleanup:** Major refactoring of screen components for better maintainability.

## Version 0.9.13

**Improvements**

- Updated list item menus to use a more modern and ergonomic bottom sheet.

## Version 0.9.12

**Improvements**

- Added new informational dialogs for features like Notifications and Pinned Tabs.
- Improved the clarity of various UI hints and login prompts.

**Bug Fixes**

- Fixed an issue where the user's avatar would remain visible after logging out.

## Version 0.9.11

**Improvements**

- Tapping the group description now opens a bottom sheet with the full text, fixing layout and scrolling issues in the top bar.

**Bug Fixes**

- Fixed an inconsistent border color on buttons in the group detail screen's top bar.

## Version 0.9.10(90910)

**Improvements**

- Expandable Text: The "Expand" link is now correctly hidden when text is not long enough to be truncated.
- Expandable Text: Improved the link's visual style on colored backgrounds.

**Bug Fixes**

- Fixed unreadable text in the "Subject Unions" section when using dark mode.

## Version 0.9.9(90900)

**New Features**

- Added recommendations for related items on subject detail pages.  ([#15](https://github.com/Bumblebee202111/doubean-public/issues/15))

**Bug Fixes**

- Fixed content scrolling over the status bar on search screens.
- Fixed incorrect filter selection and misleading "No results" message for subject searches with unsupported types (e.g., "林俊杰").

## Version 0.9.8(90800)

**Bug Fixes**

- Fixed interaction issues in Group Search, including Day Ranking display and history clicks

## Version 0.9.7(90700)

**New Features**

- Your recent searches are now saved for quick access. ([#15](https://github.com/Bumblebee202111/doubean-public/issues/15))

**Improvements**

- Updated the search bar on all search screens to a new, modern design.
- Updated the icon for pinning tabs to be a pushpin for better clarity.
- Cleaned up the Settings screen by centralizing all session import actions on the Login screen.

## Version 0.9.6(90600)

**Improvements**

- The phone/password login feature is now stable, and the entire login UI is fully translated into Chinese.
- Simplified the local favorites feature. It is now called "Pinned Tabs" and applies only to individual group tabs.

## Version 0.9.5(90500)

**New Features**

- Create a new doulist directly when collecting an item.
- Edit the title of your doulists from the "More" menu.

**Bug Fixes**

- Fixed an issue where some lists of doulists could fail to load.

## Version 0.9.4(90400)

**Bug Fixes**

- Fixed an issue where some topics failed to load due to an unexpected date format. (fix #12 #13)

## Version 0.9.3(90300)

- **New:** Added a navigation drawer, accessible from the main screens.
- **New:
  ** Added a "My Doulists" screen with two tabs: one for your collected items and one for your created doulists.
- **Fix:** Avatars now use a crossfade animation for a smoother loading transition.

## Version 0.9.2(90200)

- New: Collect topics/subjects
- Fix: Disabled the pull-to-refresh gesture on group topic tabs unless the main screen's top bar is fully expanded
- Fix: Properly set padding for the PullToRefreshBox on the TopicScreen

## Version 0.9.1(90100)

- New: Add pull-to-refresh support for group topics and topic comments (#10)
- Fix: Status bar icons on navigating from Me tab to Login

## Version 0.9.0(90004)

- Fix: Group tab/tag localization: "标签" -> "分区"
- Fix: Status bar icons on navigation from dynamic (e.g., UserProfile) screens

**Important changes since 0.8.x**

- Enhance UserProfile
  - More details (including the currently only entry of your created Doulists, if you have any public Doulist contribution)
  - View others
  - "Profile" tab renamed to "me"
- Add basic Doulist support
- Only display item content of supported types
- Item clicks

## Version 0.9.0-beta3(90003)

- Add basic Doulist support
  - Support viewing topics, subjects & reviews
  - Item clicks will open the existing screen or fallback to Douban app/Web
- Minor bug fixes and optimizations

## Version 0.9.0-beta2(90002)

- Supported viewing a *list* of a user's created DouLists.
- Fixed a crash on the TopicScreen

## Version 0.9.0-beta1(90001)

**Me / User Profile Screen Updates**

- Enhanced profiles: See more details with an updated profile header design. (Now includes Douban contributions!)
- View others: Tap user names or avatars to visit their profiles.
- "Me" tab: Your main profile tab is now called "Me."

## Version 0.8.5(805)

- Improve & refactor snackbar message display
  - Introduce SnackbarManager
  - Support displaying error messages via SnackBar for almost every network fetch
  - Messages can now survive screen navigation
- Fix group sub button not immediately refreshed
- Update dependencies

## Version 0.8.4(804)

- Topic
  - Support react (vote) actions & viewing collection state (preparation for topic collecting support)
  - Display edit time (if available) with animation
  - Optimize code

- Simplify caching of the group entity
- Fix Tab component min width for Group Getail

## Version 0.8.3(803)

- Add Subject Unions module support for Subjects tab
- Update subject search
  - Implement official style (dynamic type/tag support)
  - Remove individual tab entrances
  - Improve error message handling
- Fix blank trailing comments for Topic by stop using placeholders
  - Cause: Actual # comments in a page response can not be calculated early

## Version 0.8.2(802)

- Make system navigation bar transparent (#9)
- Fix content padding of Group Tab & Settings
  - Content now scrolls over system navigation bar
- Fix login captcha
  - Problems might still occur
- Auto clear bad saved session

## Version 0.8.1(801)

- Login updates
  - Fixed frequent login failures
  - Added clearer error messages
  - Implemented captcha support *(not fully tested — captcha prompts stopped appearing during
    development)*

- Notification updates
  - Fixed text color in dark mode for group/tab notification dialogs
  - Preference of max topics (queried) per fetch -> max topic *notifications* per fetch
    - Local create time orders now bring more relevant & less frequent notifications

  - Fixed broken notification taps by simply updating the Navigation library *(took all
    afternoon – thanks, bug!)*

## Version 0.8.0(800)

- Added experimental phone/password login
  ⚠️ *Warning*:
  → TOO BUGGY, DON'T USE
  → Next release: Captcha :eyes::eyes:
  ~~→ Code remains unoptimized (high failure rate)
  → Frozen development to avoid developer account restrictions
  → Use may trigger platform safeguards~~

- Fixed manual session imports

- Fixed WebView not darkening in system dark theme (fix #7)

## Version 0.7.17(717)

- Introduced a better way of handling errors
  - Parse error bodies
  - Show Snackbar messages
  - Currently only applied to subject tab modules (rank lists)
- Updated session handling: Tweak UI text, add session controls
  - The two main bullets above are also preparations for another attempt to implement p/p login
- Code rearrangements, cleanups & optimizations
- Fix TV rank nullability

## Version 0.7.16(716)

- Added support for more user interests (vertical pagination below status sections)
  - Not well tested since I don't have long interest lists

- Eliminated AndroidX Preferences along with AppCompat/Fragment
  - APK size reduced by around 1MB
- Converted RatingBar to Compose with precise star values

## Version 0.7.15(715)

- Improved organization of subject review counts
- Updated simple interest button to use a subtler `FilledTonalButton` for softer appearance
- Updated spinner implementation to use `ExposedDropDownMenuBox`
- Added tap-to-view for cover/trailer images in subject screens (fix #6)
- Reviews sheet can now be expanded to max height
- Optimized styles for various counts
- Optimized group tab action icons
- Fixed subtle issues of group/tab notifications button & tab favorite button
- Fix: Popular comments are cleared when loading non-first pages

## Version 0.7.14(714)

- Add pagination for RankList
- Set status bar to transparent and enforce light icons for group-themed screens
- Fix issues for TopicDetail header
  - Add basic support for special photo lists outside the content WebView
  - Fix scrolling into content WebView from off-screen is unsmooth
  - Set background of content WebView to transparent

## Version 0.7.13(713)

- Update ProfileScreen
  - Display current user info
  - Add Settings button
  - Optimize component styles
- Add top-left avatars & remove Settings buttons for bottom tabs other than Profile
- Fix topic order mistake when calculating topics to notify
- Minor tweaks and optimizations

## Version 0.7.12(712)

- Fix: The feature of group topic notifications is finally restored after extensive code refactoring
- Fix: `ExpandCollapseText` now fills max width
- Fix: Restore padding in DoubeanWebView in WebViewScreen
- Fix: Fixed header group info alignment in Topic Detail
- Migration to Compose
  - Topic detail header & Notifications dialog are migrated to Compose
  - Removed/deprecated components:
    - View Data Binding
    - Android Spinner
    - Layout/menu XML files
    - Content of `styles.xml`

## Version 0.7.11(711)

- Migrate group topic item layouts to Compose MD3
- Migrate core layout of group detail from AppBarLayout/CollapsingToolbarLayout to Compose Scaffold/TwoRowsTopAppBar
  - Allow expanding group descriptions
  - Fix the severe long-existing bug that the last vertical scroll position of selected tab in Group Detail Screen is always lost (reset) when returned from Topic Detail Screen
- Now compiles against API 35

## Version 0.7.10(710)

- Correctly distinguish a topic tab and a topic tag in data received. This used to cause some problems.
- Fix subject parsing error
- Migrate layouts of group list items to Compose
- Minor tweaks

## Version 0.7.9(709)

- Add rank lists module in replacement of single T250 in each subjects tab
  - Add TVs tab for it
  - Generalize T250 UI to rank lists and add a separate RankListScreen
- Type labels are also shown in movie/tv search results
  - Updated label color
- Update icon for 'doing' interest status
- Tweak subject layouts
  - Also apply rounded corners to all subject covers
- 'Null' ratings are correctly shown with the reasons
- Groups: (Quickly) fix comment like icon and image area sometimes disappearing when entering from bottom
  - This fix might make the list laggy
  - The comment item layout needs full Compose migration
- Fix crash caused by duplicate keys in celebrity list
- Fix nullability of rating of subject interests

## Version 0.7.8(708)

- Add basic reviews bottom sheet to subject screens
- Fix trailers not having same height
- Fix improper (vertical) alignment of interest button content
- Fix interest button in collection subject items not being shown for logged-in users
- Fix non-existent photo id not being accepted for status type 'note'
- Apply abbreviated style to status dates to prevent potential overflow of the row in most devices
- While Statuses tab is in maintenance, these two bugs are annoying and their fixes are easy

## Version 0.7.7(707)

- Subject screens: support more details
  - Intro, interests, celebrities, trailers...
  - Better meta info overview
  - Tweak layout
- Use AnnotatedString for login prompts in Subjects
  - Show login prompt instead of interest buttons in subject detail for guests
- Add back button to Login app bar
- Fix #5 group searches (感谢反馈@wha4up)
- Fix subject searches

## Version 0.7.6(706)

- Add subject detail screens
  - Adjust list item click actions and place of view-in-Douban entrances for subjects
  - Not very detailed yet, but these are *new* screens anyway
- Show book subtitle in all book forms including list items
- Tweak SubjectInterestButtons
- Fix bottom navigation being initialized twice
- Known issue:
  - Interest buttons are not hidden in subject screens for guests

## Version 0.7.5(705)

- Add support for searching subjects
  - Pagination is not planned here
- Fix nullability issues in status type review which prevents data from being successfully parsed & then presented

## Version 0.7.4(704)

- Support clicking to view subjects in Douban
- Formally mark Statuses tab as maintained only
  - Add/update text hints

## Version 0.7.3(703)

- Support subject interest actions
  - This include plenty of adjustments to subject-related data models
- Optimize hints of LoginScreen

## Version 0.7.2(702)

- Support browsing my subjects (我的书影~~音~~)!
  - Also no pagination yet
  - User actions are not ready either, although they will soon be available
- Tweak LoginScreen

## Version 0.7.1(701)

- Add **Top 250 Books** of **Books** of **Subjects (书影音)** (also no pagination yet)
- Fix issue where the star group of a rating bar is distorted in an obscure way when the rating is not multiple of 0.5 due to the built-in padding between stars by increasing step size to exactly this value (like Douban app), so that the stars is always rounded to multiple of it
- Code cleanups and minor tweaks

## Version 0.7.0(700)

- Add **Top 250 Movies** of **Movies** of **Subjects (书影音)**
  - No pagination yet, only first page is available
- Update topics sortby
  - Fix selected item of sort topics by spinner not being remembered
  - Update terminology to match that of Douban
  - Add "Hot (last created)" which sorts the fetched hot topics by created locally for each page
- Code cleanups and optimizations

## Version 0.6.4(604)

- Move Notifications from NavigationBar to Groups Home app bar
- "Home" -> "Statuses" (because it is not necessarily the "home" tab)
- Fix NavigationBarItem selection not shown
- Groups Home: Fix menu not being closed immediately on Settings click
- Code optimizations

## Version 0.6.3(603)

- Groups Home: Fix translation mistakes
- Migrate Fragment Navigation to Compose Navigation
  - Remove shell Fragments
  - Only usages of Fragment: PreferenceFragmentCompat
- Migrate most usages of MaterialToolBar to Compose TopAppBar
  - Reduce TopAppBar height to 56 dp

- Minor tweaks and optimizations

## Version 0.6.2(602)

- Add some Chinese translations
  - **Known issue: some titles of Groups Home are not correctly translated**

- Update date & time
  - Fully migrated into Compose
  - Add new format for date-time of yesterday for topic items: `Yesterday HH:mm`
- Fix initial scroll position of Groups Home (the previous fix does not work)
- Code optimizations and cleanups

## Version 0.6.1(601)

- Support subscribing (关注) groups
  - Adjust favorite buttons
  - No longer show notifications buttons (the feature of topic notifications is currently broken)

- Update some MD2 icons to MD3
- "My Groups" data is now cached
  - ~~Fixes initial scroll position of Groups Home~~
  - Makes UX smoother

- Fix app crash due to "topic not found"
- Code optimizations

## Version 0.6.0(600)

- Kotlin 2.0 & K2 Compiler!
- Update launcher icon to use same background as the one of Douban app and text font Jebrains Mono
- Fix Groups Home crash due to ridiculously non-sense API change.
- Optimize Groups Home and Profile/Login UI
- Slight adjustments and code optimizations

## Version 0.5.10

- For logged-in users, the new "my topics" section is shown in GroupsHomeScreen, replacing "groups of the day" section
  - They can still browse "Groups of the day" section in GroupsSearchScreen when the query is empty
- Fix a ROOM typo which may cause crash: `@Update` -> `@Upsert`
- Migrate DialogFragment/EditText/RecyclerView to Compose couterparts
- Code optimizations and cleanups

## Version 0.5.9

- ImageScreen: Support transform gestures
- Groups: Home My Favorites area will be hidden if you have no favorites
- Groups: Rename old local "follow" to "favorite"
- Groups: Screens of tab/default notifications preferences are temporary disabled due to some incompatibility between View system and Compose
- Remove unnecessary top padding of topic items
- Support 64-bit devices only
- Fix nullability of `create_time` of topic group (closes #2)

## Version 0.5.8

- Group detail rework. It's now much smoother.
- Group tab / group search are rewritten with Paging3
- Complete migrations into Ktor, Coil Compose, Pager, Paging3 and Flow
  - Remove dependencies of Retrofit, Glide, ViewPager2, LiveData
- Simplify network resource fetching and no longer use custom paging
- Fix comment images not being reset when comment index changes
- Other code optimizations

## Version 0.5.7

- New: Topic detail: Allow viewing topic reshares
- Optimize: Code cleanups and optimizations

## Version 0.5.6

- New: Topic detail: Jump to comment of index feature
  - Add menu item to open seeker dialog for jumping to any index of comments
  - Comments are no longer cached
- Optimization: Topic detail: Hide sort comments by spinner if there are no popular comments
- Optimization: List item image groups: To better support jumping to bottom comments, single item image groups are initially sized with given metrics before the image is loaded

## Version 0.5.5

- New: Support displaying GIFs with animations (only the "large" quality of a douban gif is animated, which can be viewed in ImageScreen)
- New: Show IP locations of posts & comments
- Fix: Topic detail: Issue of topic content making other area flicker solved
- Fix: WorkManager: Posts feed can function normally now
- **Known issue
  **: Topic WebView scroll position tends to be totally reset when you are returning from comment list / other screens
- Optimize: Topic detail
  - Comments are loaded with Ktor/Paging 3
  - Introduce Compose
  - Optimize details
- Optimize: Starting tab
  - Toggling setting won't setup navigation again
  - Remove unnecessary icon animation when starting with groups tab
- Optimize: Clean up unnecessary dependencies

## Version 0.5.4

- New: Topic content WebView: Support viewing topic polls and questions
- New: Topic content WebView: Use official styles for topic content
- Change: Topic content WebView: Tap to view an image rather than long click to save it

## Version 0.5.3

- New: Topic content WebView: Link clicks are intercepted to respond properly.
- New: Topic content WebView: Long press an image to save
- New: Topic content WebView: Utilize official stylesheets and enable viewport
  - Now images no longer overflow and embedded players are properly zoomed

- New: Support WebView dark mode for Android versions ≥ T

## Version 0.5.2

- New: ImageScreen (view and save)
- Optimize: Port Timeline images composable to comment list
- Optimize: The single image of a list item is no longer cropped, instead it is shown with its original size by default. But if it is too large, it will fit to the golden fraction of the width of available and visible space.

## Version 0.5.1

- New: Home - Following

## Version 0.5.0

* Repo change: `doubean` -> `doubean-public`
  - New code will only be pushed into the private `doubean`
* ApplicationId change: Now `com.github.bumblebee202111.doubean`
* SDK change: Now compile against and targeting to SDK 34 (Android 14.0 UpsideDownCake)
* New: Rooted users can synchronize login status from Douban app
  * Even if manual login with existing Douban session (its access usually requires root) is available, it is not well supported and highly discouraged
* New: Introduce tons of libraries, like Jetpack Compose, Ktor, Kotlinx Serialization, Coil Compose, Compose Material 3, Daggaer Hilt and libsu.
* New: Groups home largely rewritten with these libraries.
