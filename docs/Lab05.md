# A Recipe Sharing Application

Lab5: Persist information with Google Firestore and Manage Feedback via Notifications

## Learning objectives

- Connecting to Firebase Firestore database and performing NoSQL operations
- Using Cloud Firestore Security Rules to manage permissions
- Using Sign-in with Google to properly authenticate with Firebase Authentication
- Choose a data model suitable for retrieving information according to the app’s requirements
- Define the final data layer of the app

## Description

From the Lab1 description:

> A food recipes sharing app is designed to help users find and create culinary experiences with a community of food enthusiasts. This app enables users to discover (explore and filter) and save recipes published by other users, as well as allowing them to contribute their own recipes in turn. Registered users can interact with the community by reviewing recipes. The platform allows users to manage their published recipes, organize personal favorite lists, post reviews, photos, and tips about recipes they have tried. Furthermore, users can receive notifications about newly published recipes and personalized recommendations.
>
> The goal of this app is to connect food lovers and facilitate the discovery, creation, and sharing of community-based recipe experiences.”

In this Lab assignment you are asked to implement the following UIs/features:

- User Authentication and Profiles
  - User registration and login functionalities
  - ~~Personal profile management (done in Lab2): Persist and retrieve data on/from backend~~
- Feedback via Notifications regarding
  - Someone published a recipe starting from your own recipe (duplicated)
  - Recommended recipes (just published or not) based on profile’s preferences
  - Review received on published recipes

The app needs to ensure data persistence with an Offline-first approach. Since much of this data should be accessible to multiple connected users, a cloud-based database is a suitable option.

In this lab, the objectives are to integrate storage and retrieval of information using Firebase Firestore and to implement user authentication (via Firebase Authentication). It’s possible to obtain efficient and secure support for authentication using the Credential Manager API.

The Google ID helper library allows implementation within the Credential Manager of Sign in with Google button, which leads to a sign-in process that follows the industry-standard OAuth protocol for authorization.

The Persisted data shall allow to populate the running app, for the correctly authenticated user, with at least:

- 8 recipes (of which 2 owned by the loggedUser)
- at least 1 recipe not owned and 1 owned, both must have minimum 4 reviews
- minimum 10 ingredients (if the respective data class is available)
- 4 recipes saved in the favourites of the loggedUser

## Steps

1. Remind to evaluate your teamwork (STEP 2) of **Lab4** assignment by using the Moodle “Lab4Assignment – PeerWork review” **before the deadline (strongly suggested by today**)

2. By now you should have also committed to (do STEP 1) **Lab5** assignment by using the Moodle “Lab5Assignment – PeerWork review”

3. To accept the assignment, in Git Hub Classroom as you did in Lab4, use the link provided into Submission rules.
   1. [DISCLAIMER] As in the previous lab, you will find some “reminders to commit” in these steps. We encourage you to commit frequently (even more than the step suggested) as we use git history also to assess realistic progress and individual contributions. Avoid a single commit with “code dump”.
   2. As for previous Labs it is strongly suggested to adopt the GitFlow pipeline <https://infinum.com/handbook/android/building-quality-apps/using-git>.

4. Set up **Firestore** in your project (also check slide deck a13 in course materials)
   1. A Google account is required, so create a new one [preferred] for your group (or use an existing one among your team members).
   2. Create a Firebase Project and Firebase support for the app. Remind that you can use the AndroidStudio integrated wizard for setup. Full instructions for configuring the project can be found here: <https://firebase.google.com/docs/android/setup>
       - During step 2 “Register your app with Firebase”, even if it’s generally optional, add information for **“Debug signing certificate SHA-1**”, since SHA-1 hash is required by Firebase Authentication (when using Google Sign In)

