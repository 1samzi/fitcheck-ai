import { ChangeEvent, FormEvent, useMemo, useState } from 'react';

const acceptedTypes = ['image/jpeg', 'image/png', 'image/webp'];
const maxBytes = 10 * 1024 * 1024;

type Props = {
  isLoading: boolean;
  onSubmit: (file: File) => void;
};

export function ImageUploadForm({ isLoading, onSubmit }: Props) {
  const [file, setFile] = useState<File | null>(null);
  const [error, setError] = useState<string | null>(null);
  const previewUrl = useMemo(() => (file ? URL.createObjectURL(file) : null), [file]);

  function handleFileChange(event: ChangeEvent<HTMLInputElement>) {
    const nextFile = event.target.files?.[0] ?? null;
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
      <label className="drop-zone">
        <input type="file" accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp" onChange={handleFileChange} />
        {previewUrl ? <img src={previewUrl} alt="Selected upload preview" /> : <span>Select an outfit image</span>}
      </label>

      {file && <p className="file-meta">{file.name} · {(file.size / 1024 / 1024).toFixed(2)}MB</p>}
      {error && <p className="error-text">{error}</p>}

      <button type="submit" disabled={isLoading}>
        {isLoading ? 'Analyzing...' : 'Upload and analyze'}
      </button>
    </form>
  );
}
