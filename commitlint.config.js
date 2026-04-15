export default {
  extends: ["@commitlint/config-conventional"],
  rules: {
    "type-enum": [
      2,
      "always",
      [
        "feat",     // 새 기능
        "fix",      // 버그 수정
        "docs",     // 문서
        "style",    // 포맷, 세미콜론 등
        "refactor", // 리팩터링
        "test",     // 테스트
        "chore",    // 빌드, 설정 등
        "ci",       // CI/CD
        "perf",     // 성능 개선
        "revert",   // 롤백
      ],
    ],
    "subject-max-length": [2, "always", 72],
    "subject-case": [0],
  },
};
