# A Recipe Sharing Application

Lab04 – App Navigation, Manage Favorite List & Reviews

## Learning objectives

- Implementing Navigation and IA patterns
- Appling MVVM and MVI Lite architecture
- Modelling the favorites system
- Modeling the review system

## Description

From the Lab1 description:

> A food recipes sharing app is designed to help users find and create culinary experiences with a community of food enthusiasts. This app enables users to discover (explore and filter) and save recipes published by other users, as well as allowing them to contribute their own recipes in turn. Registered users can interact with the community by reviewing recipes. The platform allows users to manage their published recipes, organize personal favorite lists, post reviews, photos, and tips about recipes they have tried. Furthermore, users can receive notifications about newly published recipes and personalized recommendations.
>
> The goal of this app is to connect food lovers and facilitate the discovery, creation, and sharing of community-based recipe experiences.”

In this Lab assignment you are asked to implement fully the App Navigation (extra features excluded) and implement the following UIs/features:

- Managing Recipe Proposals
  - Save recipes into personal favorite list (e.g. organized as custom “tasting menu”)
- Review Tried Recipes and Share Opinions and Tips (restricted to authenticated users)
  - Publish reviews (w/ potential photos), and tips about tried recipes (e.g. DOs and DON’Ts, suggested variations)
  - Log/Track past recipes executed (recipes tried thanks to the platform)

Starting from the **prototype version** developed in Lab2 and Lab3, it is crucial to complete now the remaining views and usage flows and connect them using the AndroidX Navigation Component Library **v2.8 (till v2.9.8 is allowed)** check the respective slide deck on course materials.

You should aim to minimize the number of Activities, ideally just one for the whole application **[SAA]**. Do NOT use Fragments (hence not use NavHostFragments as well)

You are requested to provide in this assignment al the remaining views to support the usage flows, exceptions made for:

- Notifications [will be topic of Lab5]
- Extension proposed by you [must be in the final assignment], should you want to start including them to finalize the “wiring” of navigation you are allowed to include them also just as placeholder views.
- About Login/Registration: Albeit Business logic of Login/registration [will be topic of Lab5] we strongly encourage you to start including the necessary views to finalize the “wiring” of navigation (e.g. using a nested graph). You are allowed to include such views even just as placeholder views. DO NOT implement the business login/registration logic (you can fake the access/success on behaviours).
  - In this lab, as for Lab3, consider as if the user has already been successfully logged in.
    - As for previous labs, the profile that can be accessed in the respective view **MUST** be associated (owned) to a user with an **“internalID” = 101**

        ``` kotlin
        object SessionManager { const val CURRENT_LOGGED_IN_USER_ID = "101" }
            //somewhere in the code
            …  SessionManager.CURRENT_LOGGED_IN_USER_ID 
        ```

## Steps

1. Remind to evaluate your teamwork (STEP 2) of Lab3 assignment by using the Moodle “Lab3Assignment – PeerWork review” before the deadline (strongly suggested by today)

2. By now you should have also committed to (do STEP 1) Lab4 assignment by using the Moodle “Lab4Assignment – PeerWork review”

3. To accept the assignment, in Git Hub Classroom as you did in previous labs, use the link provided into Submission rules.
   - [DISCLAIMER] As in the previous lab, you will find some “reminders to commit” in these steps. We encourage you to commit frequently (even more than the step suggested) as we use git history also to assess realistic progress and individual contributions. Avoid a single commit with “code dump”.
   - As for previous Labs it is strongly suggested to adopt the GitFlow pipeline <https://infinum.com/handbook/android/building-quality-apps/using-git>.

4. Creating a new project on Android Studio
   1. Phone and Tablet → Empty Activity (Jetpack compose)
      - Complete the project configuration for Compose Navigation v2.8-2.9.8, as instructed in the course material and documentation.
   2. Should you want, you are allowed to also use as new project template to start the Phone and Tablet → Navigation UI Activity (Jetpack compose), provided that you still configure it correctly for the versions reported above.

5. In order to manage properly your data models and layers, you can rely on the paperDB data storage implementation of Lab3 assignment. [https://github.com/pilgr/Paper]
   - Should you need you are allowed to revise and/or integrate/extend the Lab3 data layer, including PaperDB code.

6. The MainActivity shall be the entry point for the initial flow designed in Lab1. Typically, that should be the RecipeProposalList of Lab3, the Login/Registration flow (or some onboarding wizard, for the first app run).
   1. Configure the MainActivity as the place to host the correct navigation components. About navigation remind that you are allowed to:
      1. Use the legacy web-like string-based route definitions or [preferred] the type-safe approach (data class & object).
      2. Write all the NavGraph in a single scope, or split into multiple files via extension methods.
         - Appropriately handle as ***NestedGraph*** piece of NavGraph where is appropriate to do so.
         - **It is mandated that you at least have 1 of this** (e.g. for the login/registration)
      3. Manage correctly the separation among (@Serializable) Routes and (@Compose) Destinations.
   2. Remind that you are expected to use predefined NavigationComponents to support the main information architecture patterns, such as Tabs, Scaffolds, FABs, NavigationDrawers, NavigationRails, AppBars, …
      - Have another look at the slide deck “a11 – Navigation” in the course material, and code examples provided.
      - And the <https://m3.material.io/components>

7. Complete the Manage Recipe Proposals UI/Flows fully, by completing the elements which are still not finished, and by integrating the remaining features (excluded those carried in by the extended features proposed by the group). That surely include the management of Favourite recipes (save into personal favourite list(s)), included the respective business logic.
   1. There should be at least one place/@Composable Destination in which the only recipe proposal previously marked as favourite from a specific user are shown (we ask you to make it testable for user101).
   2. Starting from the placeholder you defined in Lab 3 (if you havent’t already), link the button/logic/… to mark a recipe as favourite and include appropriately in the list.
      1. Shall your design prescribe to manage the (or multiple) lists include intermediate step-by-step or modal dialogue you are asked to implement them already in this Lab4 assignment.
   3. Commit project. Push it to the remote repository.

8. Integrate the Review system, fully, with all business logic and data layers.
   1. For setting/loading media contents (e.g. photos) you can leverage the same features and libraries already exploited in Lab2 for the user profile picture (CameraX, Coil, …)
   2. Provide at least a placeholder review for two recipes, one review to a recipe owned by user101 and the other review to a recipe NOT owned by the user101.
   3. It could be, depending on your design, that the recipe log/history/duplication/fork is also a way to allow a user to view/review it at a later time. Beside of the specific business logic of the fork mechanism (or other that are ascribable to extended features rather than to basic requirements in Lab1 text), the reviews shall appear consistently in every place they are supposed to be shown (according to your design).
      - Should you have a system that aggregates reviews (e.g. average scores shown into the user profile) you are asked to implement it with all required layers (data, VM, UI) but you are NOT mandated to provide the business logic to update correctly the score.
   4. Commit project. Push it to the remote repository

9. [Optional] Albeit not mandated.
it is suggested should you want to implement notications as push notifications (will be topic of Lab5) to place some placeholder deeplink triggers in the appropriate place in the NavHost to start verify the wiring can be implemented correctly.

## Evaluation

Your assignment will be evaluated on the following factors:

- **Navigation implementation and integration with MVVM or MVI Lite Architecture**: Correctness of the Navigation architecture implemented.
- **Repository Pattern**: Correct exploitation of interfaces for data and domain layer
- **UI and Business Logic implementation**: UI elements and related Logic are implemented complying to guidelines of Lab4
