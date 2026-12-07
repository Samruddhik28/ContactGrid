# ContactGrid

A full-stack Smart Contact Manager web application built with **Spring Boot 3** and **Java 17** that lets users securely store, organize, search, and manage personal and professional contacts in the cloud.

## Tech Stack

- **Backend:** Java 17, Spring Boot 3, Spring Security, Spring Data JPA
- **Frontend:** Thymeleaf, HTML5, CSS3, JavaScript
- **Authentication:** Form-based login & Google OAuth2
- **Cloud Storage:** Cloudinary (contact profile image uploads)
- **Build & Version Control:** Maven, Git

## Features

- **User Authentication & OAuth2:** Register and log in with email/password or sign in seamlessly using Google OAuth.
- **Contact Management (CRUD):** Add, view, update, and delete contacts with detailed profile fields.
- **Cloud Image Uploads:** Upload and store contact profile pictures via Cloudinary.
- **Search & Organization:** Quickly locate contacts and manage user-specific address books securely.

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
   cd ContactGrid
