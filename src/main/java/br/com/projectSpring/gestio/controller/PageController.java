package br.com.projectSpring.gestio.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.com.projectSpring.gestio.model.Carteira;
import br.com.projectSpring.gestio.model.Categoria;
import br.com.projectSpring.gestio.model.Divida;
import br.com.projectSpring.gestio.model.Investimento;
import br.com.projectSpring.gestio.model.Movimentacao;
import br.com.projectSpring.gestio.model.Objetivo;
import br.com.projectSpring.gestio.model.Usuario;
import br.com.projectSpring.gestio.service.CarteiraService;
import br.com.projectSpring.gestio.service.CategoriaService;
import br.com.projectSpring.gestio.service.DividaService;
import br.com.projectSpring.gestio.service.InvestimentoService;
import br.com.projectSpring.gestio.service.MovimentacaoService;
import br.com.projectSpring.gestio.service.ObjetivoService;
import br.com.projectSpring.gestio.service.UsuarioService;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/")
public class PageController {
	
	@Autowired
    private CarteiraService carteiraService;
    
    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private MovimentacaoService movimentacaoService;
    
    @Autowired
    private CategoriaService categoriaService;

    @Autowired 
    private DividaService dividaService;
    
    @Autowired
    private InvestimentoService investimentoService;
    
    @Autowired
    private ObjetivoService objetivoService;

    @GetMapping
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/cadastro")
    public String cadastroPage() {
        return "cadastro";
    }
    
    @GetMapping("/resumo")
    public String resumoPage(Model model, HttpSession session) {
        Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");
        Carteira carteiraSessao = (Carteira) session.getAttribute("carteiraSessao");
        List<Carteira> carteiras = (List<Carteira>) session.getAttribute("carteiras");
        if (usuarioLogado == null) {
            return "redirect:/login";
        }

        model.addAttribute("usuarioLogado", usuarioLogado);
        model.addAttribute("carteiraSessao", carteiraSessao);
        model.addAttribute("carteiras", carteiras != null ? carteiras : Collections.emptyList());
        return "resumo";
    }

