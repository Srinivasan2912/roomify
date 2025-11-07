document.addEventListener('DOMContentLoaded', () => {
    const bookingsContainer = document.getElementById('bookings-table-container');

    async function fetchMyBookings() {
        try {
            const response = await fetch('/api/bookings/my-bookings');
            if (response.status === 401 || response.status === 403) {
                window.location.href = '/login.html';
                return;
            }
            if (!response.ok) throw new Error('Failed to fetch bookings');

            const bookings = await response.json();
            displayBookings(bookings);

        } catch (error) {
            bookingsContainer.innerHTML = `<p class="error-message">${error.message}</p>`;
        }
    }

    function displayBookings(bookings) {
        if (bookings.length === 0) {
            bookingsContainer.innerHTML = '<p>You have no bookings.</p>';
            return;
        }

        const table = document.createElement('table');
        table.innerHTML = `
            <thead>
                <tr>
                    <th>Booking ID</th>
                    <th>Room No</th>
                    <th>Check-in</th>
                    <th>Check-out</th>
                    <th>Total Price</th>
                    <th>Status</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                ${bookings.map(booking => `
                    <tr>
                        <td>${booking.id}</td>
                        <td>${booking.room.roomNo}</td>
                        <td>${booking.checkInDate}</td>
                        <td>${booking.checkOutDate}</td>
                        <td>$${booking.totalPrice.toFixed(2)}</td>
                        <td>${booking.status}</td>
                        <td>
                            ${booking.status === 'CONFIRMED' ?
                                `<button class="btn btn-danger btn-sm cancel-btn" data-id="${booking.id}">Cancel</button>` :
                                'N/A'}
                        </td>
                    </tr>
                `).join('')}
            </tbody>
        `;
        bookingsContainer.innerHTML = '';
        bookingsContainer.appendChild(table);
    }

    bookingsContainer.addEventListener('click', async (e) => {
        if (e.target.classList.contains('cancel-btn')) {
            const bookingId = e.target.dataset.id;
            if (confirm('Are you sure you want to cancel this booking?')) {
                try {
                    const response = await fetch(`/api/bookings/cancel/${bookingId}`, {
                        method: 'PATCH'
                    });

                    if (response.ok) {
                        showMessage('Booking cancelled successfully.', 'success');
                        fetchMyBookings(); // Refresh the list
                    } else {
                        const errorText = await response.text();
                        showMessage(`Error: ${errorText}`, 'error');
                    }
                } catch (error) {
                    showMessage(`Error: ${error.message}`, 'error');
                }
            }
        }
    });

    fetchMyBookings();
});