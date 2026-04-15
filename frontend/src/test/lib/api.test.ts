import { describe, it, expect, beforeEach, vi } from "vitest";
import { tokenStorage } from "@/lib/api";

// localStorage mock is provided by jsdom
describe("tokenStorage", () => {
  beforeEach(() => {
    localStorage.clear();
    vi.clearAllMocks();
  });

  it("setTokens stores access and refresh tokens", () => {
    tokenStorage.setTokens({
      accessToken: "access-abc",
      refreshToken: "refresh-xyz",
    });

    expect(tokenStorage.getAccessToken()).toBe("access-abc");
    expect(tokenStorage.getRefreshToken()).toBe("refresh-xyz");
  });

  it("getAccessToken returns null when not set", () => {
    expect(tokenStorage.getAccessToken()).toBeNull();
  });

  it("clearTokens removes both tokens", () => {
    tokenStorage.setTokens({
      accessToken: "access-abc",
      refreshToken: "refresh-xyz",
    });

    tokenStorage.clearTokens();

    expect(tokenStorage.getAccessToken()).toBeNull();
    expect(tokenStorage.getRefreshToken()).toBeNull();
  });
});

describe("apiClient interceptor", () => {
  it("attaches Authorization header when token exists", async () => {
    tokenStorage.setTokens({
      accessToken: "test-token",
      refreshToken: "refresh-token",
    });

    // Import after setting token so interceptor picks it up
    const { apiClient } = await import("@/lib/api");
    const config = await apiClient.interceptors.request.handlers[0].fulfilled({
      headers: {} as never,
      url: "/test",
      method: "get",
    } as never);

    expect((config as { headers: Record<string, string> }).headers.Authorization).toBe(
      "Bearer test-token",
    );
  });
});
