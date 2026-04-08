let currentUser = null;

// Routing & Init
document.addEventListener('DOMContentLoaded', () => {
    checkAuth();
    setupForms();
});

function checkAuth() {
    const userStr = localStorage.getItem('user');
    if (userStr) {
        currentUser = JSON.parse(userStr);
        if(currentUser.role === 'ADMIN') {
            navigate('admin');
        } else {
            navigate('events');
        }
    } else {
        navigate('login');
    }
    updateNav();
}

function updateNav() {
    const nav = document.getElementById('navLinks');
    if (!currentUser) {
        nav.innerHTML = `
            <a onclick="navigate('events')">Browse Events</a>
            <a onclick="navigate('login')">Login</a>
            <a onclick="navigate('register')">Register</a>
        `;
    } else if (currentUser.role === 'ADMIN') {
        nav.innerHTML = `
            <span style="color:var(--primary); margin-right:1rem;">Hi, Admin</span>
            <a onclick="navigate('admin')">Dashboard</a>
            <a onclick="logout()">Logout</a>
        `;
    } else {
        nav.innerHTML = `
            <span style="color:var(--primary); margin-right:1rem;">Hi, ${currentUser.name}</span>
            <a onclick="navigate('events')">Events</a>
            <a onclick="navigate('bookings')">My Bookings</a>
            <a onclick="logout()">Logout</a>
        `;
    }
}

function navigate(viewId) {
    document.querySelectorAll('.view').forEach(v => v.classList.remove('active'));
    document.getElementById(`view-${viewId}`).classList.add('active');
    
    if (viewId === 'events') loadEvents();
    if (viewId === 'bookings') loadBookings();
    if (viewId === 'admin') loadAdminEvents();
}

// Toast Notification
function showToast(msg, isError = false) {
    const toast = document.getElementById('toast');
    toast.textContent = msg;
    if(isError) toast.classList.add('error'); else toast.classList.remove('error');
    toast.classList.add('show');
    setTimeout(() => toast.classList.remove('show'), 3000);
}

// Forms Auth Setup
function setupForms() {
    document.getElementById('loginForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const email = document.getElementById('loginEmail').value;
        const password = document.getElementById('loginPassword').value;
        try {
            const res = await fetch('/api/auth/login', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({email, password})
            });
            if (!res.ok) throw new Error(await res.text());
            const user = await res.json();
            localStorage.setItem('user', JSON.stringify(user));
            currentUser = user;
            showToast('Login successful!');
            e.target.reset();
            checkAuth();
        } catch (err) {
            showToast(err.message, true);
        }
    });

    document.getElementById('registerForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const name = document.getElementById('regName').value;
        const email = document.getElementById('regEmail').value;
        const password = document.getElementById('regPassword').value;
        try {
            const res = await fetch('/api/auth/register', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({name, email, password})
            });
            if (!res.ok) throw new Error(await res.text());
            showToast('Registration successful! Please login.');
            e.target.reset();
            navigate('login');
        } catch (err) {
            showToast(err.message, true);
        }
    });
}

function logout() {
    localStorage.removeItem('user');
    currentUser = null;
    showToast('Logged out');
    checkAuth();
}

// Events
async function loadEvents(query = '') {
    const role = currentUser ? currentUser.role : '';
    let url = `/api/events?role=${role}`;
    if (query) url = `/api/events/search?q=${encodeURIComponent(query)}`;
    
    try {
        const res = await fetch(url);
        const events = await res.json();
        const grid = document.getElementById('eventsGrid');
        grid.innerHTML = '';
        if(events.length === 0) grid.innerHTML = '<p>No events available right now.</p>';
        events.forEach(e => {
            const available = e.totalSeats - e.bookedSeats;
            const card = document.createElement('div');
            card.className = 'event-card glass';
            card.innerHTML = `
                <span class="badge">${e.category}</span>
                <h3>${e.name}</h3>
                <p>📍 ${e.venue}</p>
                <p>📅 ${new Date(e.eventDate).toLocaleString()}</p>
                <p>🪑 Available: ${available} / ${e.totalSeats}</p>
                <div class="price">Rs. ${e.ticketPrice}</div>
                ${currentUser && currentUser.role === 'USER' ? 
                  `<button onclick="bookEvent(${e.id}, ${e.ticketPrice})">Book Ticket</button>` : 
                  !currentUser ? `<button onclick="navigate('login')">Login to Book</button>` : ''}
            `;
            grid.appendChild(card);
        });
    } catch (e) {
        showToast('Failed to load events', true);
    }
}

function searchEvents() {
    const q = document.getElementById('searchEvents').value;
    loadEvents(q);
}

// Bookings
async function bookEvent(eventId, price) {
    const tickets = prompt(`How many tickets? (Rs. ${price} each)`);
    if(!tickets || tickets <= 0) return;
    
    try {
        const res = await fetch('/api/bookings', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({userId: currentUser.id, eventId: eventId, tickets: parseInt(tickets)})
        });
        if (!res.ok) throw new Error(await res.text());
        showToast('Booking successful!');
        loadEvents();
    } catch (err) {
        showToast(err.message, true);
    }
}

async function loadBookings() {
    if (!currentUser) return;
    try {
        const res = await fetch(`/api/bookings/user/${currentUser.id}`);
        const bookings = await res.json();
        const tbody = document.getElementById('bookingsTableBody');
        tbody.innerHTML = '';
        bookings.forEach(b => {
            const isConfirmed = b.status === 'CONFIRMED';
            tbody.innerHTML += `
                <tr>
                    <td>${b.id}</td>
                    <td>${b.eventName}</td>
                    <td>${b.numberOfTickets}</td>
                    <td>${b.totalAmount}</td>
                    <td><span style="color: ${isConfirmed ? '#10b981' : '#ef4444'}">${b.status}</span></td>
                    <td>
                        ${isConfirmed ? `<button class="small danger" onclick="cancelBooking(${b.id})">Cancel</button>` : '-'}
                    </td>
                </tr>
            `;
        });
    } catch (e) {
         showToast('Failed to load bookings', true);
    }
}

