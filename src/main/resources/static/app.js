const searchInput = document.getElementById("searchInput");
const typeFilter = document.getElementById("typeFilter");
const carCards = Array.from(document.querySelectorAll(".car-card"));
const resultsLabel = document.getElementById("resultsLabel");
const carCount = document.getElementById("carCount");

function updateCatalogView() {
    if (!carCards.length) {
        return;
    }

    const query = (searchInput?.value || "").trim().toLowerCase();
    const selectedType = (typeFilter?.value || "all").toLowerCase();
    let visibleCount = 0;

    carCards.forEach((card) => {
        const brand = (card.dataset.brand || "").toLowerCase();
        const model = (card.dataset.model || "").toLowerCase();
        const type = (card.dataset.type || "").toLowerCase();

        const matchesQuery = [brand, model, type].some((value) => value.includes(query));
        const matchesType = selectedType === "all" || type === selectedType;
        const isVisible = matchesQuery && matchesType;

        card.classList.toggle("is-hidden", !isVisible);
        if (isVisible) {
            visibleCount += 1;
        }
    });

    if (resultsLabel) {
        resultsLabel.textContent = visibleCount === carCards.length
            ? "Browse and book your next rental vehicle"
            : `Showing ${visibleCount} matching vehicle${visibleCount === 1 ? "" : "s"}`;
    }

    if (carCount) {
        carCount.textContent = String(visibleCount);
    }
}

searchInput?.addEventListener("input", updateCatalogView);
typeFilter?.addEventListener("change", updateCatalogView);

const brandInput = document.getElementById("brand");
const modelInput = document.getElementById("model");
const typeInput = document.getElementById("type");
const priceInput = document.getElementById("pricePerDay");

const previewBrand = document.getElementById("previewBrand");
const previewModel = document.getElementById("previewModel");
const previewType = document.getElementById("previewType");
const previewPrice = document.getElementById("previewPrice");

function updatePreview() {
    if (!brandInput || !modelInput || !typeInput || !priceInput) {
        return;
    }

    if (previewBrand) {
        previewBrand.textContent = brandInput.value.trim() || "Your brand";
    }
    if (previewModel) {
        previewModel.textContent = modelInput.value.trim() || "Your model";
    }
    if (previewType) {
        previewType.textContent = typeInput.value || "Type";
    }
    if (previewPrice) {
        const price = Number(priceInput.value || 0);
        previewPrice.textContent = `Rs ${price.toFixed(2)}/day`;
    }
}

[brandInput, modelInput, typeInput, priceInput]
    .filter(Boolean)
    .forEach((input) => input.addEventListener("input", updatePreview));

function updateBookingEstimate(form) {
    const startInput = form.querySelector(".booking-start");
    const endInput = form.querySelector(".booking-end");
    const priceTarget = form.querySelector(".booking-price");
    const card = form.closest(".car-card");
    const dailyPrice = Number(card?.dataset.price || 0);

    if (!startInput || !endInput || !priceTarget) {
        return;
    }

    if (!startInput.value || !endInput.value) {
        priceTarget.textContent = "Rs 0.00";
        return;
    }

    const startDate = new Date(startInput.value);
    const endDate = new Date(endInput.value);

    if (Number.isNaN(startDate.getTime()) || Number.isNaN(endDate.getTime()) || endDate < startDate) {
        priceTarget.textContent = "Select valid dates";
        return;
    }

    const difference = endDate.getTime() - startDate.getTime();
    const rentalDays = Math.floor(difference / (1000 * 60 * 60 * 24)) + 1;
    const totalPrice = rentalDays * dailyPrice;
    priceTarget.textContent = `Rs ${totalPrice.toFixed(2)} for ${rentalDays} day(s)`;
}

document.querySelectorAll(".booking-form").forEach((form) => {
    const inputs = form.querySelectorAll(".booking-start, .booking-end");
    inputs.forEach((input) => input.addEventListener("input", () => updateBookingEstimate(form)));
    updateBookingEstimate(form);
});

updateCatalogView();
updatePreview();
