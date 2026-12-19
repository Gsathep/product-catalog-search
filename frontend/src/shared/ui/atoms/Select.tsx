import React from 'react';

type SelectProps = React.SelectHTMLAttributes<HTMLSelectElement>;

export function Select({ className = '', children, ...rest }: SelectProps) {
  return (
    <select
      className={`form-select catalog-control ${className}`.trim()}
      {...rest}
    >
      {children}
    </select>
  );
}
