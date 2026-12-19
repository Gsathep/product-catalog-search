import React from 'react';

interface CardProps {
  children: React.ReactNode;
  className?: string;
  ariaLabel?: string;
}

export function Card({ children, className = '', ariaLabel }: CardProps) {
  return (
    <section
      className={`catalog-card p-3 p-md-4 ${className}`.trim()}
      aria-label={ariaLabel}
    >
      {children}
    </section>
  );
}
