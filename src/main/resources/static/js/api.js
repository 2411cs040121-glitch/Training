// API Configuration
const API_BASE = '/api';

const API = {
    // Helper to get token
    getToken() {
        return localStorage.getItem('blood_bank_token');
    },

    // Helper for headers
    getHeaders() {
        const token = this.getToken();
        const headers = {
            'Content-Type': 'application/json'
        };
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }
        return headers;
    },

    // Authentication API
    async login(email, password) {
        const response = await fetch(`${API_BASE}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });
        if (!response.ok) {
            const err = await response.text();
            throw new Error(err || 'Login failed');
        }
        return response.json();
    },

    async register(userData) {
        const response = await fetch(`${API_BASE}/auth/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(userData)
        });
        if (!response.ok) {
            const err = await response.text();
            throw new Error(err || 'Registration failed');
        }
        return response.json();
    },

    async logout() {
        const headers = this.getHeaders();
        try {
            await fetch(`${API_BASE}/auth/logout`, {
                method: 'POST',
                headers
            });
        } catch (e) {
            console.error('Logout request failed', e);
        }
        localStorage.removeItem('blood_bank_token');
        localStorage.removeItem('blood_bank_user');
    },

    async getMe() {
        const response = await fetch(`${API_BASE}/auth/me`, {
            headers: this.getHeaders()
        });
        if (!response.ok) throw new Error('Session expired');
        return response.json();
    },

    // Donor API
    async getDonorProfile() {
        const response = await fetch(`${API_BASE}/donor/profile`, {
            headers: this.getHeaders()
        });
        if (!response.ok) throw new Error('Failed to load profile');
        return response.json();
    },

    async updateDonorProfile(profileData) {
        const response = await fetch(`${API_BASE}/donor/profile`, {
            method: 'PUT',
            headers: this.getHeaders(),
            body: JSON.stringify(profileData)
        });
        if (!response.ok) throw new Error('Failed to update profile');
        return response.json();
    },

    async logDonation(units, donationDate, clinicName) {
        const response = await fetch(`${API_BASE}/donor/donate`, {
            method: 'POST',
            headers: this.getHeaders(),
            body: JSON.stringify({ units, donationDate, clinicName })
        });
        if (!response.ok) throw new Error('Failed to submit donation');
        return response.json();
    },

    async getDonationHistory() {
        const response = await fetch(`${API_BASE}/donor/history`, {
            headers: this.getHeaders()
        });
        if (!response.ok) throw new Error('Failed to load history');
        return response.json();
    },

    // Hospital API
    async searchDonors(bloodGroup, location = '') {
        const response = await fetch(`${API_BASE}/hospital/donors?bloodGroup=${encodeURIComponent(bloodGroup)}&location=${encodeURIComponent(location)}`, {
            headers: this.getHeaders()
        });
        if (!response.ok) throw new Error('Failed to search donors');
        return response.json();
    },

    async requestBlood(bloodGroup, units, urgency, remarks = '') {
        const response = await fetch(`${API_BASE}/hospital/request`, {
            method: 'POST',
            headers: this.getHeaders(),
            body: JSON.stringify({ bloodGroup, units, urgency, remarks })
        });
        if (!response.ok) {
            const err = await response.text();
            throw new Error(err || 'Failed to place request');
        }
        return response.json();
    },

    async getHospitalRequests() {
        const response = await fetch(`${API_BASE}/hospital/requests`, {
            headers: this.getHeaders()
        });
        if (!response.ok) throw new Error('Failed to load requests');
        return response.json();
    },

    // Admin API
    async getAdminRequests() {
        const response = await fetch(`${API_BASE}/admin/requests`, {
            headers: this.getHeaders()
        });
        if (!response.ok) throw new Error('Failed to load requests');
        return response.json();
    },

    async updateRequestStatus(id, status, remarks = '') {
        const response = await fetch(`${API_BASE}/admin/requests/${id}`, {
            method: 'PUT',
            headers: this.getHeaders(),
            body: JSON.stringify({ status, remarks })
        });
        if (!response.ok) {
            const err = await response.text();
            throw new Error(err || 'Failed to update request');
        }
        return response.json();
    },

    async getAdminDonations() {
        const response = await fetch(`${API_BASE}/admin/donations`, {
            headers: this.getHeaders()
        });
        if (!response.ok) throw new Error('Failed to load donations');
        return response.json();
    },

    async updateDonationStatus(id, status) {
        const response = await fetch(`${API_BASE}/admin/donations/${id}`, {
            method: 'PUT',
            headers: this.getHeaders(),
            body: JSON.stringify({ status })
        });
        if (!response.ok) throw new Error('Failed to update donation status');
        return response.json();
    },

    async getAllUsers() {
        const response = await fetch(`${API_BASE}/admin/users`, {
            headers: this.getHeaders()
        });
        if (!response.ok) throw new Error('Failed to load users');
        return response.json();
    },

    async deleteUser(id) {
        const response = await fetch(`${API_BASE}/admin/users/${id}`, {
            method: 'DELETE',
            headers: this.getHeaders()
        });
        if (!response.ok) throw new Error('Failed to delete user');
        return response;
    },

    async getInventory() {
        const response = await fetch(`${API_BASE}/admin/inventory`, {
            headers: this.getHeaders()
        });
        if (!response.ok) throw new Error('Failed to load inventory');
        return response.json();
    },

    async adjustInventory(bloodGroup, units) {
        const response = await fetch(`${API_BASE}/admin/inventory/update`, {
            method: 'PUT',
            headers: this.getHeaders(),
            body: JSON.stringify({ bloodGroup, units })
        });
        if (!response.ok) {
            const err = await response.text();
            throw new Error(err || 'Failed to update inventory');
        }
        return response.json();
    },

    async getReports() {
        const response = await fetch(`${API_BASE}/admin/reports`, {
            headers: this.getHeaders()
        });
        if (!response.ok) throw new Error('Failed to load reports');
        return response.json();
    }
};
