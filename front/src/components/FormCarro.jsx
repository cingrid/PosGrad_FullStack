import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router";
import api from "../services/api";

// Os nomes dos campos são os mesmos atributos da classe Carro.java
const vazio = { modelo: "", fabricante: "", ano: "", cor: "", cavalosDePotencia: "", pais: "" };

// Nomes que aparecem na tela para cada campo
const rotulos = {
  modelo: "Modelo", fabricante: "Fabricante", ano: "Ano",
  cor: "Cor", cavalosDePotencia: "Cavalos de potência", pais: "País",
};

export default function FormCarro() {
  const [carro, setCarro] = useState(vazio);
  const [erro, setErro] = useState("");
  const navigate = useNavigate();
  const { id } = useParams();

  // Na edição, busca o carro na API e preenche o formulário
  useEffect(() => {
    if (id) {
      api.get(`/carros/${id}`)
        .then((resposta) => setCarro(resposta.data))
        .catch(() => setErro("Carro não encontrado."));
    }
  }, [id]);

  function alterar(e) {
    setCarro({ ...carro, [e.target.name]: e.target.value });
  }

  function salvar(e) {
    e.preventDefault();
    if (Number(carro.ano) < 1900) {
      setErro("O ano precisa ser 1900 ou maior.");
      return;
    }
    // Com id é edição (PUT); sem id é cadastro (POST)
    const requisicao = id ? api.put(`/carros/${id}`, carro) : api.post("/carros", carro);
    requisicao
      .then((resposta) => navigate(`/carros/${resposta.data.id}`))
      .catch(() => setErro("Não foi possível salvar o carro."));
  }

  return (
    <div className="conteudo">
      <h1>{id ? "Editar carro" : "Novo carro"}</h1>
      <form className="caixa" onSubmit={salvar}
        style={{ maxWidth: 640, display: "flex", flexDirection: "column", gap: 20 }}>
        <div className="campos">
          {Object.entries(rotulos).map(([campo, rotulo]) => (
            <label key={campo}>{rotulo}
              <input name={campo} value={carro[campo]} onChange={alterar} required
                type={campo === "ano" || campo === "cavalosDePotencia" ? "number" : "text"} />
            </label>
          ))}
        </div>
        {erro && <p className="erro">{erro}</p>}
        <div className="acoes">
          <button className="botao" type="submit">Salvar</button>
          <Link className="botao botao-secundario" to={id ? `/carros/${id}` : "/"}>Cancelar</Link>
        </div>
      </form>
    </div>
  );
}
