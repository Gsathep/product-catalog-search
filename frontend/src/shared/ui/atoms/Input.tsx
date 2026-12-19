import React from 'react';

type InputProps = React.InputHTMLAttributes<HTMLInputElement>;

export function Input({ className = '', ...rest }: InputProps) {
  return (
    <input
      className={`form-control catalog-control ${className}`.trim()}
      {...rest}
    />
  );
}
