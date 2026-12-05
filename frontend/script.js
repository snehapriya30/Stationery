
const API = "http://localhost:4040/api/stationery-items";

let allItems = [];

const form = document.getElementById("itemForm");
const table = document.getElementById("itemTable");
const message = document.getElementById("message");

// Display messages
function showMessage(text, success = true) {
    message.textContent = text;
    message.style.color = success ? "green" : "red";

    setTimeout(() => {
        message.textContent = "";
    }, 3500);
}

// Load all items
async function loadItems() {
    try {
        const response = await fetch(API);

        if (!response.ok) {
            throw new Error("Unable to load items");
        }

        allItems = await response.json();

        if (!Array.isArray(allItems)) {
            allItems = [];
        }

        displayItems(allItems);
        updateStats();

    } catch (error) {
        table.innerHTML =
            `<tr><td colspan="9">Unable to connect. Check your backend server and API URL.</td></tr>`;

        showMessage(error.message, false);
    }
}

// Display items
function displayItems(items) {
    table.innerHTML = "";

    if (items.length === 0) {
        table.innerHTML =
            `<tr><td colspan="9">No stationery items found.</td></tr>`;
        return;
    }

    items.forEach(item => {

        let status = "In Stock";
        let statusClass = "in-stock";

        if (Number(item.stockQuantity) === 0) {
            status = "Out of Stock";
            statusClass = "out-stock";
        } else if (Number(item.stockQuantity) <= 5) {
            status = "Low Stock";
            statusClass = "low-stock";
        }

        const row = document.createElement("tr");

        const values = [
            item.itemId,
            item.itemName,
            item.brand,
            item.category,
            item.itemCode,
            "₹" + Number(item.price).toFixed(2),
            item.stockQuantity
        ];

        values.forEach(value => {
            const td = document.createElement("td");
            td.textContent = value ?? "";
            row.appendChild(td);
        });

        const statusTd = document.createElement("td");
        const badge = document.createElement("span");
        badge.className = `status ${statusClass}`;
        badge.textContent = status;
        statusTd.appendChild(badge);
        row.appendChild(statusTd);

        const actionTd = document.createElement("td");

        const editBtn = document.createElement("button");
        editBtn.className = "edit-btn";
        editBtn.textContent = "Edit";
        editBtn.addEventListener("click", () => editItem(item.itemId));

        const deleteBtn = document.createElement("button");
        deleteBtn.className = "delete-btn";
        deleteBtn.textContent = "Delete";
        deleteBtn.addEventListener("click", () => deleteItem(item.itemId));

        actionTd.append(editBtn, deleteBtn);
        row.appendChild(actionTd);

        table.appendChild(row);
    });
}

// Update dashboard statistics
function updateStats() {
    document.getElementById("totalItems").textContent =
        allItems.length;

    const value = allItems.reduce((sum, item) =>
        sum + Number(item.price || 0) * Number(item.stockQuantity || 0), 0);

    document.getElementById("totalValue").textContent =
        "₹" + value.toFixed(2);

    const low = allItems.filter(item =>
        Number(item.stockQuantity) <= 5
    ).length;

    document.getElementById("lowStock").textContent = low;
}

// Add or Update item
form.addEventListener("submit", async function(event) {
    event.preventDefault();

    const id = document.getElementById("itemId").value;

    const item = {
        itemName: document.getElementById("itemName").value.trim(),
        brand: document.getElementById("brand").value.trim(),
        category: document.getElementById("category").value,
        itemCode: document.getElementById("itemCode").value.trim(),
        price: Number(document.getElementById("price").value),
        stockQuantity: Number(document.getElementById("stockQuantity").value)
    };

    if (!item.itemName || !item.brand || !item.category ||
        !item.itemCode || item.price < 0 || item.stockQuantity < 0) {
        showMessage("Please enter valid item details.", false);
        return;
    }

    try {
        const response = await fetch(
            id ? `${API}/${id}` : API,
            {
                method: id ? "PUT" : "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(item)
            }
        );

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || "Unable to save item");
        }

        showMessage(id ? "Item updated successfully!" :
                           "Item added successfully!");

        form.reset();
        resetForm();

        await loadItems();

    } catch (error) {
        showMessage(error.message, false);
    }
});

// Edit item
function editItem(id) {
    const item = allItems.find(i => i.itemId === id);

    if (!item) return;

    document.getElementById("itemId").value = item.itemId;
    document.getElementById("itemName").value = item.itemName;
    document.getElementById("brand").value = item.brand;
    document.getElementById("category").value = item.category;
    document.getElementById("itemCode").value = item.itemCode;
    document.getElementById("price").value = item.price;
    document.getElementById("stockQuantity").value = item.stockQuantity;

    document.getElementById("formTitle").textContent = "✏️ Update Item";
    document.getElementById("saveBtn").textContent = "Update Item";

    document.getElementById("manage").scrollIntoView({
        behavior: "smooth"
    });
}

// Delete item
async function deleteItem(id) {
    if (!confirm("Are you sure you want to delete this item?")) {
        return;
    }

    try {
        const response = await fetch(`${API}/${id}`, {
            method: "DELETE"
        });

        if (!response.ok) {
            throw new Error("Unable to delete item");
        }

        showMessage("Item deleted successfully!");
        await loadItems();

    } catch (error) {
        showMessage(error.message, false);
    }
}

// Reset form
function resetForm() {
    document.getElementById("itemId").value = "";
    document.getElementById("formTitle").textContent = "➕ Add New Item";
    document.getElementById("saveBtn").textContent = "Save Item";
}

// Clear button
document.getElementById("resetBtn").addEventListener("click", resetForm);

// Search items
document.getElementById("searchInput").addEventListener("input", filterItems);

document.getElementById("filterCategory").addEventListener("change", filterItems);

function filterItems() {
    const search = document.getElementById("searchInput")
        .value.toLowerCase();

    const category = document.getElementById("filterCategory").value;

    const filtered = allItems.filter(item => {
        const matchesSearch =
            (item.itemName || "").toLowerCase().includes(search) ||
            (item.brand || "").toLowerCase().includes(search);

        const matchesCategory =
            !category || item.category === category;

        return matchesSearch && matchesCategory;
    });

    displayItems(filtered);
}

// Start application
loadItems();
