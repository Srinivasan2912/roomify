document.addEventListener('DOMContentLoaded', () => {
    const roomGrid = document.getElementById('room-grid');
    const modal = document.getElementById('booking-modal');
    const closeBtn = document.querySelector('.modal .close-btn');
    const bookingForm = document.getElementById('booking-form');
    const modalRoomName = document.getElementById('modal-room-name');
    const modalRoomId = document.getElementById('modal-room-id');

    // Set min date for date pickers to today
    const today = new Date().toISOString().split('T')[0];
    document.getElementById('checkInDate').setAttribute('min', today);
    document.getElementById('checkOutDate').setAttribute('min', today);

    // Fetch and display all rooms
    async function fetchRooms() {
        try {
            const response = await fetch('/api/rooms/all');
            if (!response.ok) throw new Error('Failed to fetch rooms');
            
            const rooms = await response.json();
            displayRooms(rooms);

        } catch (error) {
            roomGrid.innerHTML = `<p class="error-message">${error.message}</p>`;
        }
    }

    function displayRooms(rooms) {
        if (rooms.length === 0) {
            roomGrid.innerHTML = '<p>No rooms available at the moment.</p>';
            return;
        }

        roomGrid.innerHTML = ''; // Clear loading message
        rooms.forEach(room => {
            const card = document.createElement('div');
            card.className = 'room-card';
            card.innerHTML = `
                <img src="${room.photoUrl}" alt="${room.roomType} Room" 
                     onerror="this.onerror=null;this.src='https://placehold.co/600x400/ccc/333?text=Image+Not+Found';">
                <div class="room-card-content">
                    <h3>Room ${room.roomNo}</h3>
                    <div class="room-type">${room.roomType}</div>
                    <p class="room-price">$${room.pricePerDay.toFixed(2)} <span>/ day</span></p>
                    <button class="btn btn-primary book-btn" data-id="${room.id}" data-name="Room ${room.roomNo}" ${!room.available ? 'disabled' : ''}>
                        ${room.available ? 'Book Now' : 'Unavailable'}
                    </button>
                </div>
            `;
            roomGrid.appendChild(card);
        });
    }

    // Event delegation for book buttons
    roomGrid.addEventListener('click', (e) => {
        if (e.target.classList.contains('book-btn')) {
            const roomId = e.target.dataset.id;
            const roomName = e.target.dataset.name;
            openBookingModal(roomId, roomName);
        }
    });

    function openBookingModal(id, name) {
        // Check if user is logged in
        // A simple check: if the 'user-links' (logout, dashboard) is hidden, user is not logged in.
        const userLinks = document.getElementById('user-links');
        if (window.getComputedStyle(userLinks).display === 'none') {
            showMessage('Please login to book a room.', 'error');
            setTimeout(() => {
                window.location.href = '/login.html';
            }, 1500);
            return;
        }

        modalRoomName.textContent = name;
        modalRoomId.value = id;
        modal.style.display = 'block';
    }

    // Close modal
    closeBtn.onclick = () => {
        modal.style.display = 'none';
    };
    window.onclick = (event) => {
        if (event.target == modal) {
            modal.style.display = 'none';
        }
    };

    // Handle booking form submission
    bookingForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const formData = new FormData(bookingForm);
        const data = {
            roomId: parseInt(formData.get('roomId')),
            checkInDate: formData.get('checkInDate'),
            checkOutDate: formData.get('checkOutDate'),
            adultCount: parseInt(formData.get('adultCount')),
            childCount: parseInt(formData.get('childCount'))
        };

        try {
            const response = await fetch('/api/bookings/book', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(data)
            });

            if (response.ok) {
                showMessage('Booking successful!', 'success');
                modal.style.display = 'none';
                bookingForm.reset();
                fetchRooms(); // Refresh room list to show "Unavailable"
                setTimeout(() => {
                    window.location.href = '/customer_dashboard.html';
                }, 1500);
            } else {
                const errorText = await response.text();
                showMessage(`Booking failed: ${errorText}`, 'error');
            }
        } catch (error) {
            showMessage(`An error occurred: ${error.message}`, 'error');
        }
    });

    fetchRooms();
});