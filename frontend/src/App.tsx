import { Routes, Route, Navigate } from "react-router-dom";

function App() {
  return (
    <Routes>
      <Route path="/" element={<div>홈 페이지 (Phase 3에서 구현)</div>} />
      <Route path="/login" element={<div>로그인 페이지 (Phase 2에서 구현)</div>} />
      <Route path="/themes/:id" element={<div>테마 상세 (Phase 3에서 구현)</div>} />
      <Route path="/mypage/*" element={<div>마이페이지 (Phase 5에서 구현)</div>} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default App;
