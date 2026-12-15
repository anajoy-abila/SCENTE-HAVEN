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

// Close filter bar when clicking outside of it
document.addEventListener('click', (e) => {
    const bar = document.getElementById('filterBar');
    const searchIcon = document.querySelector('.nav-icons a[onclick]');
    if (!bar || !searchIcon) return;

    const clickedInsideBar  = bar.contains(e.target);
    const clickedSearchIcon = searchIcon.contains(e.target);

    if (!clickedInsideBar && !clickedSearchIcon) {
        bar.style.display = 'none';
    }
});


// ─── SORT & CATEGORY: reload page with URL params ────────────────────────────

function applySort(value) {
    const url = new URL(window.location.href);
    url.searchParams.set('sort', value);
    window.location.href = url.toString();
}

function applyCategory(value) {
    const url = new URL(window.location.href);
    if (value) {
        url.searchParams.set('category', value);
    } else {
        url.searchParams.delete('category');
    }
    if (!url.searchParams.get('sort')) {
        url.searchParams.set('sort', 'default');
    }
    window.location.href = url.toString();
}


// ─── SEARCH: frontend filter — no page reload ────────────────────────────────

document.addEventListener('DOMContentLoaded', () => {

    // Auto-open filter bar if sort/category params are active
    const params = new URLSearchParams(window.location.search);
    if (params.get('sort') || params.get('category')) {
        const bar = document.getElementById('filterBar');
        if (bar) bar.style.display = 'flex';
    }

    const searchInput = document.getElementById('searchInput');
    if (searchInput) {
        searchInput.addEventListener('input', () => {
            const query = searchInput.value.trim().toLowerCase();
            const cards = document.querySelectorAll('.product-card');
            const noResults = document.getElementById('noResults');
            let visibleCount = 0;

            cards.forEach(card => {
                const name     = (card.dataset.name     || '').toLowerCase();
                const category = (card.dataset.category || '').toLowerCase();
                const matches  = name.includes(query) || category.includes(query);
                card.style.display = matches ? '' : 'none';
                if (matches) visibleCount++;
            });

            if (noResults) {
                noResults.style.display = visibleCount === 0 ? 'block' : 'none';
            }

            // Hide empty section headers in grouped view
            document.querySelectorAll('.products-section').forEach(section => {
                const anyVisible = [...section.querySelectorAll('.product-card')]
                    .some(c => c.style.display !== 'none');
                section.style.display = anyVisible ? '' : 'none';
            });
        });
    }
});


// ─── CART & AUTH ─────────────────────────────────────────────────────────────

document.addEventListener("DOMContentLoaded", () => {

    function getToken() {
        return localStorage.getItem('scente_token');
    }

    async function addProductToCart(card) {
        const name      = card.querySelector("h3").textContent.trim();
        const productId = card.dataset.productId;

        if (!productId) {
            SHModal.error('Product ID missing. Please try again.');
            return null;
        }

        const token = getToken();
        if (!token) {
            SHModal.loginRequired();
            return null;
        }

        try {
            const response = await fetch('/api/v1/cart', {
                method: 'POST',
                credentials: 'include',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({ productId: Number(productId), quantity: 1 })
            });

            if (!response.ok) {
                const err = await response.json().catch(() => ({}));
                if (response.status === 401 || response.status === 403) {
                    localStorage.removeItem('scente_token');
                    localStorage.removeItem('scente_user');
                    SHModal.sessionExpired();
                    return null;
                }
                SHModal.error(err.message || 'Could not add to cart. Please try again.');
                return null;
            }

            return name;

        } catch (err) {
            SHModal.error('Could not connect to the server. Please check your connection and try again.');
            return null;
        }
    }

    document.querySelectorAll(".product-card").forEach(card => {
        const buyBtn  = card.querySelector(".buy-btn");
        const cartBtn = card.querySelector(".cart-btn");

        cartBtn.addEventListener("click", async () => {
            const productName = await addProductToCart(card);
            if (productName) {
                SHModal.cartSuccess(productName);
            }
        });

        buyBtn.addEventListener("click", async () => {
            const productName = await addProductToCart(card);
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
        if (localStorage.getItem('userStatus') === 'logged_out') {
            userIconLink.setAttribute('href', 'login');
        } else {
            userIconLink.setAttribute('href', 'profile');
        }
    }
});