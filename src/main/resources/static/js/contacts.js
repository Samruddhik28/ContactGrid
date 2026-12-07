console.log("Contacts script loaded");

// Safe Flowbite Modal initialization
const modalElement = document.getElementById("view_contact_modal");
let contactModal = null;

if (modalElement && typeof Modal !== "undefined") {
    const options = {
        placement: "center",
        backdrop: "dynamic",
        backdropClasses: "bg-gray-900/50 dark:bg-gray-900/80 fixed inset-0 z-40",
        closable: true,
    };
    contactModal = new Modal(modalElement, options);
}

// Open and populate contact modal via async fetch
async function loadContactData(id) {
    console.log("Loading contact details for ID:", id);
    try {
        const response = await fetch(`/user/contacts/api/${id}`);
        if (!response.ok) {
            throw new Error("Failed to load contact data");
        }

        const data = await response.json();
        console.log("Fetched contact data:", data);

        // Populate Modal Fields
        document.getElementById("contact_name").innerText = data.name || "N/A";
        document.getElementById("contact_email").innerText = data.email || "N/A";
        document.getElementById("contact_phone").innerText = data.phoneNumber || "Not Provided";
        document.getElementById("contact_address").innerText = data.address || "Not Provided";
        document.getElementById("contact_about").innerText = data.description || "No description available.";
        document.getElementById("contact_favorite").innerText = data.favorite ? "Yes ⭐" : "No";

        // Image Handling
        const imageElement = document.getElementById("contact_image");
        imageElement.src = data.picture && data.picture.trim() !== "" ? data.picture : "/images/telephone.png";

        // Website Link
        const websiteElement = document.getElementById("contact_website");
        if (data.websiteLink && data.websiteLink.trim() !== "") {
            websiteElement.href = data.websiteLink;
            websiteElement.classList.remove("hidden");
            websiteElement.classList.add("flex");
        } else {
            websiteElement.classList.add("hidden");
            websiteElement.classList.remove("flex");
        }

        // LinkedIn Link (matches Contact.java field 'linkedLink')
        const linkedinElement = document.getElementById("contact_linkedin");
        if (data.linkedLink && data.linkedLink.trim() !== "") {
            linkedinElement.href = data.linkedLink;
            linkedinElement.classList.remove("hidden");
            linkedinElement.classList.add("flex");
        } else {
            linkedinElement.classList.add("hidden");
            linkedinElement.classList.remove("flex");
        }

        // Show Modal (uses Flowbite if available, otherwise toggles Tailwind classes directly)
        if (contactModal) {
            contactModal.show();
        } else if (modalElement) {
            modalElement.classList.remove("hidden");
            modalElement.classList.add("flex");
        }

    } catch (error) {
        console.error("Error fetching contact details:", error);
        alert("Unable to load contact details.");
    }
}

// Close Modal
function closeContactModal() {
    if (contactModal) {
        contactModal.hide();
    }
    if (modalElement) {
        modalElement.classList.add("hidden");
        modalElement.classList.remove("flex");
    }
}

// Delete Contact with SweetAlert2 Confirmation + Native Fallback
function deleteContact(id) {
    if (typeof Swal !== "undefined") {
        Swal.fire({
            title: "Are you sure?",
            text: "You won't be able to revert this contact deletion!",
            icon: "warning",
            showCancelButton: true,
            confirmButtonColor: "#3085d6",
            cancelButtonColor: "#d33",
            confirmButtonText: "Yes, delete it!"
        }).then((result) => {
            if (result.isConfirmed) {
                window.location.replace(`/user/contacts/delete/${id}`);
            }
        });
    } else if (confirm("Are you sure you want to delete this contact?")) {
        window.location.replace(`/user/contacts/delete/${id}`);
    }
}