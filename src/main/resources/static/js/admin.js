console.log("admin user");

document
  .querySelector("#image_file_input")
  .addEventListener("change", function (event) {
    let file = event.target.files[0];
    if (file) {
      let reader = new FileReader();
      reader.onload = function () {
        document
          .querySelector("#upload_image_preview")
          .setAttribute("src", reader.result);
        document
          .querySelector("#upload_image_preview")
          .classList.remove("hidden");
      };
      reader.readAsDataURL(file);
    }
  });

// Clear image preview on form reset
const contactForm = document.querySelector("form");
if (contactForm) {
  contactForm.addEventListener("reset", () => {
    const preview = document.querySelector("#upload_image_preview");
    if (preview) {
      preview.setAttribute("src", "");
      preview.classList.add("hidden");
    }
  });
}