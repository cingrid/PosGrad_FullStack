import { useState } from "react";
import { useNavigate } from "react-router";
import api from "../services/api";

export default function Login() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [erro, setErro] = useState("");
  const navigate = useNavigate();

  function entrar(e) {
    e.preventDefault();
    api.post("/usuarios/login", { email, password })
      .then((resposta) => {
        localStorage.setItem("token", resposta.data.token);
        navigate("/");
      })
      .catch((falha) => {
        // Sem resposta da API (API parada ou sem rede) é diferente de senha errada (403)
        if (!falha.response) setErro("Não foi possível conectar à API.");
        else setErro("E-mail ou senha inválidos.");
      });
  }

  return (
    <div className="tela-login">
      <form className="caixa" onSubmit={entrar}>
        <h1 style={{ fontSize: 24 }}>Entrar</h1>
        <label>E-mail
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        </label>
        <label>Senha
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
        </label>
        <button className="botao" type="submit" style={{ justifyContent: "center" }}>Entrar</button>
        {erro && <p className="erro">{erro}</p>}
      </form>
    </div>
  );
}
