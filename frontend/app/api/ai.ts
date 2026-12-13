import { apiRequest } from "./apiCall";

const AI_API_BASE = `${process.env.NEXT_PUBLIC_BACKEND ?? ""}/api/private/ai`;

export interface ChatRequestDto {
  id: number;
  question: string;
  includeFolder: boolean;
}

export interface ChatResponseDto<T> {
  response: T;
  retrievedExcerpts: string[];
}

export interface QuizQuestionDto {
  prompt: string;
  answers: string[];
  correctAnswerIndex: number;
}

export interface QuizResponseDto {
  title: string;
  description: string;
  questions: QuizQuestionDto[];
}

export function answerUserQuery(
  body: ChatRequestDto,
  token: string | null,
  signal?: AbortSignal,
) {
  return apiRequest<ChatResponseDto<string>, ChatRequestDto>(
    `${AI_API_BASE}/chat`,
    { method: "POST", body, token, signal },
  );
}

export function generateQuiz(
  body: ChatRequestDto,
  token: string | null,
  signal?: AbortSignal,
) {
  return apiRequest<QuizResponseDto, ChatRequestDto>(
    `${AI_API_BASE}/quiz`,
    { method: "POST", body, token, signal },
  );
}