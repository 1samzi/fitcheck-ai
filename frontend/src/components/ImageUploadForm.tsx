import { ChangeEvent, DragEvent, FormEvent, useEffect, useId, useState } from 'react';

const acceptedTypes = ['image/jpeg', 'image/png', 'image/webp'];
const maxBytes = 10 * 1024 * 1024;

type Props = {
  isLoading: boolean;
  onSubmit: (file: File) => void;
};

export function ImageUploadForm({ isLoading, onSubmit }: Props) {
  const inputId = useId();
  const [file, setFile] = useState<File | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [previewUrl, setPreviewUrl] = useState<string | null>(null);
  const [isDragging, setIsDragging] = useState(false);

  useEffect(() => {
    if (!file) {
      setPreviewUrl(null);
      return;
    }

    const nextPreviewUrl = URL.createObjectURL(file);
    setPreviewUrl(nextPreviewUrl);

    return () => {
      URL.revokeObjectURL(nextPreviewUrl);
    };
  }, [file]);

  function handleFileChange(event: ChangeEvent<HTMLInputElement>) {
    validateAndSetFile(event.target.files?.[0] ?? null);
    event.target.value = '';
  }

  function handleDragOver(event: DragEvent<HTMLLabelElement>) {
    event.preventDefault();
    if (!isLoading) {
      setIsDragging(true);
    }
  }

  function handleDragLeave(event: DragEvent<HTMLLabelElement>) {
    event.preventDefault();
    setIsDragging(false);
  }

  function handleDrop(event: DragEvent<HTMLLabelElement>) {
    event.preventDefault();
    setIsDragging(false);

    if (!isLoading) {
      validateAndSetFile(event.dataTransfer.files?.[0] ?? null);
    }
  }

  function validateAndSetFile(nextFile: File | null) {
    setError(null);

    if (!nextFile) {
      setFile(null);
      return;
    }
    if (!acceptedTypes.includes(nextFile.type)) {
      setError('Use a JPG, JPEG, PNG, or WEBP image.');
      setFile(null);
      return;
    }
    if (nextFile.size > maxBytes) {
      setError('Image must be 10MB or smaller.');
      setFile(null);
      return;
    }
    setFile(nextFile);
  }

  function clearSelection() {
    setFile(null);
    setError(null);
  }

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!file) {
      setError('Choose an image first.');
      return;
    }
    onSubmit(file);
  }

  return (
    <form className="upload-panel" onSubmit={handleSubmit}>
      <label
        className={`drop-zone${isDragging ? ' is-dragging' : ''}${previewUrl ? ' has-preview' : ''}`}
        htmlFor={inputId}
        onDragOver={handleDragOver}
        onDragLeave={handleDragLeave}
        onDrop={handleDrop}
      >
        <input
          id={inputId}
          type="file"
          accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp"
          onChange={handleFileChange}
          disabled={isLoading}
        />
        {previewUrl ? (
          <img src={previewUrl} alt="Selected upload preview" />
        ) : (
          <span>
            <strong>Drop an outfit image here</strong>
            <small>or browse JPG, PNG, or WEBP up to 10MB</small>
          </span>
        )}
      </label>

      {file && (
        <div className="file-row">
          <p className="file-meta">
            {file.name} - {(file.size / 1024 / 1024).toFixed(2)}MB
          </p>
          <button className="secondary-button" type="button" onClick={clearSelection} disabled={isLoading}>
            Remove
          </button>
        </div>
      )}
      {error && <p className="error-text">{error}</p>}

      <button type="submit" disabled={isLoading}>
        {isLoading ? 'Analyzing...' : 'Upload and analyze'}
      </button>
    </form>
  );
}
