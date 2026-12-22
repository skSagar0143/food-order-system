import React from 'react';
import { Navigate } from 'react-router-dom';
import { getStoredUser } from '../../services/authService';

const SuperAdminGuard: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const user = getStoredUser();
  if (!user) return <Navigate to="/login" replace />;
  if (!user.roles.includes('ROLE_ADMIN')) return <Navigate to="/app" replace />;
  return <>{children}</>;
};
export default SuperAdminGuard;
