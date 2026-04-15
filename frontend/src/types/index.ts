// ─── Domain Types ─────────────────────────────────────────────────────────────

export type BookingType = "NAVER" | "CUSTOM";

export interface Store {
  id: number;
  name: string;
  region: string;
  district: string;
  address?: string;
  bookingUrl: string;
  bookingType: BookingType;
}

export interface Theme {
  id: number;
  storeId: number;
  storeName: string;
  name: string;
  genre?: string;
  difficulty?: number;
  minPlayers?: number;
  maxPlayers?: number;
  durationMin?: number;
  imageUrl?: string;
  description?: string;
  averageRating?: number;
  reviewCount: number;
}

export interface Review {
  id: number;
  themeId: number;
  userId: number;
  userNickname: string;
  rating: number;
  content?: string;
  spoiler: boolean;
  taggedUsers: UserSummary[];
  createdAt: string;
}

export interface VisitRecord {
  id: number;
  themeId: number;
  themeName: string;
  storeName: string;
  ownerId: number;
  visitedAt: string;
  cleared?: boolean;
  companions: UserSummary[];
}

export interface AvailabilitySlot {
  slotDate: string;
  slotTime: string;
  available: boolean;
}

export interface UserSummary {
  id: number;
  nickname: string;
}

export interface User extends UserSummary {
  email: string;
  provider: "LOCAL" | "GOOGLE" | "KAKAO";
}

// ─── Auth Types ───────────────────────────────────────────────────────────────

export interface AuthTokens {
  accessToken: string;
  refreshToken: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface SignupRequest {
  email: string;
  password: string;
  nickname: string;
}

// ─── API Response Types ───────────────────────────────────────────────────────

export interface ApiError {
  code: string;
  message: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
