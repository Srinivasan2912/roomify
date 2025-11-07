document.addEventListener('DOMContentLoaded', () => {
    const bookingsContainer = document.getElementById('all-bookings-table-container');

    async function fetchAllBookings() {
        try {
            const response = await fetch('/api/admin/bookings/all');
            if (response.status === 401 || response.status === 403) {
                window.location.href = '/login.html';
                return;
            }
            if (!response.ok) throw new Error('Failed to fetch bookings');

            const bookings = await response.json();
            displayAllBookings(bookings);

        } catch (error) {
            bookingsContainer.innerHTML = `<p class="error-message">${error.message}</p>`;
        }
    }

    function displayAllBookings(bookings) {
        if (bookings.length === 0) {
            bookingsContainer.innerHTML = '<p>There are no bookings in the system.</p>';
            return;
        }

        const table = document.createElement('table');
        table.innerHTML = `
            <thead>
                <tr>
                    <th>Booking ID</th>
                    <th>Customer</th>
                    <th>Phone</th>
                    <th>Room No</th>
                    <th>Check-in</th>
                    <th>Check-out</th>
                    <th>Status</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                ${bookings.map(booking => `
                    <tr>
                        <td>${booking.id}</td>
                        <td>${booking.customerInfo.username} (ID: ${booking.customerInfo.customerId})</td>
                        <td>${booking.customerInfo.phoneNo}</td>
                        <td>${booking.room.roomNo}</td>
                        <td>${booking.checkInDate}</td>
                        <td>${booking.checkOutDate}</td>
                        <td>${booking.status}</td>
                        <td>
                            ${booking.status === 'CONFIRMED' ?
                                `<button class="btn btn-danger btn-sm admin-cancel-btn" data-id="${booking.id}">Cancel</button>` :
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
        if (e.target.classList.contains('admin-cancel-btn')) {
            const bookingId = e.target.dataset.id;
            if (confirm('Are you sure you want to cancel this booking? This action cannot be undone.')) {
                try {
                    const response = await fetch(`/api/admin/bookings/cancel/${bookingId}`, {
                        method: 'PATCH'
                    });

                    if (response.ok) {
                        showMessage('Booking cancelled successfully.', 'success');
                        fetchAllBookings(); // Refresh the list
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

    fetchAllBookings();
});