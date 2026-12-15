// ─── SEARCH ICON TOGGLE ───────────────────────────────────────────────────────

function toggleFilterBar(event) {
    event.preventDefault();
    const bar = document.getElementById('filterBar');
    const isVisible = bar.style.display !== 'none';
    bar.style.display = isVisible ? 'none' : 'flex';
    if (!isVisible) {
        const input = document.getElementById('searchInput');
        if (input) input.focus();
    }
}

// Close filter bar when clicking outside
document.addEventListener('click', (e) => {
    const bar = document.getElementById('filterBar');
    const searchIcon = document.querySelector('.nav-icons a[onclick]');
    if (!bar || !searchIcon) return;
    if (!bar.contains(e.target) && !searchIcon.contains(e.target)) {
        bar.style.display = 'none';
    }
});


// ─── SEARCH: frontend filter ──────────────────────────────────────────────────

document.addEventListener('DOMContentLoaded', () => {
    const searchInput = document.getElementById('searchInput');
    if (!searchInput) return;

    searchInput.addEventListener('input', () => {
        const query = searchInput.value.trim().toLowerCase();
        let visibleCount = 0;

        document.querySelectorAll('.product-card').forEach(card => {
            const name = (card.querySelector('.product-name')?.textContent || '').toLowerCase();
            const desc = (card.querySelector('.product-desc')?.textContent || '').toLowerCase();
            const matches = name.includes(query) || desc.includes(query);
            card.style.display = matches ? '' : 'none';
            if (matches) visibleCount++;
        });

        // Hide entire section if all its cards are hidden
        document.querySelectorAll('.products-section').forEach(section => {
            const anyVisible = [...section.querySelectorAll('.product-card')]
                .some(c => c.style.display !== 'none');
            section.style.display = anyVisible ? '' : 'none';
        });
    });
});


// ─── CART & AUTH ─────────────────────────────────────────────────────────────

document.addEventListener("DOMContentLoaded", () => {

    async function addProductToCart(btn) {
        const name      = btn.dataset.name;
        const productId = btn.dataset.id;

        if (!productId) {
            SHModal.error('Product ID missing. Please try again.');
            return null;
        }

        const token = localStorage.getItem('scente_token');
        if (!token) {
            SHModal.loginRequired();
            return null;
        }

        try {
            const res = await fetch('/api/v1/cart', {
                method: 'POST',
                credentials: 'include',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({ productId: Number(productId), quantity: 1 })
            });

            if (!res.ok) {
                if (res.status === 401 || res.status === 403) {
                    localStorage.removeItem('scente_token');
                    SHModal.sessionExpired();
                    return null;
                }
                const err = await res.json().catch(() => ({}));
                SHModal.error(err.message || 'Could not add to cart. Please try again.');
                return null;
            }

        } catch (err) {
            SHModal.error('Could not connect to the server. Please check your connection and try again.');
            return null;
        }

        return name;
    }

    document.querySelectorAll(".cart-btn").forEach(btn => {
        btn.addEventListener("click", async () => {
            const productName = await addProductToCart(btn);
            if (productName) {
                SHModal.cartSuccess(productName);
            }
        });
    });

    document.querySelectorAll(".buy-btn").forEach(btn => {
        btn.addEventListener("click", async () => {
            const sku = btn.dataset.sku;
            if (sku) {
                window.location.href = `/home/promo-bundles/${sku}`;
                return;
            }
            const productName = await addProductToCart(btn);
            if (productName) {
                window.location.href = "/home/cart";
            }
        });
    });
});


// ─── USER ICON: profile vs login ─────────────────────────────────────────────

window.addEventListener('DOMContentLoaded', () => {
    const userIconLink = document.getElementById('userIcon');
    if (userIconLink) {
        if (localStorage.getItem('scente_token')) {
            userIconLink.setAttribute('href', '/home/profile');
        } else {
            userIconLink.setAttribute('href', '/login');
        }
    }
});