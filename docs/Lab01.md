# LetMeCook - Project of Mobile Application Development

## Description

A food recipes sharing app is designed to help users find culinary recipes and propose their own creation to share them with the community (other users of the app).

This app enables users to discover (search, explore and filter) and “save” recipes published by other users, as well as allowing them to contribute with their own recipes in turn.

Registered users can, besides posting recipes, interact with the community by reviewing recipes published by others.

The platform also allows users to manage their published recipes, organize personal favorite list, post reviews, photos, and tips about recipes they have tried.

Furthermore, users can receive ***notifications*** about ***newly published recipes***, ***reviews received*** and ***personalized recommendations***.

The goal of this app is to **connect “kitchen people” and facilitate the discovery, creation, and sharing of community-based culinary recipes**.

The app shall support the following features:

- **User Authentication and Profiles**
  - User ***registration*** and ***login*** functionalities
  - ***Personal profile management***
    - Include basic recipe preferences (***types of cuisine***, ***dietary restrictions***, ***favorite ingredients***) and ***cooking role***[^1] (e.g. food lover, content creator, home cook, professional chef, …)

- **Managing Recipe Proposals**
  - Ability to create, edit and delete ***recipes (CRUD ops)***
    - Include estimated ***cost (range)***, ***preparation difficulty*** and ***cooking time***, ***ingredient list with quantities*** needed for the indicated ***servings*** and ***step-by-step instructions***.
    - Allow to ***import/duplicate*** from other recipes published on the platform.
  - ***Search and Explore recipes*** and/by ***filtering*** them based on some elements (at least 4, underscored are mandatory). E.g. by ***ingredients***, number of servings, ***cost range***, calories, dietary restrictions (e.g., vegan, gluten-free, fish-tarian, halal), type (e.g., appetizer, main dish, dessert), type of cousine/culture (asian, Italian, barbecue), …
  - **Save recipes** into personal favorite list (e.g. organized as custom “tasting menu”)
- **Review Tried Recipes and Share Opinions and Tips (restricted to authenticated users)**
  - **Publish reviews (w/ optional photos)**, and **tips about tried recipes** (e.g., DOs and DON’Ts, suggested variations)
  - ***Log/Track past recipes executed*** (recipes tried thanks to the platform)
- **Feedback via Notifications regarding**
  - ***Someone published a recipe starting from your own recipe (duplicated)***
  - ***Recommended recipes*** (just published or not) based on profile’s preferences
  - ***Reviews received*** on published recipes

Extensions are also encouraged

[^1]: Cooking roles are just information in the profile, it is not mandated to differentiate the users based on the role.
