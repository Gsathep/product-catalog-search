import React from 'react';

export type ButtonVariant = 'neutral' | 'pagination' | 'danger-outline';

interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: ButtonVariant;
  size?: 'sm' | 'md';
}

const VARIANT_CLASSES: Record<ButtonVariant, string> = {
  neutral: 'catalog-reset-btn',
  pagination: 'catalog-page-btn',
  'danger-outline': 'btn-outline-danger',
};

export function Button({
  variant = 'neutral',
  size = 'md',
  className = '',
  type = 'button',
  children,
  ...rest
}: ButtonProps) {
  const sizeClass = size === 'sm' ? 'btn-sm' : '';
  return (
    <button
      type={type}
      className={`btn ${sizeClass} ${VARIANT_CLASSES[variant]} ${className}`.trim()}
      {...rest}
    >
      {children}
    </button>
  );
}
