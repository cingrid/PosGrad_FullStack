import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router";
import api from "../services/api";

// Nomes que aparecem na tela para cada atributo do Carro
const rotulos = {
  modelo: "Modelo", fabricante: "Fabricante", ano: "Ano",
  cor: "Cor", cavalosDePotencia: "Cavalos de potência", pais: "País",
};

export default function DetalheCarro() {
  const { id } = useParams();
  const [carro, setCarro] = useState(null);
  const [erro, setErro] = useState("");
  const navigate = useNavigate();

  function excluir() {
    if (!window.confirm("Excluir este carro?")) return;
    api.delete(`/carros/${id}`)
      .then(() => navigate("/"))
      .catch(() => setErro("Não foi possível excluir o carro."));
  }

  useEffect(() => {
    api.get(`/carros/${id}`)
      .then((resposta) => setCarro(resposta.data))
      .catch(() => setErro("Carro não encontrado."));
  }, [id]);

  return (
    <div className="conteudo">
      <Link to="/">Voltar para a lista</Link>
      {erro && <p className="erro">{erro}</p>}
      {!erro && !carro && <p>Carregando...</p>}
      {carro && (
        <div className="caixa" style={{ maxWidth: 560, display: "flex", flexDirection: "column", gap: 16 }}>
          <h1>{carro.modelo}</h1>
          <dl>
            {Object.entries(rotulos).map(([campo, rotulo]) => (
              <div key={campo}><dt>{rotulo}</dt><dd>{carro[campo]}</dd></div>
            ))}
          </dl>
          <div className="acoes">
            <Link className="botao" to={`/carros/${id}/editar`}>Editar</Link>
            <button className="botao botao-perigo" onClick={excluir}>Excluir</button>
          </div>
        </div>
      )}
    </div>
  );
}
