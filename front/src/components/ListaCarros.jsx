import { useEffect, useState } from "react";
import { Link } from "react-router";
import api from "../services/api";

const TAMANHO_PAGINA = 10;

export default function ListaCarros() {
  const [carros, setCarros] = useState([]);
  const [pagina, setPagina] = useState(0); // a API conta as páginas a partir de 0
  const [total, setTotal] = useState(0);
  const [erro, setErro] = useState("");

  // Busca de novo sempre que a página muda
  useEffect(() => {
    api.get("/carros", { headers: { page: pagina, size: TAMANHO_PAGINA } })
      .then((resposta) => {
        setCarros(resposta.data);
        // Total de carros enviado pela API no header X-Total-Count
        // Se o header não vier, usa 0 e a paginação mostra só o número da página
        setTotal(Number(resposta.headers["x-total-count"]) || 0);
      })
      .catch(() => setErro("Não foi possível carregar os carros."));
  }, [pagina]);

  const totalPaginas = Math.ceil(total / TAMANHO_PAGINA);
  // Sem o total, a última página é a que veio com menos de 10 carros
  const ultimaPagina = totalPaginas > 0 ? pagina + 1 >= totalPaginas : carros.length < TAMANHO_PAGINA;

  return (
    <div className="conteudo">
      <div className="cabecalho">
        <h1>Carros</h1>
        <Link className="botao" to="/carros/novo">Novo carro</Link>
      </div>
      {erro ? <p className="erro">{erro}</p> : (
        <>
          <table>
            <thead>
              <tr><th>Modelo</th><th>Fabricante</th><th>Ano</th><th>Cor</th><th>País</th></tr>
            </thead>
            <tbody>
              {carros.map((carro) => (
                <tr key={carro.id}>
                  <td><Link to={`/carros/${carro.id}`}>{carro.modelo}</Link></td>
                  <td>{carro.fabricante}</td>
                  <td>{carro.ano}</td>
                  <td>{carro.cor}</td>
                  <td>{carro.pais}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <div className="paginacao">
            <button className="botao botao-secundario" disabled={pagina === 0}
              onClick={() => setPagina(pagina - 1)}>Anterior</button>
            <span>Página {pagina + 1}{totalPaginas > 0 && ` de ${totalPaginas}`}</span>
            <button className="botao botao-secundario" disabled={ultimaPagina}
              onClick={() => setPagina(pagina + 1)}>Próxima</button>
          </div>
        </>
      )}
    </div>
  );
}
