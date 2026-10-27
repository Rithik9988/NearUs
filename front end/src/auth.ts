
import { apiRequest } from "./api";

export interface RegisterRequest {
  nickname: string;
  email: string;
  password: string;
}

export interface RegisterResponse {
  message: string;
  nickname: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  message: string;
  nickname: string;
  token: string;
  tokenType: string;
}

export function registerUser(
  data: RegisterRequest,
): Promise<RegisterResponse> {
  return apiRequest<RegisterResponse>("/api/v1/auth/register", {
    method: "POST",
    body: JSON.stringify(data),
  });
}

export function loginUser(
  data: LoginRequest,
): Promise<LoginResponse> {
  return apiRequest<LoginResponse>("/api/v1/auth/login", {
    method: "POST",
    body: JSON.stringify(data),
  });
}
