package com.example.plantas.controller;

import com.example.plantas.entity.Usuario;
import com.example.plantas.entity.Regiao;
import com.example.plantas.repository.RegiaoRepository;
import com.example.plantas.repository.UsuarioRepository;
import com.example.plantas.service.RecomendadorService;
import com.example.plantas.service.RegiaoProvisionadorService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final UsuarioRepository usuarios;
    private final RegiaoRepository regioes;
    private final PasswordEncoder encoder;
    private final RecomendadorService recomendador;
    private final RegiaoProvisionadorService provisionador;

    public AuthController(UsuarioRepository usuarios, RegiaoRepository regioes,
                          PasswordEncoder encoder, RecomendadorService recomendador,
                          RegiaoProvisionadorService provisionador) {
        this.usuarios = usuarios;
        this.regioes = regioes;
        this.encoder = encoder;
        this.recomendador = recomendador;
        this.provisionador = provisionador;
    }

    public record LoginBody(String email, String senha) {}

    @PostMapping("/auth/login")
    public Map<String, Object> login(@RequestBody LoginBody body, HttpSession session) {
        Usuario usuario = usuarios.findByEmail(body.email())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos"));
        if (!encoder.matches(body.senha(), usuario.getSenhaHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos");
        }
        session.setAttribute("usuarioId", usuario.getId());
        return Map.of("usuario", usuarioJson(usuario), "token", "session");
    }

    @GetMapping("/auth/me")
    public Map<String, Object> sessaoAtual(HttpSession session) {
        return Map.of("usuario", usuarioJson(usuarioAtual(session)));
    }

    public record CadastroBody(String nome, String email, String senha) {}

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> cadastrar(@RequestBody CadastroBody body, HttpSession session) {
        if (body.senha() == null || body.senha().length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha deve ter pelo menos 8 caracteres");
        }
        if (usuarios.findByEmail(body.email()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(body.nome());
        usuario.setEmail(body.email());
        usuario.setSenhaHash(encoder.encode(body.senha()));
        usuario = usuarios.save(usuario);
        session.setAttribute("usuarioId", usuario.getId());
        return usuarioJson(usuario);
    }

    public record RegiaoBody(String codigo_ibge, String cidade, String uf) {}

    @PutMapping("/usuarios/me/regiao")
    public Map<String, Object> escolherRegiao(@RequestBody RegiaoBody body, HttpSession session) {
        if (body.codigo_ibge() == null || body.cidade() == null || body.uf() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione uma cidade");
        }
        Usuario usuario = usuarioAtual(session);
        // Qualquer município do Brasil: se ainda não existe, busca clima e solo e cria a região.
        Regiao regiao = provisionador.obterOuCriar(body.codigo_ibge(), body.cidade(), body.uf());
        usuario.setRegiaoId(regiao.getId());
        usuario.setLocalizacao(body.cidade() + ", " + body.uf().toUpperCase());
        usuario = usuarios.save(usuario);
        recomendador.limparCacheDaRegiao(regiao.getId());
        return usuarioJson(usuario);
    }

    @PostMapping("/auth/recuperar-senha")
    public Map<String, String> recuperar(@RequestBody Map<String, String> body) {
        return Map.of("message", "Se o e-mail estiver cadastrado, enviaremos o link de recuperação.");
    }

    @PutMapping("/usuarios/me")
    public Map<String, Object> atualizarPerfil(@RequestBody Map<String, Object> body,
                                                HttpSession session) {
        Usuario usuario = usuarioAtual(session);
        if (body.get("nome") != null) usuario.setNome(body.get("nome").toString());
        if (body.get("email") != null) usuario.setEmail(body.get("email").toString());
        if (body.get("localizacao") != null) {
            usuario.setLocalizacao(body.get("localizacao").toString());
        }
        if (body.get("senha") != null) {
            usuario.setSenhaHash(encoder.encode(body.get("senha").toString()));
        }
        usuario = usuarios.save(usuario);
        return usuarioJson(usuario);
    }

    public Usuario usuarioAtual(HttpSession session) {
        Object id = session.getAttribute("usuarioId");
        if (id == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Faça login novamente");
        return usuarios.findById(((Number) id).longValue())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));
    }

    private Map<String, Object> usuarioJson(Usuario usuario) {
        Map<String, Object> json = new java.util.LinkedHashMap<>();
        json.put("id", usuario.getId());
        json.put("nome", usuario.getNome());
        json.put("email", usuario.getEmail());
        json.put("localizacao", usuario.getLocalizacao() == null ? "" : usuario.getLocalizacao());
        json.put("regiao_id", usuario.getRegiaoId());
        return json;
    }
}
