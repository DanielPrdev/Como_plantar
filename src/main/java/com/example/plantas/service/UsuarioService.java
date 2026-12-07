package com.example.plantas.service;

import com.example.plantas.entity.Regiao;
import com.example.plantas.entity.Usuario;
import com.example.plantas.repository.RegiaoRepository;
import com.example.plantas.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final RegiaoRepository regiaoRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, RegiaoRepository regiaoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.regiaoRepository = regiaoRepository;
    }

    public Regiao resolverRegiao(Usuario usuario) {
        if (usuario.getRegiaoId() != null) {
            return regiaoRepository.findById(usuario.getRegiaoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Ainda não temos dados para a sua região"));
        }

        if (usuario.getLocalizacao() != null && !usuario.getLocalizacao().isBlank()) {
            String localizacao = normalizar(usuario.getLocalizacao());
            for (Regiao regiao : regiaoRepository.findAll()) {
                String cidadeUf = normalizar(regiao.getCidade() + ", " + regiao.getUf());
                if (localizacao.equals(cidadeUf)) {
                    usuario.setRegiaoId(regiao.getId());
                    usuarioRepository.save(usuario);
                    return regiao;
                }
            }
        }

        if (usuario.getLatitude() != null && usuario.getLongitude() != null) {
            Regiao maisProxima = null;
            double melhorDistancia = Double.MAX_VALUE;
            for (Regiao regiao : regiaoRepository.findAll()) {
                if (regiao.getLatitude() == null || regiao.getLongitude() == null) continue;
                double dlat = regiao.getLatitude().doubleValue() - usuario.getLatitude().doubleValue();
                double dlon = regiao.getLongitude().doubleValue() - usuario.getLongitude().doubleValue();
                double distancia = dlat * dlat + dlon * dlon;
                if (distancia < melhorDistancia) {
                    melhorDistancia = distancia;
                    maisProxima = regiao;
                }
            }
            if (maisProxima != null) {
                usuario.setRegiaoId(maisProxima.getId());
                usuarioRepository.save(usuario);
                return maisProxima;
            }
        }

        throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
            "Ainda não temos dados para a sua região");
    }

    private String normalizar(String texto) {
        return java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toLowerCase(java.util.Locale.ROOT);
    }

    public void definirLocalizacao(Usuario usuario, BigDecimal latitude, BigDecimal longitude) {
        usuario.setLatitude(latitude);
        usuario.setLongitude(longitude);
    }
}
