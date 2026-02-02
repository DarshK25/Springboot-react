import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { taskAPI } from '../services/api';
import '../styles/Dashboard.css';

const Dashboard = () => {
    const [tasks, setTasks] = useState([]);
    const [showModal, setShowModal] = useState(false);
    const [editingTask, setEditingTask] = useState(null);
    const [formData, setFormData] = useState({
        title: '',
        description: '',
        status: 'PENDING',
        priority: 'MEDIUM'
    });
    const [message, setMessage] = useState({ type: '', text: '' });
    const [loading, setLoading] = useState(false);

    const { user, logout } = useAuth();
    const navigate = useNavigate();

    useEffect(() => {
        fetchTasks();
    }, []);

    const fetchTasks = async () => {
        try {
            const response = await taskAPI.getAllTasks();
            setTasks(response.data.data);
        } catch (error) {
            showMessage('error', 'Failed to fetch tasks');
        }
    };

    const showMessage = (type, text) => {
        setMessage({ type, text });
        setTimeout(() => setMessage({ type: '', text: '' }), 3000);
    };

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    const openModal = (task = null) => {
        if (task) {
            setEditingTask(task);
            setFormData({
                title: task.title,
                description: task.description,
                status: task.status,
                priority: task.priority
            });
        } else {
            setEditingTask(null);
            setFormData({ title: '', description: '', status: 'PENDING', priority: 'MEDIUM' });
        }
        setShowModal(true);
    };

    const closeModal = () => {
        setShowModal(false);
        setEditingTask(null);
        setFormData({ title: '', description: '', status: 'PENDING', priority: 'MEDIUM' });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);

        try {
            if (editingTask) {
                await taskAPI.updateTask(editingTask.id, formData);
                showMessage('success', 'Task updated successfully');
            } else {
                await taskAPI.createTask(formData);
                showMessage('success', 'Task created successfully');
            }
            fetchTasks();
            closeModal();
        } catch (error) {
            showMessage('error', error.response?.data?.message || 'Operation failed');
        } finally {
            setLoading(false);
        }
    };

    const handleDelete = async (id) => {
        if (!window.confirm('Are you sure you want to delete this task?')) return;

        try {
            await taskAPI.deleteTask(id);
            showMessage('success', 'Task deleted successfully');
            fetchTasks();
        } catch (error) {
            showMessage('error', 'Failed to delete task');
        }
    };

    const getStatusColor = (status) => {
        const colors = {
            PENDING: '#fbbf24',
            IN_PROGRESS: '#3b82f6',
            COMPLETED: '#10b981'
        };
        return colors[status] || '#6b7280';
    };

    const getPriorityColor = (priority) => {
        const colors = {
            LOW: '#10b981',
            MEDIUM: '#f59e0b',
            HIGH: '#ef4444'
        };
        return colors[priority] || '#6b7280';
    };

    return (
        <div className="dashboard-container">
            <nav className="navbar">
                <div className="nav-content">
                    <h2>Task Manager</h2>
                    <div className="nav-right">
                        {user?.roles?.includes('ROLE_ADMIN') && (
                            <button onClick={() => navigate('/admin')} className="btn-admin">Admin Panel</button>
                        )}
                        <span className="user-name">Welcome, {user?.name}</span>
                        <button onClick={handleLogout} className="btn-logout">Logout</button>
                    </div>
                </div>
            </nav>

            <div className="dashboard-content">
                {message.text && (
                    <div className={`message ${message.type}`}>{message.text}</div>
                )}

                <div className="header-section">
                    <h1>My Tasks</h1>
                    <button onClick={() => openModal()} className="btn-primary">
                        + Create Task
                    </button>
                </div>

                <div className="tasks-grid">
                    {tasks.length === 0 ? (
                        <div className="empty-state">
                            <p>No tasks yet. Create your first task!</p>
                        </div>
                    ) : (
                        tasks.map((task) => (
                            <div key={task.id} className="task-card">
                                <div className="task-header">
                                    <h3>{task.title}</h3>
                                    <div className="task-actions">
                                        <button onClick={() => openModal(task)} className="btn-edit">Edit</button>
                                        <button onClick={() => handleDelete(task.id)} className="btn-delete">Delete</button>
                                    </div>
                                </div>
                                <p className="task-description">{task.description}</p>
                                <div className="task-footer">
                                    <span
                                        className="badge"
                                        style={{ backgroundColor: getStatusColor(task.status) }}
                                    >
                                        {task.status.replace('_', ' ')}
                                    </span>
                                    <span
                                        className="badge"
                                        style={{ backgroundColor: getPriorityColor(task.priority) }}
                                    >
                                        {task.priority}
                                    </span>
                                </div>
                                <div className="task-meta">
                                    Created: {new Date(task.createdAt).toLocaleDateString()}
                                </div>
                            </div>
                        ))
                    )}
                </div>
            </div>

            {showModal && (
                <div className="modal-overlay" onClick={closeModal}>
                    <div className="modal-content" onClick={(e) => e.stopPropagation()}>
                        <h2>{editingTask ? 'Edit Task' : 'Create New Task'}</h2>
                        <form onSubmit={handleSubmit}>
                            <div className="form-group">
                                <label>Title *</label>
                                <input
                                    type="text"
                                    value={formData.title}
                                    onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                                    required
                                    minLength="3"
                                    maxLength="100"
                                />
                            </div>

                            <div className="form-group">
                                <label>Description *</label>
                                <textarea
                                    value={formData.description}
                                    onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                                    required
                                    minLength="10"
                                    maxLength="500"
                                    rows="4"
                                />
                            </div>

                            <div className="form-row">
                                <div className="form-group">
                                    <label>Status</label>
                                    <select
                                        value={formData.status}
                                        onChange={(e) => setFormData({ ...formData, status: e.target.value })}
                                    >
                                        <option value="PENDING">Pending</option>
                                        <option value="IN_PROGRESS">In Progress</option>
                                        <option value="COMPLETED">Completed</option>
                                    </select>
                                </div>

                                <div className="form-group">
                                    <label>Priority</label>
                                    <select
                                        value={formData.priority}
                                        onChange={(e) => setFormData({ ...formData, priority: e.target.value })}
                                    >
                                        <option value="LOW">Low</option>
                                        <option value="MEDIUM">Medium</option>
                                        <option value="HIGH">High</option>
                                    </select>
                                </div>
                            </div>

                            <div className="modal-actions">
                                <button type="button" onClick={closeModal} className="btn-secondary">
                                    Cancel
                                </button>
                                <button type="submit" className="btn-primary" disabled={loading}>
                                    {loading ? 'Saving...' : (editingTask ? 'Update' : 'Create')}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
};

export default Dashboard;
