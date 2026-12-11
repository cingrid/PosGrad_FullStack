import axios from "axios";

const api = axios.create({ baseURL: "http://localhost:8080/api" });

// Antes de cada requisição, envia o token salvo no login
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Se a API responder 401 (token ausente, inválido ou expirado), volta para o login
api.interceptors.response.use(
  (resposta) => resposta,
  (erro) => {
    if (erro.response?.status === 401) {
      localStorage.removeItem("token");
      window.location.href = "/login";
    }
    return Promise.reject(erro);
  },
);

export default api;
