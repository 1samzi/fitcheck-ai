import { useEffect, useState } from 'react';
import { apiErrorMessage } from '../api/client';
import { getHistory, type ImageHistoryItem } from '../api/outfits';
import { HistoryCard } from '../components/HistoryCard';

type HistoryState =
  | { status: 'loading' }
  | { status: 'loaded'; items: ImageHistoryItem[] }
  | { status: 'error'; message: string };

export function HistoryPage() {
  const [history, setHistory] = useState<HistoryState>({ status: 'loading' });

  useEffect(() => {
    let isMounted = true;
    getHistory()
      .then((items) => {
        if (isMounted) {
          setHistory({ status: 'loaded', items });
        }
      })
      .catch((caught) => {
        if (isMounted) {
          setHistory({ status: 'error', message: apiErrorMessage(caught, 'Could not load history.') });
        }
      });
    return () => {
      isMounted = false;
    };
  }, []);

  return (
    <section className="page-stack wide">
      <header className="page-intro">
        <p className="eyebrow">Analysis history</p>
        <h1>Saved outfit checks</h1>
        <p className="lede">Review uploaded images and open the full AI description with your latest correction.</p>
      </header>

      {history.status === 'loading' && <p className="panel">Loading history...</p>}
      {history.status === 'error' && <p className="error-box">{history.message}</p>}
      {history.status === 'loaded' && history.items.length === 0 && <p className="panel">No analyses yet.</p>}
      {history.status === 'loaded' && history.items.length > 0 && (
        <div className="history-grid">
          {history.items.map((item) => (
            <HistoryCard key={item.id} item={item} />
          ))}
        </div>
      )}
    </section>
  );
}
