import { apiClient } from './client';

export type ImageUploadResponse = {
  id: number;
  original_filename: string;
  stored_filename: string;
  image_url: string;
  content_type: string;
  file_size: number;
  uploaded_at: string;
};

export type OutfitAnalysis = {
  id: number;
  image_id: number;
  top_description: string;
  bottom_description: string;
  shoes_description: string;
  outerwear_description: string;
  accessories_description: string;
  colors: string;
  style_summary: string;
  confidence_notes: string;
  created_at: string;
};

export type ImageHistoryItem = {
  id: number;
  image_url: string;
  thumbnail_url: string;
  uploaded_at: string;
  style_summary: string;
  analysis_id: number | null;
};

export type Correction = {
  id: number;
  corrected_top: string;
  corrected_bottom: string;
  corrected_shoes: string;
  corrected_outerwear: string;
  corrected_accessories: string;
  corrected_colors: string;
  corrected_style_summary: string;
  notes: string;
  created_at: string;
  updated_at: string;
};

export type CorrectionPayload = Omit<Correction, 'id' | 'created_at' | 'updated_at'>;

export type ImageDetail = {
  id: number;
  original_filename: string;
  image_url: string;
  uploaded_at: string;
  analysis: OutfitAnalysis | null;
  correction: Correction | null;
};

export async function uploadImage(file: File): Promise<ImageUploadResponse> {
  const data = new FormData();
  data.append('file', file);
  const response = await apiClient.post<ImageUploadResponse>('/api/images/upload', data);
  return response.data;
}

export async function analyzeImage(imageId: number): Promise<OutfitAnalysis> {
  const response = await apiClient.post<OutfitAnalysis>(`/api/images/${imageId}/analyze`);
  return response.data;
}

export async function getHistory(): Promise<ImageHistoryItem[]> {
  const response = await apiClient.get<ImageHistoryItem[]>('/api/images');
  return response.data;
}

export async function getImageDetail(imageId: string): Promise<ImageDetail> {
  const response = await apiClient.get<ImageDetail>(`/api/images/${imageId}`);
  return response.data;
}

export async function saveCorrection(analysisId: number, payload: CorrectionPayload): Promise<Correction> {
  const response = await apiClient.post<Correction>(`/api/analyses/${analysisId}/correction`, payload);
  return response.data;
}
