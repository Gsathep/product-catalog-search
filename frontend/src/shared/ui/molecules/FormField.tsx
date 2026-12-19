import React from 'react';

interface FormFieldProps {
  htmlFor: string;
  label: string;
  children: React.ReactNode;
}

export function FormField({ htmlFor, label, children }: FormFieldProps) {
  return (
    <div>
      <label htmlFor={htmlFor} className="form-label catalog-label">
        {label}
      </label>
      {children}
    </div>
  );
}