async function cancelBooking(id) {
    if(!confirm('Are you sure you want to cancel this booking?')) return;
    try {
        const isAdm = currentUser.role === 'ADMIN';
        const res = await fetch(`/api/bookings/${id}?userId=${currentUser.id}&isAdmin=${isAdm}`, { method: 'DELETE' });
        if (!res.ok) throw new Error(await res.text());
        showToast('Booking cancelled');
        if(isAdm) loadAdminBookings(); else loadBookings();
    } catch(err) {
        showToast(err.message, true);
    }
}

// Admin Methods
async function loadAdminEvents() {
    const content = document.getElementById('adminContent');
    content.innerHTML = `
        <div style="display:flex; justify-content:space-between; margin-bottom:1rem;">
            <h3>Manage Events</h3>
            <button class="small" style="width:auto" onclick="showAddEventForm()">+ Add Event</button>
        </div>
        <div id="adminEventsList"></div>
    `;
    
    try {
        const res = await fetch('/api/events?role=ADMIN');
        const events = await res.json();
        let html = `<table><tr><th>ID</th><th>Name</th><th>Date</th><th>Price</th><th>Seats</th><th>Action</th></tr>`;
        events.forEach(e => {
            html += `<tr>
                <td>${e.id}</td>
                <td>${e.name}</td>
                <td>${new Date(e.eventDate).toLocaleString()}</td>
                <td>Rs. ${e.ticketPrice}</td>
                <td>${e.bookedSeats}/${e.totalSeats}</td>
                <td><button class="small danger" onclick="deleteEvent(${e.id})">Delete</button></td>
            </tr>`;
        });
        html += `</table>`;
        document.getElementById('adminEventsList').innerHTML = html;
    } catch (e) { }
}

function showAddEventForm() {
    const content = document.getElementById('adminContent');
    content.innerHTML = `
        <h3>Add New Event</h3>
        <form id="addEventForm" style="max-width:500px; margin-top:1rem;">
            <div class="input-group"><label>Event Name</label><input type="text" id="aeName" required></div>
            <div class="input-group"><label>Description</label><input type="text" id="aeDesc"></div>
            <div class="input-group"><label>Venue</label><input type="text" id="aeVenue" required></div>
            <div class="input-group"><label>Date & Time (YYYY-MM-DDTHH:mm)</label><input type="datetime-local" id="aeDate" required></div>
            <div class="input-group"><label>Ticket Price</label><input type="number" step="0.01" id="aePrice" required></div>
            <div class="input-group"><label>Total Seats</label><input type="number" id="aeSeats" required></div>
            <div class="input-group"><label>Category</label><input type="text" id="aeCat" required placeholder="MUSIC, SPORTS..."></div>
            <button type="submit">Create Event</button>
        </form>
    `;
    document.getElementById('addEventForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            name: document.getElementById('aeName').value,
            description: document.getElementById('aeDesc').value,
            venue: document.getElementById('aeVenue').value,
            eventDate: document.getElementById('aeDate').value,
            ticketPrice: parseFloat(document.getElementById('aePrice').value),
            totalSeats: parseInt(document.getElementById('aeSeats').value),
            category: document.getElementById('aeCat').value
        };
        try {
            const res = await fetch('/api/events', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify(payload)
            });
            if(!res.ok) throw new Error(await res.text());
            showToast('Event created successfully');
            loadAdminEvents();
        } catch(err) {
            showToast(err.message, true);
        }
    });
}

async function deleteEvent(id) {
    if(!confirm('Delete this event?')) return;
    try {
        const res = await fetch(`/api/events/${id}`, { method: 'DELETE' });
        if(!res.ok) throw new Error(await res.text());
        showToast('Event deleted');
        loadAdminEvents();
    } catch(err) {
        showToast(err.message, true);
    }
}

async function loadAdminBookings() {
    const content = document.getElementById('adminContent');
    try {
        const res = await fetch('/api/admin/bookings');
        const list = await res.json();
        let html = `<h3>All Bookings</h3><table class="mt-4"><tr><th>ID</th><th>User</th><th>Event</th><th>Status</th><th>Action</th></tr>`;
        list.forEach(b => {
            html += `<tr>
                <td>${b.id}</td>
                <td>${b.userName}</td>
                <td>${b.eventName}</td>
                <td>${b.status}</td>
                <td>${b.status === 'CONFIRMED' ? `<button class="small danger" onclick="cancelBooking(${b.id})">Cancel</button>` : '-'}</td>
            </tr>`;
        });
        html += `</table>`;
        content.innerHTML = html;
    } catch(e) {}
}

async function loadAdminRevenue() {
    const content = document.getElementById('adminContent');
    try {
        const res = await fetch('/api/admin/revenue');
        const list = await res.json();
        let totalRev = 0;
        let html = `<h3>Revenue Report</h3><table class="mt-4"><tr><th>Event</th><th>Booked/Total</th><th>Revenue</th></tr>`;
        list.forEach(r => {
            totalRev += r.revenue;
            html += `<tr>
                <td>${r.eventName}</td>
                <td>${r.booked}/${r.total}</td>
                <td>Rs. ${r.revenue}</td>
            </tr>`;
        });
        html += `<tr><td colspan="2" style="text-align:right"><strong>Total Revenue:</strong></td><td><strong>Rs. ${totalRev}</strong></td></tr></table>`;
        content.innerHTML = html;
    } catch(e) {}
}
