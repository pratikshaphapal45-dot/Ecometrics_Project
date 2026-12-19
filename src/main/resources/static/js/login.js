
document.getElementById("loginForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;

    const message = document.getElementById("message");
    const button = document.querySelector("button[type='submit']");

    button.disabled = true;
    button.textContent = "Logging in...";

    try {
        const response = await fetch("/api/auth/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                email: email,
                password: password
            })
        });

        const result = await response.json();

        if (response.ok) {

            message.textContent = "Login successful! Opening Dashboard...";
            message.style.color = "green";

            // Save basic login details for dashboard display
            sessionStorage.setItem("fullName", result.fullName);
            sessionStorage.setItem("companyId", result.companyId);
            sessionStorage.setItem("userId", result.userId);

            setTimeout(function() {
                window.location.href = "/dashboard.html";
            }, 1000);

            return;

        } else {
            message.textContent = result.message || "Login failed!";
            message.style.color = "red";
        }

    } catch (error) {
        message.textContent = "Server connection failed!";
        message.style.color = "red";
    }

    button.disabled = false;
    button.textContent = "Login";
});
