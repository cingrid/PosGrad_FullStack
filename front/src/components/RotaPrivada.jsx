import { Navigate } from "react-router";

// Só mostra a tela se existir um token salvo; senão, manda para o login
export default function RotaPrivada({ children }) {
  const token = localStorage.getItem("token");
  return token ? children : <Navigate to="/login" replace />;
}
