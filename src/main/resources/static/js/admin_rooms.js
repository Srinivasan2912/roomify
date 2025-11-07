document.addEventListener('DOMContentLoaded', () => {
    const roomsContainer = document.getElementById('rooms-table-container');
    const roomForm = document.getElementById('room-form');
    const formTitle = document.getElementById('form-title');
    const cancelEditBtn = document.getElementById('cancel-edit-btn');
    let editingRoomId = null;

    async function fetchAdminRooms() {
        try {
            // We can just use the public API to get all rooms
            const response = await fetch('/api/rooms/all');
            if (response.status === 401 || response.status === 403) {
                window.location.href = '/login.html';
                return;
            }
            if (!response.ok) throw new Error('Failed to fetch rooms');

            const rooms = await response.json();
            displayRoomsTable(rooms);

        } catch (error) {
            roomsContainer.innerHTML = `<p class="error-message">${error.message}</p>`;
        }
    }

    function displayRoomsTable(rooms) {
        if (rooms.length === 0) {
            roomsContainer.innerHTML = '<p>No rooms found. Add one using the form above.</p>';
            return;
        }

        const table = document.createElement('table');
        table.innerHTML = `
            <thead>
                <tr>
                    <th>Room No</th>
                    <th>Type</th>
                    <th>Price/Day</th>
                    <th>Available</th>
                    <th>Photo URL</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                ${rooms.map(room => `
                    <tr>
                        <td>${room.roomNo}</td>
                        <td>${room.roomType}</td>
                        <td>$${room.pricePerDay.toFixed(2)}</td>
                        <td>${room.available ? 'Yes' : 'No'}</td>
                        <td><a href="${room.photoUrl}" target="_blank">View</a></td>
                        <td>
                            <button class="btn btn-secondary btn-sm edit-btn" data-id="${room.id}">Edit</button>
                            <button class="btn btn-danger btn-sm delete-btn" data-id="${room.id}">Delete</button>
                        </td>
                    </tr>
                `).join('')}
            </tbody>
        `;
        roomsContainer.innerHTML = '';
        roomsContainer.appendChild(table);
    }

    // Handle Form Submit (Add/Update)
    roomForm.addEventListener('submit', async (e) => {
        e.preventDefault();

        const formData = new FormData(roomForm);
        const data = Object.fromEntries(formData.entries());

        // Convert 'available' to boolean
        data.available = data.available === 'true';
        data.pricePerDay = parseFloat(data.pricePerDay);

        const url = editingRoomId ? `/api/admin/rooms/${editingRoomId}` : '/api/admin/rooms';
        const method = editingRoomId ? 'PUT' : 'POST';

        try {
            const response = await fetch(url, {
                method: method,
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(data)
            });

            if (response.ok) {
                showMessage(`Room ${editingRoomId ? 'updated' : 'added'} successfully!`, 'success');
                resetForm();
                fetchAdminRooms();
            } else {
                const errorText = await response.text();
                showMessage(`Error: ${errorText}`, 'error');
            }
        } catch (error) {
            showMessage(`Error: ${error.message}`, 'error');
        }
    });

    // Handle Table Actions (Edit/Delete)
    roomsContainer.addEventListener('click', async (e) => {
        const target = e.target;
        const id = target.dataset.id;

        // Edit Button
        if (target.classList.contains('edit-btn')) {
            await populateFormForEdit(id);
        }

        // Delete Button
        if (target.classList.contains('delete-btn')) {
            if (confirm('Are you sure you want to delete this room?')) {
                try {
                    const response = await fetch(`/api/admin/rooms/${id}`, {
                        method: 'DELETE'
                    });

                    if (response.ok) {
                        showMessage('Room deleted successfully.', 'success');
                        fetchAdminRooms();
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

    async function populateFormForEdit(id) {
        try {
            // Fetch the specific room data
            const response = await fetch(`/api/admin/rooms/${id}`); // Needs an admin endpoint
            if (!response.ok) throw new Error('Could not fetch room details');

            const room = await response.json();

            // Populate form
            document.getElementById('roomId').value = room.id;
            document.getElementById('roomNo').value = room.roomNo;
            document.getElementById('roomType').value = room.roomType;
            document.getElementById('pricePerDay').value = room.pricePerDay;
            document.getElementById('photoUrl').value = room.photoUrl;
            document.getElementById('available').value = room.available.toString();

            // Update UI
            formTitle.textContent = `Edit Room ${room.roomNo}`;
            editingRoomId = room.id;
            cancelEditBtn.style.display = 'inline-block';
            window.scrollTo(0, 0); // Scroll to top

        } catch (error) {
            showMessage(`Error: ${error.message}`, 'error');
        }
    }

    function resetForm() {
        roomForm.reset();
        formTitle.textContent = 'Add New Room';
        editingRoomId = null;
        document.getElementById('roomId').value = '';
        cancelEditBtn.style.display = 'none';
    }

    cancelEditBtn.addEventListener('click', resetForm);

    fetchAdminRooms();
});