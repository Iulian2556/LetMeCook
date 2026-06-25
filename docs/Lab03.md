# A Recipe Sharing Application

Lab3 – Manage Recipe Proposals

## Learning objectives

- (Using JetpackCompose to build interactive screens)
- Appling MVVM and MVI Lite architecture.
- Using the Repository Pattern
- Modelling the recipe proposals and its related information
- Modelling the recipe proposals list and its related filter
  - Displaying dynamic list of objects
- Modeling for NoSQL DBMS and persist locally using PaperDB

## Description

**From the Lab1 description**:

“A food recipes sharing app is designed to help users find and create culinary experiences with a community of food enthusiasts. This app enables users to discover (explore and filter) and save recipes published by other users, as well as allowing them to contribute their own recipes in turn. Registered users can interact with the community by reviewing recipes. The platform allows users to manage their published recipes, organize personal favorite lists, post reviews, photos, and tips about recipes they have tried. Furthermore, users can receive notifications about newly published recipes and personalized recommendations.

The goal of this app is to connect food lovers and facilitate the discovery, creation, and sharing of community-based recipe experiences.”

In this Lab assignment you are asked to implement, adopting the MVVM or MVI Lite (with manual dependency injection) architecture the following portion of the app/features:

- **Managing Recipe Proposals**
  - Ability to create, edit and delete recipe proposals (CRUD ops)
    - By following the design that you defined in Lab1
    - Shall include esteem cost (range), preparation difficulty and cooking time, ingredient list with quantities needed for the indicated servings and step-by-step instructions.
    - Allow to import/duplicate them from other recipes proposals published on the platform.
  - Manage the recipe proposals list and allow searching/exploring with support for filtering them based on some elements (at least 4, underscored are mandatory)
    - By ingredients;
    - Number of servings;
    - Cost range;
    - Calories;
    - Dietary restrictions (e.g., vegan, gluten-free, fish-tarian, halal, etc.);
    - Type (e.g., appetizer, main dish, dessert);
    - Type of cuisine/culture (e.g., Asian, Italian, BBQ, etc.).
    - …

**Recipe proposals** are the core of the product. Starting from the **prototype version** of recipe proposals developed in Lab 2, it is crucial to implement the UI to show them properly.

Recipe proposals should include related **information** such as include esteem cost (range), preparation difficulty and cooking time, ingredient list with quantities needed for the indicated servings and step-by-step instructions. It is essential to model the visualization of these data and, of course, to ensure proper editing capabilities.

