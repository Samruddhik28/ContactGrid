# ContactGrid

A full-stack Smart Contact Manager web application built with **Spring Boot 3** and **Java 17** that lets users securely store, organize, search, and manage personal and professional contacts in the cloud.

## Live Demo
**[Launch ContactGrid Live](https://contactgrid.onrender.com)** *(Update with your exact Render URL if different)*

## Screenshots

### 1. Landing Page & Dark Mode Support
<!-- DRAG & DROP LANDING PAGE SCREENSHOT HERE -->
<img width="1327" height="785" alt="Screenshot 2026-12-08 125254" src="https://github.com/user-attachments/assets/031f28e0-ea9e-49d2-b4ee-802a964749dd" />

### 2. Multi-Provider OAuth2 & Credentials Login
<!-- DRAG & DROP LOGIN PAGE SCREENSHOT HERE -->
<img width="1546" height="880" alt="Screenshot 2026-12-08 125754" src="https://github.com/user-attachments/assets/e98cb288-05e2-48bd-8655-3254a0046d55" />

### 3. User Registration
<!-- DRAG & DROP SIGNUP PAGE SCREENSHOT HERE -->
<img width="1582" height="912" alt="Screenshot 2026-12-08 125704" src="https://github.com/user-attachments/assets/c4eb0add-837f-4956-9cec-2f9e10cba46c" />

### 4. Cloud Contacts Directory & Cloudinary Avatars
<!-- DRAG & DROP ALL YOUR CONTACTS SCREENSHOT HERE -->
<img width="1917" height="1016" alt="Screenshot 2026-12-07 232739" src="https://github.com/user-attachments/assets/f67251e8-1f14-4a5e-9f5b-a419ebd9ee04" />

## Tech Stack

- **Backend:** Java 17, Spring Boot 3, Spring Security, Spring Data JPA
- **Frontend:** Thymeleaf, HTML5, CSS3, JavaScript (Light/Dark Theme Toggle)
- **Authentication:** Form-based login, Google OAuth2 & GitHub OAuth2
- **Cloud Storage:** Cloudinary (contact profile image uploads)
- **Build & Deployment:** Maven, Docker, Render

## Features

- **User Authentication & OAuth2:** Register and log in with encrypted email/password credentials or sign in seamlessly using **Google** or **GitHub** OAuth2 with strict per-user data isolation.
- **Contact Management (CRUD):** Add, view, update, and delete contacts with detailed profile fields, favorites pinning, and one-click email outreach.
- **Cloud Image Uploads:** Upload and store contact profile avatars via Cloudinary.
- **Search & CSV Export:** Quickly search contacts by name, email, or phone and export your address book to CSV.

## Environment Variables

Before running the application locally, configure the following environment variables (e.g., in Eclipse **Run Configurations** $\rightarrow$ **Environment**):

| Variable | Description |
| :--- | :--- |
| `SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_CLIENT_ID` | Google OAuth2 Client ID |
| `SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_CLIENT_SECRET` | Google OAuth2 Client Secret |
| `CLOUDINARY_CLOUD_NAME` | Your Cloudinary cloud name |
| `CLOUDINARY_API_KEY` | Your Cloudinary API key |
| `CLOUDINARY_API_SECRET` | Your Cloudinary API secret |

*(Adjust the database URL/username/password variables to match the placeholders in your `src/main/resources/application.properties` file.)*

## Local Setup & Run

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/Samruddhik28/ContactGrid.git](https://github.com/Samruddhik28/ContactGrid.git)
   cd ContactGrid<img width="1327" height="785" alt="Screenshot 2026-12-08 125254" src="https://github.com/user-attachments/assets/e8d2745d-540f-4b03-bb66-4a305215bf9a" />
