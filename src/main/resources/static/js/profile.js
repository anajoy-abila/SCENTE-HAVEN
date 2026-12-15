const API_BASE = "/api/v1/profile";

// Helper: get JWT token from storage
function getToken() {
    return localStorage.getItem('scente_token');
}

// Helper: build authenticated headers
function authHeaders() {
    return {
        "Content-Type": "application/json",
        "Authorization": `Bearer ${getToken()}`
    };
}

// ─── LOAD PROFILE ON PAGE LOAD ───────────────────────────────────────────────
window.addEventListener('DOMContentLoaded', async () => {
    if (!getToken()) {
        window.location.href = 'login';
        return;
    }

    // ✅ FIX 1: Show cached values INSTANTLY while API loads (prevents "Guest User" flash)
    const cachedName = localStorage.getItem('registeredUsername');
    const cachedAvatar = localStorage.getItem('registeredAvatar');
    if (cachedName) document.getElementById('displaySidebarUsername').textContent = cachedName;
    if (cachedAvatar) document.getElementById('sidebarAvatar').src = cachedAvatar;

    try {
        const res = await fetch(`${API_BASE}/me`, {
            headers: authHeaders()
        });

        if (res.status === 401) {
            window.location.href = 'login';
            return;
        }

        const data = await res.json();

        // Populate form fields from DB data
        document.getElementById('firstName').value      = data.firstName || '';
        document.getElementById('lastName').value       = data.lastName  || '';
        document.getElementById('birthDate').value      = data.birthDate || '';
        document.getElementById('phone').value          = data.phone     || '';
        document.getElementById('is_pwd').value         = data.pwd     ? '1' : '0';
        const seniorSelect = document.getElementById('is_senior');
        seniorSelect.value = data.senior ? '1' : '0';
        seniorSelect.disabled = true;
        document.getElementById('streetAddress').value  = data.streetAddress || '';
        document.getElementById('city').value           = data.city      || '';
        document.getElementById('province').value       = data.province  || '';
        document.getElementById('zipCode').value        = data.zipCode   || '';

        // ✅ FIX 2: Set sidebar name and avatar from API response
        const avatar = data.avatarBase64 || '/image/user.png';
        document.getElementById('sidebarAvatar').src = avatar;
        document.getElementById('displaySidebarUsername').textContent = data.firstName || '';
        currentAvatarBase64 = data.avatarBase64 || '';

        // ✅ FIX 3: Cache to localStorage so purchase/settings pages can read them
        localStorage.setItem('registeredUsername', data.firstName || '');
        localStorage.setItem('registeredAvatar', data.avatarBase64 || '');

    } catch (err) {
        console.error("Failed to load profile:", err);
    }
});

// ─── PREVIEW IMAGE BEFORE SAVE ───────────────────────────────────────────────
let currentAvatarBase64 = "";

function previewImage(input) {
    const file = input.files[0];
    if (!file) return;

    if (file.size > 2 * 1024 * 1024) {
        alert("Image is too large! Please choose an image smaller than 2MB.");
        input.value = "";
        return;
    }

    const reader = new FileReader();
    reader.onload = function(e) {
        document.getElementById('sidebarAvatar').src = e.target.result;
        currentAvatarBase64 = e.target.result;
    };
    reader.readAsDataURL(file);
}

// ─── SAVE PROFILE TO BACKEND ─────────────────────────────────────────────────
async function handleSave(btn) {
    const updatedFirstname     = document.getElementById('firstName').value.trim();
    const updatedLastname      = document.getElementById('lastName').value.trim();
    const updatedBirthdate     = document.getElementById('birthDate').value;
    const updatedPhone         = document.getElementById('phone').value.trim();
    const updatedIs_pwd        = document.getElementById('is_pwd').value === '1';
    const updatedIs_senior     = document.getElementById('is_senior').value === '1';
    const updatedStreetAddress = document.getElementById('streetAddress').value.trim();
    const updatedCity          = document.getElementById('city').value.trim();
    const updatedProvince      = document.getElementById('province').value.trim();
    const updatedZipCode       = document.getElementById('zipCode').value.trim();

    if (!updatedFirstname) {
        alert("First name cannot be empty!");
        return;
    }

    const payload = {
        firstName:    updatedFirstname,
        lastName:     updatedLastname,
        birthDate:    updatedBirthdate,
        phone:        updatedPhone,
        pwd:          updatedIs_pwd,
        senior:       updatedIs_senior,
        streetAddress:updatedStreetAddress,
        city:         updatedCity,
        province:     updatedProvince,
        zipCode:      updatedZipCode,
        avatarBase64: currentAvatarBase64
    };

    try {
        const res = await fetch(`${API_BASE}/me`, {
            method: "PUT",
            headers: authHeaders(),
            body: JSON.stringify(payload)
        });

        if (!res.ok) throw new Error("Save failed");

        const saved = await res.json();

        // ✅ FIX 4: Update sidebar and localStorage after successful save
        document.getElementById('displaySidebarUsername').textContent = saved.firstName || '';
        localStorage.setItem('registeredUsername', saved.firstName || '');
        if (currentAvatarBase64) {
            localStorage.setItem('registeredAvatar', currentAvatarBase64);
        }

        // Success feedback
        btn.textContent = 'SAVED ✓';
        btn.style.background = '#5a8a3c';
        setTimeout(() => {
            btn.textContent = 'SAVE';
            btn.style.background = '#c46a00';
        }, 2000);

    } catch (err) {
        console.error("Failed to save profile:", err);
        alert("Something went wrong. Please try again.");
    }
}

// ─── LOGOUT ───────────────────────────────────────────────────────────────────
function handleLogout(event) {
    event.preventDefault();
    SHModal.open({
        icon: '👋',
        title: 'Log out?',
        msg: 'You\'ll be signed out of your Scenté Haven account.',
        actions: [
            { label: 'Stay logged in', cls: 'sh-secondary' },
            {
                label: 'Log out',
                cls: 'sh-danger',
                fn: function () {
                    const toast = document.getElementById('logoutToast');
                    toast.classList.add('show');
                    localStorage.removeItem('scente_token');
                    setTimeout(() => {
                        window.location.href = '/home/all-products';
                    }, 1500);
                }
            }
        ]
    });
}