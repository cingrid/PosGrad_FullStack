import { Link, Route, Routes, useLocation, useNavigate } from "react-router";
import ListaCarros from "./components/ListaCarros";
import FormCarro from "./components/FormCarro";
import DetalheCarro from "./components/DetalheCarro";
import Login from "./components/Login";
import RotaPrivada from "./components/RotaPrivada";

export default function App() {
  const navigate = useNavigate();
  // useLocation faz o App renderizar de novo a cada troca de tela,
  // para o menu aparecer logo depois do login
  useLocation();
  const logado = Boolean(localStorage.getItem("token"));

  function sair() {
    localStorage.removeItem("token");
    navigate("/login", { replace: true });
  }

  return (
    <>
      {logado && (
        <header className="topo">
          <span className="marca">Carros</span>
          <nav>
            <Link to="/">Lista</Link>
            <Link to="/carros/novo">Novo carro</Link>
            <button className="link-botao" onClick={sair}>Sair</button>
          </nav>
        </header>
      )}
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/" element={<RotaPrivada><ListaCarros /></RotaPrivada>} />
        <Route path="/carros/novo" element={<RotaPrivada><FormCarro key="novo" /></RotaPrivada>} />
        <Route path="/carros/:id" element={<RotaPrivada><DetalheCarro /></RotaPrivada>} />
        <Route path="/carros/:id/editar" element={<RotaPrivada><FormCarro key="editar" /></RotaPrivada>} />
      </Routes>
    </>
  );
}
