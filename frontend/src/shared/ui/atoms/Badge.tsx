import React from 'react';

export type BadgeTone = 'blue' | 'cyan' | 'neutral';

interface BadgeProps {
  tone?: BadgeTone;
  children: React.ReactNode;
}

const TONE_CLASSES: Record<BadgeTone, string> = {
  blue: 'catalog-badge-tools',
  cyan: 'catalog-badge-electronics',
  neutral: 'catalog-badge-office',
};

export function Badge({ tone = 'neutral', children }: BadgeProps) {
  return (
    <span className={`catalog-badge ${TONE_CLASSES[tone]}`}>
      {children}
    </span>
  );
}
