import type { ReactNode } from 'react';
import { Navigate } from 'react-router-dom';
import { getAuthRole, isTokenValid } from '../utils/jwt';

export default function AdminRoute({ children }: { children: ReactNode }) {
  const role = getAuthRole();

  if (!isTokenValid()) return <Navigate to="/login" replace />;
  if (role !== 'ADMIN') return <Navigate to="/dashboard" replace />;

  return children;
}
