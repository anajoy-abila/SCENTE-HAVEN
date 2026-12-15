// ─── SCENTÉ HAVEN — SHARED MODAL UTILITY ──────────────────────────────────────
// Drop this file at: src/main/resources/static/js/modal.js
// Add to every page that needs modals:  <script th:src="@{/js/modal.js}"></script>
// (place it BEFORE all_products.js / promo_bundles.js)

(function () {

    // ── Inject modal HTML once ──────────────────────────────────────────────────
    function injectModal() {
        if (document.getElementById('sh-modal-overlay')) return;

        const overlay = document.createElement('div');
        overlay.id = 'sh-modal-overlay';
        overlay.innerHTML = `
            <div id="sh-modal">
                <div id="sh-modal-icon"></div>
                <div id="sh-modal-title"></div>
                <div id="sh-modal-msg"></div>
                <div id="sh-modal-actions"></div>
            </div>
        `;
        document.body.appendChild(overlay);

        // Close on backdrop click
        overlay.addEventListener('click', function (e) {
            if (e.target === overlay) SHModal.close();
        });

        // Close on Escape key
        document.addEventListener('keydown', function (e) {
            if (e.key === 'Escape') SHModal.close();
        });
    }

    // ── Inject styles once ─────────────────────────────────────────────────────
    function injectStyles() {
        if (document.getElementById('sh-modal-styles')) return;

        const style = document.createElement('style');
        style.id = 'sh-modal-styles';
        style.textContent = `
            #sh-modal-overlay {
                position: fixed;
                inset: 0;
                background: rgba(0, 0, 0, 0.40);
                display: flex;
                align-items: center;
                justify-content: center;
                z-index: 99999;
                opacity: 0;
                pointer-events: none;
                transition: opacity 0.2s ease;
                font-family: 'Poppins', sans-serif;
            }

            #sh-modal-overlay.sh-open {
                opacity: 1;
                pointer-events: all;
            }

            #sh-modal {
                background: #fff;
                border-radius: 16px;
                padding: 2rem 2rem 1.5rem;
                min-width: 300px;
                max-width: 400px;
                width: 90%;
                box-shadow: 0 12px 40px rgba(0, 0, 0, 0.18);
                text-align: center;
                transform: translateY(14px) scale(0.97);
                opacity: 0;
                transition: transform 0.22s ease, opacity 0.22s ease;
            }

            #sh-modal-overlay.sh-open #sh-modal {
                transform: translateY(0) scale(1);
                opacity: 1;
            }

            #sh-modal-icon {
                font-size: 42px;
                margin-bottom: 0.6rem;
                line-height: 1;
            }

            #sh-modal-title {
                font-size: 17px;
                font-weight: 700;
                color: #111;
                margin-bottom: 0.4rem;
            }

            #sh-modal-msg {
                font-size: 14px;
                color: #555;
                margin-bottom: 1.5rem;
                line-height: 1.55;
            }

            #sh-modal-actions {
                display: flex;
                gap: 10px;
                justify-content: center;
                flex-wrap: wrap;
            }

            .sh-modal-btn {
                height: 44px;
                padding: 0 24px;
                border: none;
                border-radius: 8px;
                font-family: 'Poppins', sans-serif;
                font-size: 14px;
                font-weight: 600;
                cursor: pointer;
                transition: opacity 0.15s, transform 0.1s;
            }

            .sh-modal-btn:hover  { opacity: 0.85; }
            .sh-modal-btn:active { transform: scale(0.97); }

            .sh-modal-btn.sh-primary {
                background: #c46a00;
                color: #fff;
            }

            .sh-modal-btn.sh-secondary {
                background: #fffec8;
                color: #111;
                border: 1.5px solid #ddd;
            }

            .sh-modal-btn.sh-neutral {
                background: #f5f5f5;
                color: #111;
                border: 1px solid #ddd;
            }

            .sh-modal-btn.sh-danger {
                background: #d32f2f;
                color: #fff;
            }
        `;
        document.head.appendChild(style);
    }

    // ── Public API ─────────────────────────────────────────────────────────────
    window.SHModal = {

        /**
         * Open a modal.
         * @param {object} opts
         * @param {string} opts.icon    - Emoji icon  e.g. '🛒'
         * @param {string} opts.title   - Bold heading
         * @param {string} opts.msg     - Body text
         * @param {Array}  opts.actions - [{label, cls, fn}]  cls: 'sh-primary' | 'sh-secondary' | 'sh-neutral' | 'sh-danger'
         */
        open: function (opts) {
            injectStyles();
            injectModal();

            document.getElementById('sh-modal-icon').textContent  = opts.icon  || '';
            document.getElementById('sh-modal-title').textContent = opts.title || '';
            document.getElementById('sh-modal-msg').textContent   = opts.msg   || '';

            const actionsEl = document.getElementById('sh-modal-actions');
            actionsEl.innerHTML = '';

            (opts.actions || []).forEach(function (action) {
                const btn = document.createElement('button');
                btn.className    = 'sh-modal-btn ' + (action.cls || 'sh-neutral');
                btn.textContent  = action.label;
                btn.addEventListener('click', function () {
                    SHModal.close();
                    if (typeof action.fn === 'function') action.fn();
                });
                actionsEl.appendChild(btn);
            });

            document.getElementById('sh-modal-overlay').classList.add('sh-open');
        },

        close: function () {
            const overlay = document.getElementById('sh-modal-overlay');
            if (overlay) overlay.classList.remove('sh-open');
        },

        // ── Shortcut: item added to cart ──────────────────────────────────────
        cartSuccess: function (productName) {
            SHModal.open({
                icon: '🛒',
                title: 'Added to cart!',
                msg: productName + ' has been added to your cart.',
                actions: [
                    { label: 'Continue shopping', cls: 'sh-secondary' },
                    { label: 'View cart', cls: 'sh-primary', fn: function () { window.location.href = '/home/cart'; } }
                ]
            });
        },

        // ── Shortcut: login required ──────────────────────────────────────────
        loginRequired: function () {
            SHModal.open({
                icon: '🔒',
                title: 'Login required',
                msg: 'Please log in to add items to your cart.',
                actions: [
                    { label: 'Cancel', cls: 'sh-neutral' },
                    { label: 'Log in', cls: 'sh-primary', fn: function () { window.location.href = '/login'; } }
                ]
            });
        },

        // ── Shortcut: session expired ─────────────────────────────────────────
        sessionExpired: function () {
            SHModal.open({
                icon: '⏱️',
                title: 'Session expired',
                msg: 'Your session has expired. Please log in again.',
                actions: [
                    { label: 'Log in', cls: 'sh-primary', fn: function () { window.location.href = '/login'; } }
                ]
            });
        },

        // ── Shortcut: generic error ───────────────────────────────────────────
        error: function (msg) {
            SHModal.open({
                icon: '⚠️',
                title: 'Something went wrong',
                msg: msg || 'Please try again.',
                actions: [
                    { label: 'OK', cls: 'sh-neutral' }
                ]
            });
        }
    };

})();