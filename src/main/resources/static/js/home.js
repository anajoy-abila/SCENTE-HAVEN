document.getElementById("logoutBtn").addEventListener("click", function() {
        // 1. Remove the security token and user data from the browser
        localStorage.removeItem("scente_token");
        localStorage.removeItem("scente_user");

        // 2. Redirect them back to the login page
        window.location.href = "/login"; 
    });