5. Adapt the appropriate **data model(s)** starting from Lab 3 and 4 and implement data storage and retrieval, linking operations on your model to the data stored in the database
   1. An example of key entities you might need to model include Recipe Proposal, Ingredients, UserData (not authentication related) and Reviews
   2. Apply the reasoning from Lab 3 and Lab 4, where you were asked to start conceptualize a possible ER diagram for the entities involved in your system.
   3. Bear In mind the NoSQL nature of FirebaseFirestore (like previously mocked up with PaperDB), so model for schema-less collections, and **carefully decide when de-normalizing**.

6. Set up **Sign in with Google** (alternative email/password login is allowed but discouraged) with Jetpack Compose. In case your product design prescribes also Guest account, you are allowed to use the Anonymous user of Firestore.
   1. Follow the instructions from the official documentation: <https://developer.android.com/identity/sign-in/credential-manager-siwg> <https://firebase.google.com/docs/auth/android/google-signin>
      1. In the OAuth consent screen section choose External as User Type
      2. Creating an OAuth consent screen page, you can also add specific scope you need to access from your application (through Google ID token)
      3. Add a test user using your new email address
      4. For depency androidx.credentials:credentials use latest version available here: <https://developer.android.com/jetpack/androidx/releases/credentials>
      5. For dependency com.google.android.libraries.identity.googleid:googleid use latest version available here: <https://mvnrepository.com/artifact/com.google.android.libraries.identity.googleid/googleid>
      6. In GetGoogleIdOption.Builder().setServerClientId(getString(R.string.default_web_client_id))

            Or more generically .setServerClientId(WEB_CLIENT_ID) use as WEB_CLIENT_ID the **OAuth client ID** from the second OAuth client generated following the guide (the Web application type one) <https://console.cloud.google.com/apis/credentials>

7. Firebase Authentication lives in the cloud and does not depend on Android APIs: its job is to receive a valid credential and authenticate the user on the Firebase backend.
   1. Google's **Credential Manager** acts as a single, unified "funnel" for all login types. When you request a login, it returns a generic Credential object; it is then your job to determine what type it is (typically a GoogleIdTokenCredential) before passing it to Firebase.
   2. The UDF is defined as: User clicks Login → (google SSO is triggered) →  Firebase authenticates → Some Data/Domain Layer class emits → ViewModel updates state → Compose recomposes → (Navigation occurs)
   3. In this Lab5 Assignment we reccomend using the SessionManager in a **Facade pattern**, to minimize the code rewriting of UI layers. Optionally you are allowed to adopt the standard pattern (full repository pattern with manual/auto dependency injection). Anyhow both shall implement a AuthRepository interface and support UDF of authenticated session.
       - (allowed but discouraged) Repository Pattern: Create an AuthRepository interface and a concrete implementation. Every ViewModel that needs the authentication state depends on the interface (injected, e.g. with Hilt). Extremely robust and testable, but requires every ViewModel to be aware of the dependency.
       - **Facade Pattern with SessionManager** (recommended compromise): The most practical compromise is to **still implement the AuthRepository interface**, but expose it through a lazy singleton (object) called SessionManager. This avoids explicitly propagating the dependency into every ViewModel.
       - If needed to protect some route, or actions (e.g. write on the data-layer) you should either support it in the respective ViewModels and/or with a domain layer (that access both the AuthRepository and required Data Layer repositories).  
   4. If not already done in Lab4, Implement the sign-in/registration screen(s) you need to support the design defined in Lab1 and enable clickable widgets to behave accordingly.
       - If necessary, (create or) revise and integrate sub-navigation graphs to support it.

8. Make sure your app uses **Firebase Authentication** (to manage user identity, as described above) and **Cloud Firestore** (to store and sync structured data such as user profiles, reviews, and app content in real time).

