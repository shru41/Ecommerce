import React from 'react'
import { useSelector } from 'react-redux'
import './Profile.css'

const Profile = () => {
  const { user } = useSelector((state) => state.auth)

  if (!user) {
    return (
      <div className="container">
        <div className="empty-state">
          <h3>User not found</h3>
        </div>
      </div>
    )
  }

  return (
    <div className="container">
      <h1>Profile</h1>
      <div className="profile-card">
        <h2>User Information</h2>
        <div className="profile-info">
          <div className="info-item">
            <label>Username:</label>
            <span>{user.username}</span>
          </div>
          <div className="info-item">
            <label>Email:</label>
            <span>{user.email}</span>
          </div>
          <div className="info-item">
            <label>First Name:</label>
            <span>{user.firstName || 'N/A'}</span>
          </div>
          <div className="info-item">
            <label>Last Name:</label>
            <span>{user.lastName || 'N/A'}</span>
          </div>
          <div className="info-item">
            <label>Roles:</label>
            <span>{user.roles?.join(', ') || 'USER'}</span>
          </div>
        </div>
      </div>
    </div>
  )
}

export default Profile
