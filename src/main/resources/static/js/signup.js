/* ✅ UNCHANGED — show/hide password works exactly the same */
function toggleSignupPassword(){
    let password = document.getElementById("signupPassword");
    let eyeIcon  = document.getElementById("signupEyeIcon");
    if(password.type === "password"){
        password.type = "text";
        eyeIcon.src   = "/image/eye-close.png";
    } else {
        password.type = "password";
        eyeIcon.src   = "/image/eye-open.png";
    }
}

/* ✅ REPLACED — real API register instead of localStorage */
document.getElementById("signupForm").addEventListener("submit", async function(e){
    e.preventDefault();

    const firstName = document.getElementById("firstName").value.trim();
    const lastName  = document.getElementById("lastName").value.trim();
    const email     = document.getElementById("signupEmail").value.trim();
    const phone     = document.getElementById("signupPhone").value.trim();
    const password  = document.getElementById("signupPassword").value.trim();

    const errorDiv   = document.getElementById("errorMessage");
    const successDiv = document.getElementById("successMessage");
    const signupBtn  = document.getElementById("signupBtn");

    // Hide previous messages
    errorDiv.style.display   = "none";
    successDiv.style.display = "none";

    // ── Client-side validation ──────────────────────────
    if(!firstName || !lastName || !email || !password){
        showError("Please fill in all required fields.");
        return;
    }

    if(!email.includes("@")){
        showError("Please enter a valid email address.");
        return;
    }

    if(password.length < 8){
        showError("Password must be at least 8 characters.");
        return;
    }

    if(phone && !/^\d{11}$/.test(phone)){
    showError("Phone number must be exactly 11 digits (e.g. 09171234567).");
    return;
}
    // ────────────────────────────────────────────────────

    // Show loading state
    signupBtn.disabled    = true;
    signupBtn.textContent = "Creating account...";

    try {
        // ✅ Call your real Spring Boot register API
        const response = await fetch("/api/v1/auth/register", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                firstName: firstName,
                lastName:  lastName,
                email:     email,
                phone:     phone,
                password:  password
            })
        });

        const data = await response.json();

        if(!response.ok){
            // ── Handle validation errors from Spring Boot ──
            // Spring returns { "firstName": "required", "email": "invalid" }
            // OR { "message": "Email already registered" }
            if(typeof data === "object" && !data.message){
                // Validation errors — join all messages
                const messages = Object.values(data).join(" • ");
                showError(messages);
            } else {
                showError(data.message || "Registration failed. Please try again.");
            }
            return;
        }

        // ✅ Registration successful — save token and redirect
        localStorage.setItem("scente_token", data.token);
        localStorage.setItem("scente_user", JSON.stringify({
            email: data.email,
            role:  data.role
        }));

        // Show success message briefly before redirecting
        showSuccess("Account created successfully! Redirecting...");

        // Redirect to home page after 1.5 seconds
        setTimeout(() => {
            window.location.href = "/home";
        }, 1500);

    } catch(error) {
        showError("Cannot connect to server. Please try again.");
    } finally {
        signupBtn.disabled    = false;
        signupBtn.textContent = "SIGN UP";
    }
});

function showError(message){
    const errorDiv = document.getElementById("errorMessage");
    errorDiv.textContent   = message;
    errorDiv.style.display = "block";
}

function showSuccess(message){
    const successDiv = document.getElementById("successMessage");
    successDiv.textContent   = message;
    successDiv.style.display = "block";
}