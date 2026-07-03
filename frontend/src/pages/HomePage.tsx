import { useState } from 'react';
import { Link } from 'react-router-dom';
import { apiErrorMessage } from '../api/client';
import { analyzeImage, uploadImage, type OutfitAnalysis } from '../api/outfits';
import { AnalysisResult } from '../components/AnalysisResult';
import { ImageUploadForm } from '../components/ImageUploadForm';

type UploadState =
  | { status: 'idle' }
  | { status: 'loading' }
  | { status: 'complete'; imageId: number; analysis: OutfitAnalysis }
  | { status: 'error'; message: string };

export function HomePage() {
  const [upload, setUpload] = useState<UploadState>({ status: 'idle' });

  async function handleUpload(file: File) {
    setUpload({ status: 'loading' });
    try {
      const image = await uploadImage(file);
      const analysis = await analyzeImage(image.id);
      setUpload({ status: 'complete', imageId: image.id, analysis });
    } catch (caught) {
      setUpload({ status: 'error', message: apiErrorMessage(caught, 'Upload failed.') });
    }
  }

  return (
    <section className="page-stack wide">
      <header className="page-intro">
        <p className="eyebrow">FitCheck AI</p>
        <h1>Analyze an outfit image</h1>
        <p className="lede">Upload one photo, get a structured clothing description, then save corrections from the detail page.</p>
      </header>

      <div className="workspace-grid">
        <ImageUploadForm isLoading={upload.status === 'loading'} onSubmit={handleUpload} />
        <div>
          {upload.status === 'idle' && (
            <div className="panel quiet-panel">
              <h2>Ready for a check</h2>
              <p>Accepted formats are JPG, JPEG, PNG, and WEBP up to 10MB.</p>
            </div>
          )}
          {upload.status === 'loading' && (
            <div className="panel quiet-panel">
              <h2>Reading the outfit</h2>
              <p>Saving the image locally, calling the vision service, and writing the result to PostgreSQL.</p>
            </div>
          )}
          {upload.status === 'error' && <p className="error-box">{upload.message}</p>}
          {upload.status === 'complete' && (
            <div className="result-stack">
              <AnalysisResult analysis={upload.analysis} />
              <Link className="button-link" to={`/images/${upload.imageId}`}>
                Open detail
              </Link>
            </div>
          )}
        </div>
      </div>
    </section>
  );
}
