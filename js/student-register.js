const API_BASE = "http://localhost:8080";

const form = document.getElementById("student-form");
const submitBtn = form ? form.querySelector('button[type="submit"]') : null;
const noteBox = document.querySelector(".note-box");
const phoneInput = document.getElementById("student-phone");
const nameInput = document.getElementById("student-name");
const emailInput = document.getElementById("student-email");

// Only allow numeric input for phone
if (phoneInput) {
  phoneInput.addEventListener("input", () => {
    phoneInput.value = phoneInput.value.replace(/[^0-9]/g, "");
  });
}

if (form) {
  form.addEventListener("submit", async (e) => {
    e.preventDefault();

    const name = nameInput ? nameInput.value.trim() : "";
    const phone = phoneInput ? phoneInput.value.replace(/[^0-9]/g, "") : "";
    const email = emailInput ? emailInput.value.trim() : "";

    // Validate phone
    if (!/^[6-9][0-9]{9}$/.test(phone)) {
      if (noteBox) {
        noteBox.innerHTML = "<strong>Error:</strong> Please enter a valid 10-digit Indian mobile number.";
        noteBox.style.backgroundColor = "rgba(220,53,69,0.12)";
        noteBox.style.borderLeftColor = "#dc3545";
        noteBox.scrollIntoView({ behavior: "smooth", block: "center" });
      }
      return;
    }

    if (!name) {
      if (noteBox) {
        noteBox.innerHTML = "<strong>Error:</strong> Please enter your full name.";
        noteBox.style.backgroundColor = "rgba(220,53,69,0.12)";
        noteBox.style.borderLeftColor = "#dc3545";
        noteBox.scrollIntoView({ behavior: "smooth", block: "center" });
      }
      return;
    }

    const formData = new FormData();
    formData.append("name", name);
    formData.append("studentPhone", phone);
    if (email) {
      formData.append("email", email);
    }

    const origText = submitBtn ? submitBtn.textContent : "";
    if (submitBtn) { submitBtn.textContent = "Registering…"; submitBtn.disabled = true; }

    try {
      const res = await fetch(`${API_BASE}/api/students/register`, {
        method: "POST",
        body: formData,
        mode: "cors"
      });
      const data = await res.json();

      if (res.ok && data.success) {
        form.reset();
        const successModal = document.getElementById("successModal");
        if (successModal) successModal.style.display = "flex";
      } else {
        if (noteBox) {
          const errMsg = data.message || data.error || "Failed to submit registration. Please try again.";
          noteBox.innerHTML = "<strong>Error:</strong> " + errMsg;
          noteBox.style.backgroundColor = "rgba(220,53,69,0.12)";
          noteBox.style.borderLeftColor = "#dc3545";
          noteBox.scrollIntoView({ behavior: "smooth", block: "center" });
        }
      }
    } catch (err) {
      console.error(err);
      if (noteBox) {
        noteBox.innerHTML = "<strong>Error:</strong> Network error or server crashed. Make sure the backend is running. Details: " + err.message;
        noteBox.style.backgroundColor = "rgba(220,53,69,0.12)";
        noteBox.style.borderLeftColor = "#dc3545";
      }
    } finally {
      if (submitBtn) { submitBtn.textContent = origText; submitBtn.disabled = false; }
    }
  });
}