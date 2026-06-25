# A Recipe Sharing Application

Lab02 - Show and edit user profile, show travel proposal description

## Learning objectives

- Designing rudimental UX/navigation layers
- Using JepackCompose to build UI screens
- Using CameraX to take photos
- Activity LifeCycle Management
- Using data class(es) to model entities and promote them to states, interact with View Model
- Applying State Hoisting and Unidirectional Data Flow (UDF) patterns

## Description

From the Lab1 description:

> A food recipes sharing app is designed to help users find and create culinary experiences with a community of food enthusiasts. This app enables users to discover (explore and filter) and save recipes published by other users, as well as allowing them to contribute their own recipes in turn. Registered users can interact with the community by reviewing recipes. The platform allows users to manage their published recipes, organize personal favorite lists, post reviews, photos, and tips about recipes they have tried. Furthermore, users can receive notifications about newly published recipes and personalized recommendations.
>
> The goal of this app is to **connect food lovers and facilitate the discovery, creation, and sharing of community-based recipe experiences**.

In this Lab assignment you are asked to implement the following UIs/features:

- **User Authentication and Profiles**
  - ~~User registration and login functionalities (not in this lab2)~~
  - Personal profile management
    - Include basic recipe preferences (e.g. types of cuisine, dietary restrictions, favorite ingredients) and cooking role[^1] (e.g. food lover, content creator, home cook, professional chef, …).
- **Managing Recipe Proposals**
  - A View (read-only) of a prototypal recipe proposal (just the R of the CRUD ops)
    - By following the design you defined in Lab1 assignment.
    - Shall include estimated cost, preparation difficulty and cooking time, ingredient list with quantities needed for the indicated servings and step-by-step instructions
      - It is allowed to have some of these fields to be just dummy placeholders for now (e.g. custom widget, sections that depend on results of other portion of the application, etc.)

[^1] Cooking roles are just information in the profile, it is not mandated to differentiate the registered and logged-in users based on the role.

During this Lab you have to build an important part of the user journey of the app: the display of the user personal profile.

A user's page must display the useful information (starting with the information you designed in Lab1 assignment) that you intend to collect. A non-exhaustive list includes: first name, last name, nickname/alias, phone number, social profiles, profile picture, short-bio description (optional), recipe preferences (e.g. types of cuisine, dietary restrictions, favorite ingredients, allergies), and experience within the kitchen (cooking role).

Some of this information once added cannot be changed, others can be edited via an edit page while remaining required. Still others may be optional. You are asked to decide which is which, **you must have** at least **one** for each behavior.

It is therefore necessary to design a **display (presentation)** screen and an **edit** screen for profile information.

The user can choose their default profile image from either a set of pre-defined icons or a monogram based on their first and last name, or they can upload an image from the gallery, or a photo they hereby shoot.

Beware that, depending on the app product strategy and UX choices that you defined in Lab1, it may be that:

- some information should be hidden depending on other factors (e.g. userB reading profile owned by userA, userC- recipe proposer- looking at the userA profile when userA have already bookmarked or cooked some userC recipe).
- Some additional information has to be shown. E.g.  History/log past recipes executed (recipes tried thanks to the platform), a summary/average score of the reviews received, the favourite(s) recipes, etc.

Also, let’s start to work on recipe proposals which are at the core of the product. It is crucial to start implementing the UI to show the recipe proposal description.

The view shall include related information such as estimated cost, preparation difficulty and cooking time, ingredient list with quantities needed for the indicated servings and step-by-step instructions.

## Steps

1. To accept the assignment, in GitHub Classroom as you did in Lab1, using the link provided into Submission rules.
    - [DISCLAIMER] You will find some "reminders to commit" in this steps. We encourage you to commit frequently (even more than the step suggested) as we use git history also to assess realistic progress and individual contributions. Avoid a single commit with "code dump".
    - As for Lab 1 it is strongly suggested to adopt the GitFlow pipeline <https://infinum.com/handbook/android/building-quality-apps/using-git>.

2. Creating a new project on Android Studio (suggested min SDK level API 34)
    - Phone and Tablet → Empty Activity (Jetpack compose)

3. MainActivity shall host three buttons:
    1. GoToOwnProfile: **Must** open the UserProfileScreen as seen from the user owning it;
       - The profile MUST be associated (owned) to a user with an **"internalID" = 101**
    2. GoToOtherProfile: Must open the UserProfileScreen (of user InternalID=101) as seen from a generic other user (not owning it). You can decide if the other used is another loggedIn user (e.g.  or a guest);
    3. ViewRecipeProposal: Must open the RecipeProposalScreen as seen from a generic user (not the creator of it); To implement this rudimental navigation you can decide to do of the following A/B:
       - [suggested SAA] host each respective composable view (*Screen) into the MainActivity (by hot-swapping them).
       - [MAA] to host them into separate activities (launch with **explicit** intents or contracts if needed)

    is OK if to access one of the other options (a/b/c) it is needed to relaunch the app to click on another button (without making any code change/rebuild). Assume user 101 and other user (except for guest) has already successfully logged in.