9. Remember that you can use **Firebase Cloud Storage**, to persist large sized files (e.g. pictures used in user profile, image(s) of recipes, reviews, videos, ...) **up to 1 GB** in the free-tier data plan.
   1. <https://firebase.google.com/docs/storage>
   2. [**Photo and Video only**] In case the free-tier data plan is not sufficient to host all the cloud storage (e.g., photos and videos), you can host media data in alternative services like Storage | Supabase Docs [CHECK SLIDE DECK ATTACHED] (Kotlin SDK available <https://supabase.com/docs/guides/getting-started/tutorials/with-kotlin>) or a custom FTP self-hosted server.

        NOTE: You are NOT allowed to use Supabase for the app database or authentication. Any custom backend must be authorized by professor, so in case reach to him ASAP.

10. Set up and implement the notifications system. Implement all the notification features required above:
    1. Notifications shall at a very least appear in some dedicated view you defined in Lab1.
    2. Carefully consider which is the trigger for the notifications:
        - E.g. based on action made by some user
            1. Someone published a recipe starting from your own recipe (duplicated)
            2. Recommended just published recipes based on profile’s preferences
            3. Review received on published recipes
            4. …
        - Or e.g. based on some time-related policies
            1. Recommended already published recipes based on profile’s preferences
            2. …
    3. All of (or a subset of) these notifications should be prompted to the users by:
        - At a very least exploiting snackbars <https://developer.android.com/develop/ui/compose/components/snackbar>
        - [Optional] Using “true” Push Notification, via the Firebase FCM (firebase cloud messaging), instead of snackbars.
            1. <https://medium.com/nybles/sending-push-notifications-by-using-firebase-cloud-messaging-249aa34f4f4c>
            2. <https://firebase.blog/posts/2023/08/adding-fcm-to-jetpack-compose-app/>
            3.     https://firebase.google.com/docs/cloud-messaging/android/client
    4. Clicking on the notification shall navigate the user to the corresponding screen/data using the routes defined in the navigation graph potentially leveraging deep links <https://developer.android.com/guide/navigation/design/deep-link>
       - [Optional] Ideally that should be implemented via implicit deep linking <https://developer.android.com/training/app-links> and NavDeepLinkRequest. Have a look at the AndroidStudio App Link assistant <https://developer.android.com/studio/write/app-link-indexing> to speed up the process.
    5. A **short video** demonstrating the notifications implemented must be included in the assignment submission.
        - Use app like that one to record screen of real device <https://play.google.com/store/apps/details?id=com.hecorat.screenrecorder.free&pcampaignid=web_share>
        - Or OBS <https://obsproject.com/>  for recording the emulator

11. If necessary, review your choices on information architecture and integrate all previously developed parts of the app (Lab2-4).
    - Be sure to complete the full UI and Business logic of all parts of your app, which is needed to satisfy the Basic requirements (Lab1) and connect togheter the previous labs 2-4.
    - Extension features proposed by the group in Lab1 will be asked to implement for the final assignment. Nonetheless, you may consider to already implementing the necessary data models into the backend in this Lab assignment.

12. As you did during Lab 1, upload documentation to the repository, including some screenshots showing the main screens of your application.

## Submission Rules

- The work must be submitted by
  - ODD groups May 25th, 5:00 pm
<https://classroom.github.com/a/ZGDU3pfb>
- The correct usage of Firebase and implementation of Authentication patterns, together with the database structure, data layer and data model will be evaluated.
- **In addition to the android studio project, you are requested to include 2 videos: (1) the video of point 9.e and an (2) short video (max 3 minutes) demonstrating the firebase configuration**. The firebase video must include:
  - The firestore database configuration and dashboard: data (show all the collections, and a few representative entries for each of them), rules and indexes.
  - The authentication dashboard: users, sign-in method
  - Firestore storage dashboard (if used).
- The **last commit on the main/master branch before the deadline** will be evaluated. Alternatively, create a release and label it “completed”.
- The use of **third-party libraries** (e.g. to implement custom/advanced widgets) **must be approved** by using the procedure at <https://moodle.polito.it/mod/feedback/view.php?id=17971> (you can also access a list of already evaluated libs)
  - You are already allowed to **use any material components** of jetpack compose (approval not needed) Material Components  |  Jetpack Compose  |  Android Developers
