async function syncGuestCartToServer(token) {
    const guestCart = JSON.parse(localStorage.getItem("scente_cart")) || [];
    if (guestCart.length === 0) return;

    for (const item of guestCart) {
        try {
            await fetch("/api/v1/cart", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${token}`
                },
                body: JSON.stringify({
                    productId: item.id,
                    quantity: item.quantity
                })
            });
        } catch (err) {
            console.error(`Failed to sync "${item.name}" to cart:`, err);
        }
    }

    localStorage.removeItem("scente_cart");
}


/* ✅ UNCHANGED — show/hide password works exactly the same */
function togglePassword(){
    let password = document.getElementById("password");
    let eyeIcon = document.getElementById("eyeIcon");
    if(password.type === "password"){
        password.type = "text";
        eyeIcon.src = "/image/eye-close.png";
    } else {
        password.type = "password";
        eyeIcon.src = "/image/eye-open.png";
    }
}

/* ✅ REPLACED — real API login instead of localStorage */
document.getElementById("loginForm").addEventListener("submit", async function(e){
    e.preventDefault();

    const email    = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value.trim();
    const errorDiv = document.getElementById("errorMessage");
    const loginBtn = document.getElementById("loginBtn");

    // Hide previous error
    errorDiv.style.display = "none";

    // Basic validation
    if(!email || !password){
        showError("Please enter your email and password.");
        return;
    }

    // Show loading state on button
    loginBtn.disabled = true;
    loginBtn.textContent = "Logging in...";

    try {
        // ✅ Call your real Spring Boot login API
        const response = await fetch("/api/v1/auth/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email: email, password: password })
        });

        const data = await response.json();

        if(!response.ok){
            // API returned an error (wrong password, not found, etc.)
            showError(data.message || "Invalid email or password.");
            return;
        }

        // ✅ Save JWT token and user info to localStorage
        localStorage.setItem("scente_token", data.token);
        localStorage.setItem("scente_user", JSON.stringify({
            email: data.email,
            role:  data.role
        }));

        localStorage.setItem("userStatus", "logged_in");
        await syncGuestCartToServer(data.token);
        // ✅ Redirect based on role
        if(data.role === "ADMIN"){
            window.location.href = "/admin/dashboard";
        } else {
            window.location.href = "/home";   // goes to page1.html (your landing page)
        }

    } catch(error) {
        // Network error or server is down
        showError("Cannot connect to server. Please try again.");
    } finally {
        // Always re-enable button
        loginBtn.disabled = false;
        loginBtn.textContent = "LOG IN";
    }
});

function showError(message){
    const errorDiv = document.getElementById("errorMessage");
    errorDiv.textContent = message;
    errorDiv.style.display = "block";
}

// ── Forgot Password Modal ──────────────────────────────────────
function openForgotModal() {
    document.getElementById("forgotModal").classList.add("active");
    document.getElementById("forgotEmail").value = "";
    document.getElementById("forgotError").style.display  = "none";
    document.getElementById("forgotSuccess").style.display = "none";
}

function closeForgotModal() {
    document.getElementById("forgotModal").classList.remove("active");
}

// Click the dark backdrop → close
function handleModalClick(e) {
    if (e.target === document.getElementById("forgotModal")) closeForgotModal();
}

async function submitForgotPassword() {
    const email  = document.getElementById("forgotEmail").value.trim();
    const errDiv = document.getElementById("forgotError");
    const okDiv  = document.getElementById("forgotSuccess");
    const btn    = document.getElementById("forgotBtn");

    errDiv.style.display = "none";
    okDiv.style.display  = "none";

    if (!email) {
        errDiv.textContent   = "Please enter your email.";
        errDiv.style.display = "block";
        return;
    }

    btn.disabled    = true;
    btn.textContent = "Sending...";

    try {
        const res  = await fetch("/api/v1/auth/forgot-password", {
            method:  "POST",
            headers: { "Content-Type": "application/json" },
            body:    JSON.stringify({ email })
        });
        const data = await res.json();

        if (!res.ok) {
            errDiv.textContent   = data.message || "Something went wrong.";
            errDiv.style.display = "block";
        } else {
            // Generic message — never confirm whether email exists (security best practice)
            okDiv.textContent   = "If that email exists, a reset link has been sent.";
            okDiv.style.display = "block";
        }
    } catch (err) {
        errDiv.textContent   = "Cannot connect to server. Please try again.";
        errDiv.style.display = "block";
    } finally {
        btn.disabled    = false;
        btn.textContent = "Send Reset Link";
    }
}