Users should be able to view the **list of recipe proposals** and **filter** it based on on some elements (e.g., by ingredients, number of servings, cost range, calories, dietary restrictions (e.g., vegan, gluten-free, fish-tarian, halal, etc.), type (e.g., appetizer, main dish, dessert), type of cuisine/culture (Asian, Italian, BBQ, etc.), etc.

To test your UI without constantly retyping data, you can use hardcoded placeholder (similarly as in the previous lab) and it is suggested to also use PaperDB, a local NoSQL database. You will structure your local data exactly as you would in a cloud database: using "Books" (Collections) and "Keys" (Document IDs). This will ensure zero UI or Data Model rewrites are needed when we migrate to Firebase in next labs.

Note 1: You can use just one between MVVM or MVI Lite, or both (mix and match in different VMs)

Note 2: Navigation and Authenticating real users will be covered in upcoming labs.

Note 3: Should you need to implement modal/pop-up dialog, you are allowed resorting to hotswap composable. The UI content shall be provided via a stateless composable, and/or use Dialogs   E.g.

``` kotlin
@Composable fun StatelessConfirmationDialog(
  title: String, 
  message: String, 
  onConfirm: () -> Unit, 
  onDismiss: () -> Unit 
) {
  AlertDialog()
}

// Local Compose state strictly for UI presentation var showDialog by remember { mutableStateOf(false) }
Box{
  Button(onClick = { showDialog = true })
  if (showDialog) {
    StatelessConfirmationDialog(…, onConfirm = vm::handleDialogResult)
  }
}
```

## Steps

0. Remind to evaluate your teamwork (STEP 2) of Lab2 assignment by using the Moodle “Lab2Assignment – PeerWork review” before the deadline (preferably by today)

1. By now you should have also committed to (do STEP 1) Lab3 assignment by using the Moodle “Lab3Assignment – PeerWork review”

2. To accept the assignment, in Git Hub Classroom as you did in Lab2, use the link provided into Submission rules.
   1. [DISCLAIMER] As in the lab2, you will find some “reminders to commit” in these steps. We encourage you to commit frequently (even more than the step suggested) as we use git history also to assess realistic progress and individual contributions. Avoid a single commit with “code dump”.
   2. As for previous Labs it is strongly suggested to adopt the GitFlow pipeline <https://infinum.com/handbook/android/building-quality-apps/using-git>.

3. Creating a new project on Android Studio
   1. Phone and Tablet → Empty Activity (Jetpack compose)

4. Define the appropriate data model(s) (if you haven’t already) and implement data storage and retrieval, linking operations on your model to the data stored in the database
   1. An example of core entities you might need to model include Recipe Proposal, Ingredients, and Reviews.
      - You are not mandated to model entities which are not needed for the features to be implemented in this lab (e.g. Review) but is encouraged.
   2. Now is the time to apply the reasoning from Lab 1, where you were asked to conceptualize a possible ER diagram for the entities involved in your system.
   3. Bear in mind the NoSQL nature of DBMS we will use later (FirebaseDB), so model for schema-less collections, and carefully decide when de-normalizing.
   4. The data model MUST adopt the repository pattern. It is key that you implement interfaces for your data sources like the one below.

      ``` kotlin
      interface RecipeRepository {
        // Get all recipes published on the platform
        fun getAllRecipes(): Flow<List<Recipe>>

        // Get only the recipes created/owned by a specific user
        fun getRecipesByOwner(ownerId: String): Flow<List<Recipe>>

        // Save a new recipe
        suspend fun addRecipe(recipe: Recipe)
        …
      }
      ```

   5. Should you need, you can also resort to domain layer.
   6. You are allowed to implement this interface in pure FakeRepository : TheRepositoryInterface (that do not persist data), however it is suggested to start persisting them (also to make debugging/testing easier for you) via PaperDB. You are allowed to feed paperDB with placeholder/hardcoded data to inizialize it.
      - Check the slide deck on course material, here is a quick-start summary
      - Initialize PaperDB [https://github.com/pilgr/Paper] [https://ikaru19.medium.com/paperdb-for-paperless-data-kotlin-a5213ba3516f]
      - Add the PaperDB dependency to your project (by adding `implementation("io.github.pilgr:paperdb:2.7.2")` to the build.gradle). In your MainActivity or custom Application class, initialize it using `Paper.init(applicationContext)`.
      - Use the seed data approach if you want to share the DB with your colleagues via git.
      - Create e.g. a PaperRecipeRepository implementing your interface.
      - Treat Paper.book("recipes") as your collection, and use the recipe's ID as the key to save it.

5. The MainActivity shall host the following buttons(as for Lab2 Assignment, It is OK if to access one of the other options (a/b/c/....) it is needed to relaunch the app to click on another button (without making any code change/rebuild). Assume user 101 has already successfully logged in as described in [item 5.b.1]):
   1. RecipesList: Must open the ***RecipeProposalList*** containing all the recipe proposal in the platform (placeholder data use allowed);
   2. MyRecipeProposalList: Must open the ***OwnedRecipeProposalList*** as seen from the user owning them
      - As for Lab 2, the profile **MUST** be associated (owned) to a user with an **“internalID” = 101**
      - Suggested approach is to define the const val CURRENT_LOGGED_IN_USER_ID = 101 inside the object SessionManager [singleton]).

        ``` kotlin
        object SessionManager { 
          const val CURRENT_LOGGED_IN_USER_ID = "101" 
        }

        // somewhere in the code
        SessionManager.CURRENT_LOGGED_IN_USER_ID; 
        ```

      - CreateNewRecipeProposal: Initiate the process to create a new Recipe Proposal. This shall be assigned to the main user (must be available then in the MyRecipeProposalList)
      - If not already done, create a pure Kotlin Data Class for RecipeProposal.

        **Crucial**: Every field must have a default value (e.g., using `kotlin.util.Uuid` and defining `val id: String = Uuid.random().toString())`.
        Note: If Android Studio gives a warning about Uuid being experimental depending on your exact Kotlin 2.0.x version, you may need to add `@OptIn(ExperimentalUuidApi::class)`. Do not use any SQL annotations.]

      - Shall some features requested in this Lab assignment be reachable (according to your app Design of Lab1) just by views not already available (e.g. button on a tab of the navigation bar) you are allowed to include additional buttons in the main view as entry point to reach them.

      As for lab2, you can decide either [SAA] to host each respective composable view (*Screen) into the MainActivity (by hotswapping them) or [MAA] to host them into separate activities (launch with explicit intents or contracts if needed).

6. Create and customize the RecipeProposalScreen component.

   Start creating the ***ShowRecipeProposalDetails*** pane component.
  
   1. You can start from the “view-only” RecipeProposalScreen code you wrote for the Lab2 assignment (copy and paste here), **by completing it** according to your design (Lab1) providing potential widget that were just dummy/placeholder in the Lab2 assignment
   2. A non-exhaustive list of recipe proposal information includes:
      Hero (image header with a significative picture), estimated cost, preparation difficulty and cooking time, ingredient list with quantities needed for the indicated servings and step-by-step instructions.

7. Implement the piece(s) of UI needed to provide the mechanism to **Delete a recipe proposal**
   1. This must be available only to the user which owns (created) the recipe proposal.
   2. Provide the mechanism according to your Lab1 design.
      - A minimal implementation might be a Delete button (with a confirmation modal dialog) in the ShowRecipeProposalDetails and/or EditRecipeProposal

8. As you did in the previous lab with the User Information and EditProfile components, craft an ***EditRecipeProposal*** component for modifying information pertaining to an existing recipe proposal
   1. Make sure that the components are filled with the previous values and that the validation is performed on saving. Save only if information are correct otherwise prevent to finalize. Display useful information to the user if an error occurs during the validation.
   2. The chance to access ***EditRecipeProposal*** must be provided only to the user that owns (created) it.
   3. Commit project. Push it to the remote repository.

9. Provide the mechanism to create a new recipe proposal from scratch. Entry point shall be a ***NewRecipeProposal*** component
  According to the user flows and UX/UI you defined in Lab1 it may be that the creation of a new recipe proposal will not reuse the ***EditRecipeProposal component*** (all info provided in the same view) but should be scattered among different subsequent portions of views to scaffold the input proces. The latter resembles more a “Wizard” assisted process.

   1. This component shows up upon user action to create a new recipe proposal.
   2. It should be possible to provide all the information needed in the ShowRecipeProposalDetails component (the oen seen from a user not owning it).
      - Should you need to provide the ingredients in a structured way, it is enough to demonstrate the correct behavior with min 10 ingredients (e.g. as fake data and/or persisted list)
   3. Ensure that the inserted data withstands configuration changes (e.g. screen rotation w/ layout changes), **reactivity is not mandatory** (e.g. layout changes)
   4. Perform validation on saving. Save only if information are correct otherwise prevent to finalize. Display useful information to the user if an error occurs during validation.
   5. The new recipe proposal shall be locally stored (via PaperDB) and appear into the RecipeProposalList.
   6. In order to handle images, do not use local device (like Camera photos) for the Recipe Proposal images yet.
      - Your RecipeProposal class must store images as simple String URIs.
      - Placeholders: Place placeholder images (e.g., pasta.jpg) into your project's src/main/assets folder. Reference them using the string format: "file:///android_asset/pasta.jpg".
        Alternatively you can use direct url of images from the web, or stored in your git.
      - UI: Pass these strings directly to Coil's AsyncImage.
   7. Commit project. Push it to the remote repository.

10. Implement the user flows that allows to import/duplicate from another recipe proposal published in the platform (current or past).
    1. Comply with your design submitted in Lab1
    2. Commit project. Push it to the remote repository.
11. Create the RecipeProposalList pane component to display the list of recipe proposals available on the platform.
    1. Recipe proposal list may contain a large number of items and not all of them might be visible in the component’s viewport. Implement a suitable approach, as proposed in Android/Jetpack Compose, for efficiently displaying a collection of items. Consider adding animations to give users visual feedback of actions performed on the recipe proposal list.
    2. Enable filtering functionalities based on at least 4 elements, (underscored are mandatory). E.g. by ingredients, number of servings, cost range, calories, dietary restrictions (e.g., vegan, gluten-free, fish-tarian, halal), type (e.g., appetizer, main dish, dessert), type of cousine/culture (asian, Italian, barbecue), etc.
        - Have a look at official google dev resources like:
          - <https://m3.material.io/components/search/guidelines>
          - <https://m3.material.io/components/chips/guidelines>
          - <https://m3.material.io/components/cards/guidelines>
          - <https://developer.android.com/develop/ui/compose/quick-guides/content/filter-list-while-typing?hl=en>
        - A possible implementation might be to have a Search Bar, and a few Filter Chips, filtering a list/grid layout of recipe proposals (Cards)
        - You may consider to add “debouncing” via @OptIn(FlowPreview::class,ExperimentalMaterial3Api::class)
    3. Test your view with at least 8 recipe proposals in the system (hardcoded with placeholder data, together with those created via the NewRecipeProposal)
    4. Commit project. Push it to the remote repository.

12. Create the ***OwnedRecipeProposalList*** pane component. This component is conceptually similar to the general recipe proposals list but shows only the recipe proposal owned by (created by) a specific user. You should have designed it slightly differently from the ***RecipeProposalList*** in order to facilitate distinguishing them (e.g. the owned one may provide a list whereas the general one may provide a grid).
    1. Commit project. Push it to the remote repository.

13. [Optional] Albeit not mandated, you are encouraged to start prototyping entry point to other related portion of the application. E.g. place the widget (e.g. button) required to save a favourite and include the state in the architecture (VM, data model)

## Evaluation

Your assignment will be evaluated on the following factors:

- **MVVM or MVI Lite Architecture**: Correctness of the MVVM or MVI Lite architecture implemented.
- **Repository Pattern**: Correct exploitation of interfaces for data and domain layer
  - (0.1pts) PaperDB used for persistence.
- **Search and Filters**: Search and Filters working properly on the (Owned-) RecipesList
- **UI and Business Logic implementation**: UI elements and related Logic are implemented complying to guidelines of Lab3
