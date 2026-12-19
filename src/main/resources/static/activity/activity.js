
const activityForm = document.getElementById("activityForm");

const categorySelect = document.getElementById("category");

const vehicleGroup = document.getElementById("vehicleGroup");
const fuelGroup = document.getElementById("fuelGroup");
const passengerGroup = document.getElementById("passengerGroup");
const gasGroup = document.getElementById("gasGroup");

const vehicleType = document.getElementById("vehicleType");
const fuelType = document.getElementById("fuelType");
const passengerCount = document.getElementById("passengerCount");
const gasType = document.getElementById("gasType");

const unitSelect = document.getElementById("unit");

const message = document.getElementById("message");
const saveButton = document.getElementById("saveButton");

let currentIndustry = "";

// Industry-wise Vehicle Options
function loadVehicleOptions(industry) {

    const vehicleOptions = {
        IT: ["Car", "Bus", "Bike", "Other"],

        Manufacturing: ["Truck", "Bus", "Car", "Other"],

        Healthcare: ["Ambulance", "Hospital Bus", "Car", "Other"],

        Hospitality: ["Hotel Shuttle", "Guest Transport", "Car", "Other"]
    };

    vehicleType.innerHTML =
        '<option value="">Select Vehicle</option>';

    const options = vehicleOptions[industry] || [];

    options.forEach(function(vehicle) {

        const option = document.createElement("option");

        option.value = vehicle;
        option.textContent = vehicle;

        vehicleType.appendChild(option);

    });
}

// Update Transport and Gas Fields
function updateActivityFields() {

    const category = categorySelect.value.toLowerCase();

    const isTransport = category.includes("transport");
    const isMedicalGas = category.includes("medical gas");

    // Transport fields
    vehicleGroup.style.display = isTransport ? "block" : "none";
    fuelGroup.style.display = isTransport ? "block" : "none";
    passengerGroup.style.display = isTransport ? "block" : "none";

    vehicleType.required = isTransport;
    fuelType.required = isTransport;
    passengerCount.required = isTransport;

    if (!isTransport) {
        vehicleType.value = "";
        fuelType.value = "";
        passengerCount.value = "";
    }

    // Medical Gas fields
    gasGroup.style.display = isMedicalGas ? "block" : "none";

    gasType.required = isMedicalGas;

    if (!isMedicalGas) {
        gasType.value = "";
    }

    // Medical Gas unit
    if (isMedicalGas) {
        unitSelect.value = "kg";
        unitSelect.disabled = true;
    } else {
        unitSelect.disabled = false;
    }
}

// Load Industry-wise Categories
async function loadCategories() {

    try {

        message.style.color = "blue";
        message.textContent = "Loading company categories...";

        const response = await fetch("/api/activities/categories", {
            method: "GET",
            credentials: "same-origin"
        });

        const result = await response.json();

        if (!response.ok) {

            message.style.color = "red";
            message.textContent =
                result.message || "Unable to load categories!";

            if (response.status === 401) {
                window.location.href = "/login.html";
            }

            return;
        }

        currentIndustry = result.industryType;

        loadVehicleOptions(currentIndustry);

        categorySelect.innerHTML =
            '<option value="">Select Category</option>';

        result.categories.forEach(function(category) {

            const option = document.createElement("option");

            option.value = category;
            option.textContent = category;

            categorySelect.appendChild(option);

        });

        message.style.color = "green";
        message.textContent =
            result.industryType + " categories loaded successfully!";

    } catch (error) {

        console.error("Category Error:", error);

        message.style.color = "red";
        message.textContent = "Server connection failed!";

    }
}

categorySelect.addEventListener("change", updateActivityFields);

loadCategories();

// Save Activity
activityForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const monthValue = document.getElementById("month").value;

    if (!monthValue) {
        message.style.color = "red";
        message.textContent = "Please select activity month!";
        return;
    }

    const category = categorySelect.value;

    if (!category) {
        message.style.color = "red";
        message.textContent = "Please select Activity Category!";
        return;
    }

    const isTransport = category.toLowerCase().includes("transport");
    const isMedicalGas = category.toLowerCase().includes("medical gas");

    if (isTransport && !vehicleType.value) {
        message.style.color = "red";
        message.textContent = "Please select Vehicle Type!";
        return;
    }

    if (isTransport && !fuelType.value) {
        message.style.color = "red";
        message.textContent = "Please select Fuel Type!";
        return;
    }

    const passengerValue = parseInt(passengerCount.value);

    if (isTransport && (!passengerValue || passengerValue < 1)) {
        message.style.color = "red";
        message.textContent = "Please enter valid Passenger Count!";
        return;
    }

    if (isMedicalGas && !gasType.value) {
        message.style.color = "red";
        message.textContent = "Please select Medical Gas Type!";
        return;
    }

    const quantityValue = parseFloat(
        document.getElementById("quantity").value
    );

    if (!quantityValue || quantityValue <= 0) {
        message.style.color = "red";
        message.textContent = "Please enter valid Quantity!";
        return;
    }

    const monthParts = monthValue.split("-");

    const activityData = {

        category: category,

        activityName: isTransport ? vehicleType.value : null,

        vehicleType: isTransport ? vehicleType.value : null,

        fuelType: isTransport ? fuelType.value : null,

        passengerCount: isTransport ? passengerValue : null,

        gasType: isMedicalGas ? gasType.value : null,

        quantity: quantityValue,

        unit: isMedicalGas
            ? "kg"
            : unitSelect.value,

        department: document.getElementById("department").value.trim(),

        activityMonth: monthParts[1],

        activityYear: parseInt(monthParts[0])

    };

    try {

        saveButton.disabled = true;

        message.style.color = "blue";
        message.textContent = "Saving activity...";

        const response = await fetch("/api/activities", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            credentials: "same-origin",

            body: JSON.stringify(activityData)

        });

        const result = await response.json();

        if (response.ok) {

            message.style.color = "green";
            message.textContent = "Activity saved successfully!";

            activityForm.reset();

            updateActivityFields();

        } else {

            message.style.color = "red";

            message.textContent =
                result.message || "Failed to save activity!";

            if (response.status === 401) {

                message.textContent =
                    "Please login again as Company Admin.";

                setTimeout(function() {
                    window.location.href = "/login.html";
                }, 1500);
            }
        }

    } catch (error) {

        console.error("Activity Error:", error);

        message.style.color = "red";
        message.textContent = "Server connection failed!";

    } finally {

        saveButton.disabled = false;

    }

});

