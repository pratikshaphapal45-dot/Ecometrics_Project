
document.getElementById("registerForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const message = document.getElementById("message");
    const button = document.querySelector("button[type='submit']");

    const adminPassword = document.getElementById("adminPassword").value;
    const confirmPassword = document.getElementById("confirmPassword").value;

    if (adminPassword !== confirmPassword) {
        message.textContent = "Passwords do not match!";
        message.style.color = "red";
        return;
    }

    const registrationData = {
        companyName: document.getElementById("companyName").value.trim(),
        industryType: document.getElementById("industryType").value,
        companyEmail: document.getElementById("email").value.trim(),
        adminName: document.getElementById("adminName").value.trim(),
        adminEmail: document.getElementById("adminEmail").value.trim(),
        adminPassword: adminPassword
    };

    button.disabled = true;
    button.textContent = "Registering...";

    message.style.color = "blue";
    message.textContent = "Registering company...";

    try {

        const response = await fetch("/api/companies/register", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(registrationData)

        });

        // Read response safely
        const responseText = await response.text();

        let result;

        try {
            result = JSON.parse(responseText);
        } catch {
            result = responseText;
        }

        if (response.ok) {

            message.textContent =
                (result.message || "Company registered successfully!") +
                " Redirecting to Login...";

            message.style.color = "green";

            document.getElementById("registerForm").reset();

            setTimeout(function() {
                window.location.href = "/login.html";
            }, 1500);

        } else {

            message.style.color = "red";

            message.textContent =
                typeof result === "string"
                    ? result
                    : result.message || "Registration failed!";

        }

    } catch (error) {

        console.error("Registration Error:", error);

        message.textContent =
            "Unable to connect to server. Please check backend!";

        message.style.color = "red";

    } finally {

        button.disabled = false;
        button.textContent = "Register Company";

    }

});
