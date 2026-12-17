
# Student Management App

## Project Overview

The Student Management App is an Android application developed using Java and XML for Android Application Development Assignment 2.

The application demonstrates common mobile application screens, user input validation, Activity navigation, Android layouts, and support for light and dark themes.

## Technologies Used

- Java
- XML
- Android Studio
- Android SDK
- Git and GitHub

## Application Features

### 1. Splash Screen
Displays the application identity when the app launches.

### 2. Login
Provides email/username and password input fields, along with Login, Register, and Forgot Password navigation.

### 3. Registration
Allows users to enter their name, email, password, and confirm password.

### 4. Forgot Password
Accepts an email address and initiates the simulated password recovery process.

### 5. Reset Password
Allows users to enter and confirm a new password with validation.

### 6. Dashboard
Displays the main student management modules using cards or a grid with icons and text.

### 7. Profile
Displays user information and provides a Logout option.

### 8. Light and Dark Mode
Supports light and dark appearances using Android alternative resources.

## Technical Concepts Demonstrated

- LinearLayout
- GridLayout
- ConstraintLayout
- String and color resources
- Alternative night-mode resources
- Text, email, and password input controls
- Button click event handling
- Input validation
- Explicit Intents for Activity navigation

## Navigation Flow

Splash Screen → Login → Dashboard

From Login, users can navigate to Registration or Forgot Password.

Forgot Password → Reset Password

Dashboard → Main Modules or Profile

Profile → Logout → Login

## How to Run the Project

1. Clone or download this repository.
2. Open the project in Android Studio.
3. Wait for Gradle synchronization to complete.
4. Connect an Android device or start an emulator.
5. Select the app run configuration.
6. Click Run to launch the application.

## Authentication

Authentication and password recovery are simulated locally for this academic assignment. A backend server is not required.

## Repository

GitHub: https://github.com/Wajii07/Student-Management-App

## Author

Student Management App — Android Application Development Assignment 2

## Assignment 4 — Advanced Android Components

The Student Hub application has been extended with advanced
Android features using Java and XML.

### New Features

- SharedPreferences for persistent login sessions and profile data.
- SQLite database with complete CRUD operations.
- External data synchronization using MockAPI.
- REST API integration using Retrofit and Gson.
- GET, POST, PUT and DELETE API testing using Postman.
- WebView mini browser with navigation and loading controls.
- Interactive OpenStreetMap integration using osmdroid.
- Academic alerts and custom local notifications.
- AI-based image-to-text extraction using Google ML Kit OCR.

### Technologies Used

- Java
- XML
- Android Studio
- SharedPreferences
- SQLite
- RecyclerView
- Retrofit
- Gson
- MockAPI
- Postman
- WebView
- OpenStreetMap
- Google ML Kit

### Implementation Notes

- SQLite provides permanent offline student storage.
- Cloud synchronization is manual and one-way.
- MockAPI is used with fictional demonstration records.
- Map integration uses predefined demonstration coordinates.
- Notifications are instant local notifications.
- OCR uses a pre-trained on-device text recognition model.

This assignment continues the same Student Management App
developed in Assignments 2 and 3.

