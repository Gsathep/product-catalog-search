import { act, fireEvent, render, screen, waitFor } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import App from '../app/App.tsx';

function jsonResponse(body: unknown, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json' },
  });
}

function createDeferred<T>() {
  let resolve!: (value: T) => void;
  let reject!: (reason?: unknown) => void;
  const promise = new Promise<T>((res, rej) => {
    resolve = res;
    reject = rej;
  });
  return { promise, resolve, reject };
}

describe('Product Catalog App', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('debounces rapid typing by 300ms and sends only the latest query', async () => {
    vi.useFakeTimers();

    const fetchMock = vi.fn().mockImplementation(() =>
      Promise.resolve(
        jsonResponse({
          items: [
            { id: 'FIX-001', name: 'Alpha Drill', category: 'TOOLS', priceCents: 10000 },
          ],
          page: 0,
          size: 20,
          total: 1,
          totalPages: 1,
        })
      )
    );
    vi.stubGlobal('fetch', fetchMock);

    render(<App />);
    await act(async () => {
      await Promise.resolve();
    });

    expect(fetchMock).toHaveBeenCalledTimes(1);
    expect(fetchMock.mock.calls[0][0]).toBe('/api/products/search?page=0&size=20');

    const input = screen.getByLabelText(/search by name prefix/i);
    for (const value of ['a', 'al', 'alp', 'alph', 'alpha']) {
      fireEvent.change(input, { target: { value } });
      await act(async () => {
        vi.advanceTimersByTime(100);
      });
    }

    // Still before 300ms after the final keystroke, so no second search has fired yet.
    expect(fetchMock).toHaveBeenCalledTimes(1);

    await act(async () => {
      vi.advanceTimersByTime(200);
      await Promise.resolve();
    });

    expect(fetchMock).toHaveBeenCalledTimes(2);
    expect(fetchMock.mock.calls[1][0]).toBe(
      '/api/products/search?q=alpha&page=0&size=20'
    );
    expect(screen.getByText('Alpha Drill')).toBeInTheDocument();
    expect(screen.getByText('$100.00')).toBeInTheDocument();
  });

  it('aborts stale requests and ignores late responses without clearing newer loading state', async () => {
    const initialDeferred = createDeferred<Response>();
    const slowToolsDeferred = createDeferred<Response>();
    const fasterOfficeDeferred = createDeferred<Response>();

    const capturedSignals: Array<AbortSignal | null | undefined> = [];
    const fetchMock = vi.fn().mockImplementation((url: string, options?: RequestInit) => {
      capturedSignals.push(options?.signal);
      if (url.includes('category=TOOLS')) {
        return slowToolsDeferred.promise;
      }
      if (url.includes('category=OFFICE')) {
        return fasterOfficeDeferred.promise;
      }
      return initialDeferred.promise;
    });
    vi.stubGlobal('fetch', fetchMock);

    render(<App />);
    await act(async () => {
      initialDeferred.resolve(
        jsonResponse({
          items: [{ id: 'ITEM-00001', name: 'Initial Wrench', category: 'TOOLS', priceCents: 500 }],
          page: 0,
          size: 20,
          total: 1,
          totalPages: 1,
        })
      );
    });

    expect(await screen.findByText('Initial Wrench')).toBeInTheDocument();

    const categorySelect = screen.getByLabelText(/category/i);
    fireEvent.change(categorySelect, { target: { value: 'TOOLS' } });

    await waitFor(() => expect(fetchMock).toHaveBeenCalledTimes(2));
    expect(screen.getByRole('status')).toHaveTextContent(/loading products/i);

    // Switch category before the TOOLS request resolves.
    fireEvent.change(categorySelect, { target: { value: 'OFFICE' } });

    await waitFor(() => expect(fetchMock).toHaveBeenCalledTimes(3));
    expect(capturedSignals[1]?.aborted).toBe(true);
    expect(capturedSignals[2]?.aborted).toBe(false);

    // Stale TOOLS response arrives late while OFFICE request is still loading.
    await act(async () => {
      slowToolsDeferred.resolve(
        jsonResponse({
          items: [{ id: 'FIX-001', name: 'Stale Alpha Drill', category: 'TOOLS', priceCents: 10000 }],
          page: 0,
          size: 20,
          total: 1,
          totalPages: 1,
        })
      );
    });

    expect(screen.queryByText('Stale Alpha Drill')).not.toBeInTheDocument();
    expect(screen.getByRole('status')).toHaveTextContent(/loading products/i);

    // Newer OFFICE response arrives and updates UI + clears loading.
    await act(async () => {
      fasterOfficeDeferred.resolve(
        jsonResponse({
          items: [{ id: 'FIX-007', name: 'Alpha Notebook', category: 'OFFICE', priceCents: 650 }],
          page: 0,
          size: 20,
          total: 1,
          totalPages: 1,
        })
      );
    });

    expect(await screen.findByText('Alpha Notebook')).toBeInTheDocument();
    expect(screen.getByText('$6.50')).toBeInTheDocument();
    expect(screen.queryByRole('status')).not.toBeInTheDocument();
    expect(screen.queryByText('Stale Alpha Drill')).not.toBeInTheDocument();
  });

  it('resets page to 0 when category changes and renders visible API errors', async () => {
    const fetchMock = vi
      .fn()
      .mockResolvedValueOnce(
        jsonResponse({
          items: [{ id: 'ITEM-00001', name: 'Item 1', category: 'TOOLS', priceCents: 1250 }],
          page: 0,
          size: 20,
          total: 25,
          totalPages: 2,
        })
      )
      .mockResolvedValueOnce(
        jsonResponse({
          items: [{ id: 'ITEM-00021', name: 'Item 21', category: 'TOOLS', priceCents: 2500 }],
          page: 1,
          size: 20,
          total: 25,
          totalPages: 2,
        })
      )
      .mockResolvedValueOnce(
        jsonResponse(
          {
            status: 400,
            error: 'Bad Request',
            message: 'Invalid search parameters',
            fieldErrors: [{ field: 'q', message: 'too long' }],
          },
          400
        )
      );
    vi.stubGlobal('fetch', fetchMock);

    render(<App />);
    expect(await screen.findByText('Item 1')).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: /next/i }));
    expect(await screen.findByText('Item 21')).toBeInTheDocument();
    expect(fetchMock.mock.calls[1][0]).toBe('/api/products/search?page=1&size=20');

    fireEvent.change(screen.getByLabelText(/category/i), { target: { value: 'OFFICE' } });

    await waitFor(() => expect(fetchMock).toHaveBeenCalledTimes(3));
    expect(fetchMock.mock.calls[2][0]).toBe(
      '/api/products/search?category=OFFICE&page=0&size=20'
    );
    expect(await screen.findByRole('alert')).toHaveTextContent('q: too long');
  });
});
