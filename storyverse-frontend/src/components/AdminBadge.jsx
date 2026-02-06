import React from 'react';
import { Shield } from 'lucide-react';

const AdminBadge = ({ className = '' }) => {
  return (
    <span 
      className={`inline-flex items-center gap-1 px-2 py-0.5 bg-purple-100 dark:bg-purple-900 text-purple-800 dark:text-purple-200 text-xs font-semibold rounded ${className}`}
      title="Administrator"
    >
      <Shield className="h-3 w-3" />
      ADMIN
    </span>
  );
};

export default AdminBadge;
