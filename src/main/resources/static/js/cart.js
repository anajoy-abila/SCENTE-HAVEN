// ─── State ───────────────────────────────────────────────────────────────────
let cartItems = [];

// ─── DOM refs ────────────────────────────────────────────────────────────────
const itemsContainer    = document.getElementById('cartItemsContainer');
const selectAllCheckbox = document.getElementById('selectAllCheckbox');
const deleteSelectedBtn = document.getElementById('deleteSelectedBtn');

// ─── Auth header helper ───────────────────────────────────────────────────────
function getAuthHeaders() {
    const token = localStorage.getItem('scente_token'); // ← change to your login's key
    return {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
    };
}

// ─── API helpers ─────────────────────────────────────────────────────────────
async function apiGet(url) {
    const res = await fetch(url, {
        credentials: 'include',
        headers: getAuthHeaders()          // ← added
    });
    if (!res.ok) throw new Error(await res.text());
    return res.json();
}

async function apiPost(url, body) {
    const res = await fetch(url, {
        method: 'POST',
        credentials: 'include',
        headers: getAuthHeaders(),         // ← added
        body: JSON.stringify(body)
    });
    if (!res.ok) throw new Error(await res.text());
    return res.json();
}

async function apiPut(url, body) {
    const res = await fetch(url, {
        method: 'PUT',
        credentials: 'include',
        headers: getAuthHeaders(),         // ← added
        body: JSON.stringify(body)
    });
    if (!res.ok) throw new Error(await res.text());
    return res.json();
}

async function apiDelete(url) {
    const res = await fetch(url, {
        method: 'DELETE',
        credentials: 'include',
        headers: getAuthHeaders()          // ← added
    });
    if (res.status === 204) return null;
    if (!res.ok) throw new Error(await res.text());
    return res.json();
}

// ─── Load cart from server ────────────────────────────────────────────────────
async function loadCart() {
    try {
        const token = localStorage.getItem('scente_token'); // ← same key
        if (!token) {
            itemsContainer.innerHTML = '<div class="empty-cart-msg">Please log in to view your cart.</div>';
            return;
        }

        const data = await apiGet('/api/v1/cart');
        cartItems = data.items.map(item => ({ ...item, selected: false }));
        renderCart();
    } catch (err) {
        console.error('Failed to load cart:', err);
        itemsContainer.innerHTML = '<div class="empty-cart-msg">Could not load cart. Please log in.</div>';
    }
}

// ─── Render ───────────────────────────────────────────────────────────────────
function renderCart() {
    itemsContainer.innerHTML = '';

    if (cartItems.length === 0) {
        itemsContainer.innerHTML = '<div class="empty-cart-msg">Your cart is empty.</div>';
        selectAllCheckbox.checked = false;
        updateSummary();
        return;
    }

    let html = '<div class="items-group-wrapper">';

    cartItems.forEach((item, index) => {
        html += `
            <div class="cart-item" data-index="${index}" data-cart-item-id="${item.cartItemId}">
                <div class="item-checkbox-wrapper">
                    <input type="checkbox" class="item-checkbox" ${item.selected ? 'checked' : ''}>
                </div>
                <img src="${item.productImageUrl}" alt="${item.productName}">
                <div class="item-info">
                    <div class="item-name">${item.productName} <span>Scented Candle</span></div>
                    <div class="item-desc">${item.productPrice ? '₱' + Number(item.productPrice).toLocaleString('en-US', {minimumFractionDigits: 2}) : ''}</div>
                </div>
                <div class="quantity">
                    <button class="minus-btn">-</button>
                    <span>${item.quantity}</span>
                    <button class="plus-btn">+</button>
                </div>
                <div class="item-price">
                    ₱${Number(item.itemTotal).toLocaleString('en-US', {minimumFractionDigits: 2})}
                </div>
                <button class="remove-btn single-remove">🗑 DELETE</button>
            </div>
        `;
    });

    html += '</div>';
    itemsContainer.innerHTML = html;

    selectAllCheckbox.checked = cartItems.length > 0 && cartItems.every(i => i.selected);
    updateSummary();
    attachItemListeners();
}

