import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { apiErrorMessage } from '../api/client';
import { getImageDetail, saveCorrection, type CorrectionPayload, type ImageDetail } from '../api/outfits';
import { AnalysisResult } from '../components/AnalysisResult';
import { CorrectionForm } from '../components/CorrectionForm';

type DetailState =
  | { status: 'loading' }
  | { status: 'loaded'; detail: ImageDetail }
  | { status: 'error'; message: string };

export function AnalysisDetailPage() {
  const { imageId } = useParams();
  const [detail, setDetail] = useState<DetailState>({ status: 'loading' });

  useEffect(() => {
    if (!imageId) {
      setDetail({ status: 'error', message: 'Missing image ID.' });
      return;
    }

    let isMounted = true;
    getImageDetail(imageId)
      .then((data) => {
        if (isMounted) {
          setDetail({ status: 'loaded', detail: data });
        }
      })
      .catch((caught) => {
        if (isMounted) {
          setDetail({ status: 'error', message: apiErrorMessage(caught, 'Could not load image detail.') });
        }
      });
    return () => {
      isMounted = false;
    };
  }, [imageId]);

  async function handleSave(payload: CorrectionPayload) {
    if (detail.status !== 'loaded' || !detail.detail.analysis) {
      return;
    }
    const correction = await saveCorrection(detail.detail.analysis.id, payload);
    setDetail({ status: 'loaded', detail: { ...detail.detail, correction } });
  }

  return (
    <section className="page-stack wide">
      <header className="page-intro compact">
        <p className="eyebrow">Analysis detail</p>
        <h1>Outfit record</h1>
      </header>

      <Link to="/history">Back to history</Link>
      {detail.status === 'loading' && <p className="panel">Loading detail...</p>}
      {detail.status === 'error' && <p className="error-box">{detail.message}</p>}
      {detail.status === 'loaded' && (
        <div className="detail-layout">
          <aside className="image-panel">
            <img src={detail.detail.image_url} alt={detail.detail.original_filename} />
            <p>{detail.detail.original_filename}</p>
            <time dateTime={detail.detail.uploaded_at}>{new Date(detail.detail.uploaded_at).toLocaleString()}</time>
          </aside>

          <div className="result-stack">
            {detail.detail.analysis ? (
              <>
                <AnalysisResult analysis={detail.detail.analysis} />
                <CorrectionForm analysis={detail.detail.analysis} correction={detail.detail.correction} onSave={handleSave} />
              </>
            ) : (
              <p className="panel">This image has not been analyzed yet.</p>
            )}
          </div>
        </div>
      )}
    </section>
  );
}