4. **Create and customize the UserProfileScreen component**. Start with the User Information pane component
    1. The purpose of this screen is to show a basic set of data about a user. This should comprise, **at least**, the following items:
       - Photo (possibly a default image stored as a drawable resource)
       - Full Name (user real name)
       - Nickname/Alias (user chosen public identity)
       - Basic recipe preferences, cooking role, etc..
       - Any other extra data items relevant to the application that your group has included in the application design (Lab1)
         - If some elements require custom widgets to be implemented (not provided by android standard library) you can for now use a placeholder box with clear indication of the piece of UI they are referring to, or include a static drawable of the widget UI draft (as to give a preview of what is expected as final result).
    2. If the user hasn't already chosen a photo, you have to show either a default icon or a monogram with the initials of his first and last name.
    3. The user profile data has to be stored into dedicated data class(es) containing at minimum: full name, nickname, profile picture reference (URL or resource ID), and any other relevant fields states your group defined in Lab1.
    4. To test/preview the UI you can set default placeholders (hardcoded instance of the data classes).
    5. Ensure that the layout you defined in Lab1, reasonably comply with the one sketched in the following picture, and potentially adjust it accordingly
    6. The UserProfile **must be responsive** to ***different screen sizes, aspect ratios (fixed for each run, not needed to use adaptive layouts)*** and ***different orientations (portrait/landscape)***: check that everything works as expected by choosing different device presets or setting different ***Previews***, both in landscape and in portrait mode
    7. Commit project. Push it on the remote repository
5. Create an overflow menu in the ***TopAppBar*** component, with a single item having a pencil icon.
6. Create a second pane component (EditProfile pane) that allows the user to edit his personal data
    1. The new layout will resemble the previous one, with the exception that all Text components allowed to be modified will now be editable.
    2. Make sure that the components are filled with the previous values and that the validation is performed on saving.
    3. Display useful information to the user if an error occurs during validation.
    4. Use the background information contained in the document: <https://developer.android.com/develop/ui/compose/text/user-input>
    5. The input fields must implement a smart keyboard. You need to customize the displayed keys to the data item to be entered (generic text, e-mail address, numbers, …). Use ***[KeyboardOptions](https://developer.android.com/reference/kotlin/androidx/compose/foundation/text/KeyboardOptions)*** for it
7. The ImageComponent will have to show a Button on top of it, labeled with a camera icon
    - If the user clicks on the Button a floating context menu appears, showing the following options:
       - Select an image from the phone gallery
       - Use the camera to take a picture
          - For the moment, simply log the user tap for information or display a ***toast for debugging purposes***.
8. Use the (simplified) ViewModel architecture to store data and handle their graphical representation, sharing the same model (data class) among the screens and edit modes.
    1. If the user rotates the device, data entered so long should not be lost (if the pane is hosted in the MainActivity instead of the preview)
    2. If the user clicks the back button while in edit mode, changes must be persisted and navigation to the appropriate screen component will occur
       - Even in this case, validation of the fields must be ensured. If validation fails on the back button event, you have to handle this appropriately (e.g. restore the last valid state, deny to go back till data can be validated, etc.)
    3. Apply State Hoisting and Unidirectional Data Flow (UDF) principles: stateful logic must live in the ViewModel while composables must be stateless where possible, receiving data and callbacks as parameters.
9. Commit project. Push it to the remote repository.
10. Update the Edit Profile panel to allow the user to select a different image. Users can select a profile picture from the gallery or take a new picture.
    1. First option: "Use the camera to take a picture".

        Carefully read the tutorial/document <https://developer.android.com/codelabs/camerax-getting-started> (till step 5 included) ~~<https://developer.android.com/media/camera/camera-intents>~~, and use the contained guidelines to allow the user to launch the default camera application in order to snap a new picture and to return it to the application
        - Use the returned imagedata to update the picture shown.
    2. Second option: "Select an image from the phone gallery". Launch a new activity to allow the user to select an image from the gallery. Use [coil](<https://coil-kt.github.io/coil/compose/>) to display it using its URI.
    3. Commit project. Push it on the remote repository
11. **Create and customize a *"view-only"* RecipeProposalScreen component.**
    1. Follow the design you defined in Lab1
    2. Use placeholder data/resources to fill the required fields and drawables.
    3. A non-exhaustive list of recipe proposal information includes:
        Hero (image header with a significative picture), estimated cost, preparation difficulty and cooking time, ingredient list with quantities needed for the indicated servings and step-by-step instructions.
    4. Commit project. Push it to the remote repository.

## Submission rules

- The design and the code of the user interface will be evaluated.
- The **last commit on the main/master branch before the deadline** will be evaluated.

Alternatively, create a release and label it "completed".

- The use of **third-party** libraries (e.g. to implement custom/advanced widgets) **must be approved** by using the procedure (you can also access a list of already evaluated libs)
  - You are already allowed to use **any material components** of jetpack compose (approval not needed)

    Material Components  |  Jetpack Compose  |  Android Developers

## Evaluation

Your assignment will be evaluated on the following factors:

- **Information Validation flow**: Information Validation flow for UserProfile correct handling.
- **Responsive Layout**: UserProfile is implemented reacting to rotation of device and information kept (when launched via Activity).
- **UI implementation**: UI elements are implemented complying to guidelines of Lab2 text and Lab1 assignment design of the group (when not specified otherwise)
- **CameraX**: CameraX correct usage and flow
- **Data Class usage for User Profile**: UserProfile information are modeled using data classes.
  - Nice to have also for the Recipe
- **State Hoisting and Unidirectional Data Flow (UDF)**: Composables are stateless/stateful based on where is more appropriate to comply with UDF (and state hoisting).
