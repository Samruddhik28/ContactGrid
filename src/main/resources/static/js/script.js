console.log("Script loaded");

// Wait for DOM to fully load before attaching event listeners
document.addEventListener("DOMContentLoaded", () => {
    let currentTheme = getTheme();
    
    // Apply initial theme from localStorage on page load
    changePageTheme(currentTheme, "");

    const changeThemeButton = document.querySelector('#theme_change_button');

    if (changeThemeButton) {
        changeThemeButton.addEventListener("click", () => {
            console.log("Change theme button clicked");
            
            let oldTheme = currentTheme;
            currentTheme = currentTheme === "dark" ? "light" : "dark";

            console.log("New theme:", currentTheme);
            changePageTheme(currentTheme, oldTheme);
        });
    }
});

// Save theme to local storage
function setTheme(theme) {
    localStorage.setItem("theme", theme);
}

// Get theme from local storage (defaults to "light")
function getTheme() {
    let theme = localStorage.getItem("theme");
    return theme ? theme : "light";
}

// Change current page theme on HTML tag & update UI text
function changePageTheme(theme, oldTheme) {
    setTheme(theme);

    const htmlElement = document.querySelector('html');

    if (oldTheme) {
        htmlElement.classList.remove(oldTheme);
    }

    htmlElement.classList.add(theme);

    // Update button text cleanly
    const changeThemeButton = document.querySelector('#theme_change_button');
    if (changeThemeButton) {
        const spanElement = changeThemeButton.querySelector("span");
        if (spanElement) {
            spanElement.textContent = theme === "light" ? "Dark" : "Light";
        }
    }
}