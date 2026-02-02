import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { adminAPI } from '../services/api';
import '../styles/AdminDashboard.css';

const AdminDashboard = () => {
    const [users, setUsers] = useState([]);
    const [stats, setStats] = useState({ totalUsers: 0, totalTasks: 0 });
    const [loading, setLoading] = useState(true);
    const [message, setMessage] = useState({ type: '', text: '' });

    const { user, logout, isAdmin } = useAuth();
    const navigate = useNavigate();

    useEffect(() => {
        if (!isAdmin()) {
            navigate('/dashboard');
            return;
        }
        fetchData();
    }, []);

    const fetchData = async () => {
        setLoading(true);
        try {
            const [usersRes, statsRes] = await Promise.all([
                adminAPI.getAllUsers(),
                adminAPI.getStats()
            ]);
            setUsers(usersRes.data.data);
            setStats(statsRes.data.data);
        } catch (error) {
            showMessage('error', 'Failed to fetch admin data');
        } finally {
            setLoading(false);
        }
    };

    const showMessage = (type, text) => {
        setMessage({ type, text });
        setTimeout(() => setMessage({ type: '', text: '' }), 3000);
    };

    const handleRoleUpdate = async (userId, currentRoles) => {
        const isCurrentlyAdmin = currentRoles.includes('ROLE_ADMIN');
        const newRole = isCurrentlyAdmin ? 'USER' : 'ADMIN';

        if (!window.confirm(`Are you sure you want to change this user's role to ${newRole}?`)) return;

        try {
            await adminAPI.updateUserRole(userId, newRole);
            showMessage('success', 'User role updated successfully');
            fetchData();
        } catch (error) {
            showMessage('error', 'Failed to update user role');
        }
    };

    if (loading) return <div className="admin-loading">Loading Management Console...</div>;

    return (
        <div className="admin-container">
            <nav className="navbar">
                <div className="nav-content">
                    <h2>Admin Console</h2>
                    <div className="nav-right">
                        <button onClick={() => navigate('/dashboard')} className="btn-nav">Dashboard</button>
                        <button onClick={() => { logout(); navigate('/login'); }} className="btn-logout">Logout</button>
                    </div>
                </div>
            </nav>

            <div className="admin-content">
                {message.text && (
                    <div className={`message ${message.type}`}>{message.text}</div>
                )}

                <div className="stats-grid">
                    <div className="stat-card">
                        <h3>Total Users</h3>
                        <p className="stat-value">{stats.totalUsers}</p>
                    </div>
                    <div className="stat-card">
                        <h3>Total Tasks</h3>
                        <p className="stat-value">{stats.totalTasks}</p>
                    </div>
                    <div className="stat-card">
                        <h3>System Status</h3>
                        <p className="stat-value status-up">ACTIVE</p>
                    </div>
                </div>

                <div className="users-section">
                    <h1>User Management</h1>
                    <div className="table-container">
                        <table className="users-table">
                            <thead>
                                <tr>
                                    <th>Name</th>
                                    <th>Email</th>
                                    <th>Roles</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                {users.map(u => (
                                    <tr key={u.id}>
                                        <td>{u.name}</td>
                                        <td>{u.email}</td>
                                        <td>
                                            {u.roles.map(r => (
                                                <span key={r} className={`role-badge ${r.toLowerCase()}`}>
                                                    {r.replace('ROLE_', '')}
                                                </span>
                                            ))}
                                        </td>
                                        <td>
                                            <span className={`status-indicator ${u.active ? 'active' : 'inactive'}`}>
                                                {u.active ? 'Active' : 'Inactive'}
                                            </span>
                                        </td>
                                        <td>
                                            <button
                                                onClick={() => handleRoleUpdate(u.id, u.roles)}
                                                className="btn-action"
                                                disabled={u.email === user.email}
                                            >
                                                Toggle Admin
                                            </button>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default AdminDashboard;