    @GetMapping("/movimentacoes")
    public String movimentacoesPage(Model model, HttpSession session) {
        Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");
        Carteira carteiraSessao = (Carteira) session.getAttribute("carteiraSessao");
        List<Carteira> carteiras = (List<Carteira>) session.getAttribute("carteiras");

        if (usuarioLogado == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("usuarioLogado", usuarioLogado);
        model.addAttribute("carteiraSessao", carteiraSessao);
        model.addAttribute("carteiras", carteiras != null ? carteiras : Collections.emptyList());

        if (carteiraSessao != null) {
            List<Movimentacao> movimentacoes = movimentacaoService.listarPorCarteira(carteiraSessao.getId());
            model.addAttribute("movimentacoes", movimentacoes);
        } else {
             model.addAttribute("movimentacoes", Collections.emptyList());
        }

        List<Categoria> categorias = categoriaService.listarTodas();
        model.addAttribute("categorias", categorias);

        return "movimentacoes";
    }
    
    @GetMapping("/criarcarteira")
    public String criarCarteiraPage() {
        return "criarCarteira";
    }
    
    @GetMapping("/editarcarteira/{id}")
    public String mostrarFormularioEditarCarteira(@PathVariable Long id, Model model, HttpSession session) {
        Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");

        if (usuarioLogado == null) {
            return "redirect:/login";
        }

        Optional<Carteira> carteiraOpt = carteiraService.buscarPorId(id);

        if (carteiraOpt.isPresent()) {
            Carteira carteira = carteiraOpt.get();
            if (Objects.equals(carteira.getUsuario().getId(), usuarioLogado.getId())) {
                model.addAttribute("carteira", carteira);
            } else {
                model.addAttribute("carteira", null);
            }
        } else {
            model.addAttribute("carteira", null);
        }
        
        return "editarCarteira";
    }
    
    @GetMapping("/perfil")
    public String mostrarPaginaPerfil(Model model, HttpSession session) {
        Usuario usuarioNaSessao = (Usuario) session.getAttribute("usuarioLogado");

        if (usuarioNaSessao == null) {
            return "redirect:/login";
        }
        
        usuarioService.buscarPorId(usuarioNaSessao.getId()).ifPresent(usuarioAtualizado -> {
            session.setAttribute("usuarioLogado", usuarioAtualizado);
            model.addAttribute("usuario", usuarioAtualizado);
        });
        
        if (!model.containsAttribute("usuario")) {
            model.addAttribute("usuario", usuarioNaSessao);
        }

        return "perfil";
    }

 // Em PageController.java

    @PostMapping("/movimentacao")
    public String processarFormularioMovimentacao(
            @RequestParam("acao") String acao,
            @RequestParam(value = "idMovimentacao", required = false) Long id,
            @RequestParam("tipo") String tipo, 
            @RequestParam("descricao") String descricao,
            @RequestParam("valor") BigDecimal valor,
            @RequestParam("data") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @RequestParam("formaPagamento") String formaPagamento,
            @RequestParam("idCategoria") Long idCategoria,
            HttpSession session
    ) {
        Carteira carteiraSessao = (Carteira) session.getAttribute("carteiraSessao");
        if (carteiraSessao == null) {
            return "redirect:/login";
        }

        Movimentacao movimentacao = new Movimentacao();

        movimentacao.setTipo(Movimentacao.TipoMovimentacao.valueOf(tipo.toUpperCase()));
        
        movimentacao.setDescricao(descricao);
        movimentacao.setValor(valor);
        movimentacao.setData(data);
        movimentacao.setFormaPagamento(formaPagamento);
        
        Categoria categoria = new Categoria();
        categoria.setId(idCategoria);
        movimentacao.setCategoria(categoria);

        if ("criar".equals(acao)) {
            movimentacaoService.criar(carteiraSessao.getId(), movimentacao);
        } else if ("atualizar".equals(acao)) {
            movimentacao.setId(id);
            movimentacaoService.atualizar(id, movimentacao);
        }

        return "redirect:/movimentacoes";
    }

    @PostMapping("/movimentacao/deletar")
    public String deletarMovimentacao(@RequestParam("idMovimentacao") Long id) {
        movimentacaoService.deletar(id);
        return "redirect:/movimentacoes";
    }
    
    @GetMapping("/dividas")
    public String dividasPage(Model model, HttpSession session) {
        Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");
        Carteira carteiraSessao = (Carteira) session.getAttribute("carteiraSessao");
        List<Carteira> carteiras = (List<Carteira>) session.getAttribute("carteiras");

        if (usuarioLogado == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("usuarioLogado", usuarioLogado);
        model.addAttribute("carteiraSessao", carteiraSessao);
        model.addAttribute("carteiras", carteiras != null ? carteiras : Collections.emptyList());

        if (carteiraSessao != null) {
            List<Divida> dividas = dividaService.listarPorCarteira(carteiraSessao.getId());
            model.addAttribute("dividas", dividas);
        } else {
            model.addAttribute("dividas", Collections.emptyList());
        }

        return "dividas";
    }

    @PostMapping("/divida")
    public String processarFormularioDivida(
            @RequestParam("acao") String acao,
            @RequestParam(value = "idDivida", required = false) Long id,
            @RequestParam("tipo") String tipo,
            @RequestParam("descricao") String descricao,
            @RequestParam("valor") BigDecimal valor,
            @RequestParam("dataCriacao") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataCriacao,
            @RequestParam(value = "dataVencimento", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataVencimento,
            @RequestParam(value = "dataQuitacao", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataQuitacao,
            @RequestParam("status") String status,
            HttpSession session
    ) {
        Carteira carteiraSessao = (Carteira) session.getAttribute("carteiraSessao");
        if (carteiraSessao == null) {
            return "redirect:/login";
        }

        Divida divida = new Divida();
        divida.setTipo(tipo);
        divida.setDescricao(descricao);
        divida.setValor(valor);
        divida.setDataCriacao(dataCriacao);
        divida.setDataVencimento(dataVencimento);
        divida.setDataQuitacao(dataQuitacao);
        divida.setStatus(Divida.StatusDivida.valueOf(status.toUpperCase())); // Converte String para Enum

        if ("criar".equals(acao)) {
            dividaService.criar(carteiraSessao.getId(), divida);
        } else if ("atualizar".equals(acao)) {
            divida.setId(id);
            dividaService.atualizar(id, divida);
        }

        return "redirect:/dividas";
    }

    @PostMapping("/divida/deletar")
    public String deletarDivida(@RequestParam("idDivida") Long id) {
        dividaService.deletar(id);
        return "redirect:/dividas";
    }
    
    @GetMapping("/investimentos")
    public String investimentosPage(Model model, HttpSession session) {
        Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");
        Carteira carteiraSessao = (Carteira) session.getAttribute("carteiraSessao");
        List<Carteira> carteiras = (List<Carteira>) session.getAttribute("carteiras");

        if (usuarioLogado == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("usuarioLogado", usuarioLogado);
        model.addAttribute("carteiraSessao", carteiraSessao);
        model.addAttribute("carteiras", carteiras != null ? carteiras : Collections.emptyList());

        if (carteiraSessao != null) {
            List<Investimento> investimentos = investimentoService.listarPorCarteira(carteiraSessao.getId());
            model.addAttribute("investimentos", investimentos);
        } else {
            model.addAttribute("investimentos", Collections.emptyList());
        }

        return "investimentos";
    }

    @PostMapping("/investimento")
    public String processarFormularioInvestimento(
            @RequestParam("acao") String acao,
            @RequestParam(value = "idInvestimento", required = false) Long id,
            @RequestParam("tipo") String tipo,
            @RequestParam("valor") BigDecimal valor,
            @RequestParam("quantidade") BigDecimal quantidade,
            @RequestParam("dataCriacao") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataCriacao,
            @RequestParam(value = "dataVencimento", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataVencimento,
            HttpSession session
    ) {
        Carteira carteiraSessao = (Carteira) session.getAttribute("carteiraSessao");
        if (carteiraSessao == null) {
            return "redirect:/login";
        }

        Investimento investimento = new Investimento();
        investimento.setTipo(tipo);
        investimento.setValor(valor);
        investimento.setQuantidade(quantidade);
        investimento.setDataCriacao(dataCriacao);
        investimento.setDataVencimento(dataVencimento);

        if ("criar".equals(acao)) {
            investimentoService.criar(carteiraSessao.getId(), investimento);
        } else if ("atualizar".equals(acao)) {
            investimento.setId(id);
            investimentoService.atualizar(id, investimento);
        }

        return "redirect:/investimentos";
    }

    @PostMapping("/investimento/deletar")
    public String deletarInvestimento(@RequestParam("idInvestimento") Long id) {
        investimentoService.deletar(id);
        return "redirect:/investimentos";
    }
    
    @GetMapping("/objetivos")
    public String objetivosPage(Model model, HttpSession session) {
        Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");
        Carteira carteiraSessao = (Carteira) session.getAttribute("carteiraSessao");
        List<Carteira> carteiras = (List<Carteira>) session.getAttribute("carteiras");

        if (usuarioLogado == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("usuarioLogado", usuarioLogado);
        model.addAttribute("carteiraSessao", carteiraSessao);
        model.addAttribute("carteiras", carteiras != null ? carteiras : Collections.emptyList());

        if (carteiraSessao != null) {
            List<Objetivo> objetivos = objetivoService.listarPorCarteira(carteiraSessao.getId());
            model.addAttribute("objetivos", objetivos);
        } else {
            model.addAttribute("objetivos", Collections.emptyList());
        }

        return "objetivos";
    }

    // CAMINHO CORRIGIDO PARA O PLURAL E CÓDIGO DE DEBUG REMOVIDO
    @PostMapping("/objetivos") 
    public String processarFormularioObjetivo(
            @RequestParam("acao") String acao,
            @RequestParam(value = "idObjetivo", required = false) Long id,
            @RequestParam("nome") String nome,
            @RequestParam(value = "descricao", required = false) String descricao,
            @RequestParam("valorObjetivo") BigDecimal valorObjetivo,
            @RequestParam(value = "valorAtual", required = false) BigDecimal valorAtual,
            @RequestParam(value = "prazo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate prazo,
            @RequestParam("status") String status,
            HttpSession session
    ) {
        Carteira carteiraSessao = (Carteira) session.getAttribute("carteiraSessao");
        if (carteiraSessao == null) {
            return "redirect:/login";
        }

        Objetivo objetivo = new Objetivo();
        objetivo.setNome(nome);
        objetivo.setDescricao(descricao);
        objetivo.setValorObjetivo(valorObjetivo);
        objetivo.setPrazo(prazo);

        String statusEnumFormat = status.trim().replace(" ", "_").toUpperCase();
        objetivo.setStatus(Objetivo.StatusObjetivo.valueOf(statusEnumFormat));

        if ("criar".equals(acao)) {
            objetivo.setValorAtual(BigDecimal.ZERO);
            objetivoService.criar(carteiraSessao.getId(), objetivo);
        } else if ("atualizar".equals(acao)) {
            objetivo.setId(id);
            objetivo.setValorAtual(valorAtual);
            objetivoService.atualizar(id, objetivo);
        }

        return "redirect:/objetivos";
    }

    @PostMapping("/objetivos/deletar")
    public String deletarObjetivo(@RequestParam("idObjetivo") Long id) {
        objetivoService.deletar(id);
        return "redirect:/objetivos";
    }
    
    @GetMapping("/assistente")
    public String assistentePage(Model model, HttpSession session) {
    	Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");
        Carteira carteiraSessao = (Carteira) session.getAttribute("carteiraSessao");
        List<Carteira> carteiras = (List<Carteira>) session.getAttribute("carteiras");
        if (usuarioLogado == null) {
            return "redirect:/login";
        }

        model.addAttribute("usuarioLogado", usuarioLogado);
        model.addAttribute("carteiraSessao", carteiraSessao);
        model.addAttribute("carteiras", carteiras != null ? carteiras : Collections.emptyList());
        
        return "assistente";
    }
}