// ─── Summary ──────────────────────────────────────────────────────────────────
function updateSummary() {
    const subtotal = cartItems
        .filter(i => i.selected)
        .reduce((sum, i) => sum + (Number(i.itemTotal) || 0), 0);

    document.getElementById('summarySubtotal').innerText =
        `₱${subtotal.toLocaleString('en-US', {minimumFractionDigits: 2})}`;
    document.getElementById('summaryShipping').innerText = '₱0.00';
    document.getElementById('summaryTotal').innerText =
        `₱${subtotal.toLocaleString('en-US', {minimumFractionDigits: 2})}`;
}

// ─── Per-item listeners ───────────────────────────────────────────────────────
function attachItemListeners() {

    document.querySelectorAll('.item-checkbox').forEach(cb => {
        cb.addEventListener('change', e => {
            const idx = e.target.closest('.cart-item').dataset.index;
            cartItems[idx].selected = e.target.checked;
            selectAllCheckbox.checked = cartItems.every(i => i.selected);
            updateSummary();
        });
    });

    document.querySelectorAll('.plus-btn').forEach(btn => {
        btn.addEventListener('click', async e => {
            const el     = e.target.closest('.cart-item');
            const idx    = el.dataset.index;
            const id     = el.dataset.cartItemId;
            const newQty = cartItems[idx].quantity + 1;
            try {
                const data = await apiPut(`/api/v1/cart/${id}`, { quantity: newQty });
                cartItems = data.items.map((item, i) => ({
                    ...item, selected: cartItems[i]?.selected ?? false
                }));
                renderCart();
            } catch (err) {
                alert('Could not update quantity: ' + err.message);
            }
        });
    });

    document.querySelectorAll('.minus-btn').forEach(btn => {
        btn.addEventListener('click', async e => {
            const el     = e.target.closest('.cart-item');
            const idx    = el.dataset.index;
            const id     = el.dataset.cartItemId;
            const newQty = cartItems[idx].quantity - 1;
            if (newQty < 1) return;
            try {
                const data = await apiPut(`/api/v1/cart/${id}`, { quantity: newQty });
                cartItems = data.items.map((item, i) => ({
                    ...item, selected: cartItems[i]?.selected ?? false
                }));
                renderCart();
            } catch (err) {
                alert('Could not update quantity: ' + err.message);
            }
        });
    });

    document.querySelectorAll('.single-remove').forEach(btn => {
        btn.addEventListener('click', async e => {
            const el = e.target.closest('.cart-item');
            const id = el.dataset.cartItemId;
            try {
                const data = await apiDelete(`/api/v1/cart/${id}`);
                cartItems = data.items.map((item, i) => ({
                    ...item, selected: cartItems[i]?.selected ?? false
                }));
                renderCart();
            } catch (err) {
                alert('Could not remove item: ' + err.message);
            }
        });
    });
}

// ─── Select All ───────────────────────────────────────────────────────────────
selectAllCheckbox.addEventListener('change', e => {
    cartItems.forEach(item => item.selected = e.target.checked);
    renderCart();
});

// ─── Delete Selected ─────────────────────────────────────────────────────────
deleteSelectedBtn.addEventListener('click', async () => {
    const selectedIds = cartItems.filter(i => i.selected).map(i => i.cartItemId);
    if (selectedIds.length === 0) {
        alert('Please select at least one item to delete.');
        return;
    }
    try {
        for (const id of selectedIds) {
            await apiDelete(`/api/v1/cart/${id}`);
        }
        await loadCart();
    } catch (err) {
        alert('Could not delete items: ' + err.message);
    }
});

// ─── Checkout ─────────────────────────────────────────────────────────────────
document.getElementById('checkoutBtn').addEventListener('click', () => {
    const selected = cartItems.filter(i => i.selected);
    if (selected.length === 0) {
        alert('Please select at least one item to checkout.');
        return;
    }
    sessionStorage.setItem('shippingItems', JSON.stringify(selected));
    window.location.href = '/home/shipping-info';
});

// ─── Init ─────────────────────────────────────────────────────────────────────
loadCart();