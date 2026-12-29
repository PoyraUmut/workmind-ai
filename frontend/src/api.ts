export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresInSeconds: number;
  userId: string;
  organizationId: string;
  role: string;
}

export interface Citation {
  sourceId: string;
  documentId: string;
  filename: string;
  pageNumber: number;
}

export interface PendingLeaveRequest {
  id: string;
  startDate: string;
  endDate: string;
  reason: string;
  expiresAt: string;
  status: string;
  leaveRequestId: string | null;
}

export interface LeaveRequestResponse {
  id: string;
  startDate: string;
  endDate: string;
  reason: string;
  status: string;
  createdAt: string;
}

export interface ChatResponse {
  conversationId: string;
  answer: string;
  citations: Citation[];
  pendingActions: PendingLeaveRequest[];
}

export interface ConversationSummary {
  id: string;
  title: string;
  createdAt: string;
  updatedAt: string;
}

export interface ConversationMessage {
  id: string;
  role: "USER" | "ASSISTANT";
  content: string;
  createdAt: string;
  citations: Citation[];
}

export interface DocumentUploadResponse {
  id: string;
  filename: string;
  pageCount: number;
  chunkCount: number;
  status: "INDEXED" | "EMBEDDING_FAILED" | string;
}

interface ApiError {
  message?: string;
}

async function request<T>(path: string, options: RequestInit = {}, token?: string): Promise<T> {
  const headers = new Headers(options.headers);
  if (token) {
    headers.set("Authorization", "Bearer " + token);
  }
  if (options.body && !(options.body instanceof FormData)) {
    headers.set("Content-Type", "application/json");
  }

  const response = await fetch(path, { ...options, headers });
  if (!response.ok) {
    const error = await response.json().catch(() => ({} as ApiError)) as ApiError;
    throw new Error(error.message ?? "Request failed with status " + response.status);
  }
  if (response.status === 204) return undefined as T;
  return response.json() as Promise<T>;
}

export function register(input: {
  organizationName: string;
  fullName: string;
  email: string;
  password: string;
}) {
  return request<AuthResponse>("/api/v1/auth/register", {
    method: "POST",
    body: JSON.stringify(input)
  });
}

export function login(input: { email: string; password: string }) {
  return request<AuthResponse>("/api/v1/auth/login", {
    method: "POST",
    body: JSON.stringify(input)
  });
}

export function listConversations(token: string) {
  return request<ConversationSummary[]>("/api/v1/conversations", {}, token);
}

export function getConversationMessages(conversationId: string, token: string) {
  return request<ConversationMessage[]>("/api/v1/conversations/" + conversationId + "/messages", {}, token);
}

export function getPendingLeaveRequests(token: string) {
  return request<PendingLeaveRequest[]>("/api/v1/leave-requests/pending", {}, token);
}

export function confirmLeaveRequest(id: string, token: string) {
  return request<LeaveRequestResponse>("/api/v1/leave-requests/" + id + "/confirm", { method: "POST" }, token);
}

export function cancelLeaveRequest(id: string, token: string) {
  return request<void>("/api/v1/leave-requests/" + id + "/cancel", { method: "POST" }, token);
}

export function uploadDocument(file: File, token: string) {
  const body = new FormData();
  body.append("file", file);
  return request<DocumentUploadResponse>("/api/v1/documents", {
    method: "POST",
    body
  }, token);
}

export function askQuestion(message: string, token: string, conversationId?: string) {
  return request<ChatResponse>("/api/v1/chat", {
    method: "POST",
    body: JSON.stringify({ message, conversationId })
  }, token);
}
