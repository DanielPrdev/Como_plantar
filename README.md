# 🌱 O Que Planta?

> Descubra **o que plantar, onde você mora e em qual mês** — recomendações de plantas baseadas no clima e no solo da sua cidade.

O **O Que Planta?** é uma aplicação web que cruza o clima mensal e as características do solo do município do usuário com as necessidades de cada planta (temperatura, água, sol e solo) e mostra as melhores opções para plantar naquele mês, seja em vaso, varanda, quintal ou jardim.

---

## ✨ Funcionalidades

- 🔐 **Cadastro, login e recuperação de senha** (senhas protegidas com BCrypt)
- 📍 **Escolha de localização por UF e município**, usando a lista oficial do IBGE
- 🌦️ **Clima e solo automáticos**: ao escolher uma cidade nova, o sistema busca o clima mensal e as características do solo e guarda no banco
- 📅 **Calendário de plantio ("O que plantar?")**: ranking de plantas por mês e por ambiente (vaso, varanda, quintal ou jardim), com nota de adequação
- 🧮 **Motor de recomendação** com pesos configuráveis (clima, água, sol e solo)
- 🌿 **Catálogo de plantas** com descrição, cuidados, dificuldade, toxicidade e se é comestível
- 🪴 **Meus plantios**: registre, edite e remova o que você está plantando
- ⭐ **Avaliações e FAQ** por planta
- 🖼️ **Fotos das plantas** carregadas de fontes públicas (iNaturalist e Wikipédia)
- 🎨 Interface responsiva em estilo **Bauhaus geométrico**

## 🧠 Como funciona a recomendação

Para cada planta, o back-end calcula uma nota de 0 a 100 combinando quatro critérios:

| Critério | Peso padrão |
|----------|-------------|
| Clima (temperatura do mês) | 0,35 |
| Solo (fertilidade, pH, drenagem) | 0,25 |
| Água (chuva x necessidade) | 0,20 |
| Sol (horas de sol x necessidade) | 0,20 |

A nota define a classificação: **ótima** (≥ 75), **boa** (≥ 55), **com cuidados** (≥ 40) ou **não recomendada**.
Pesos e limites ficam em `application.properties` (`recomendacao.*`), então dá para ajustar sem mexer no código.

## 🛠️ Tecnologias

**Back-end**
- Java 17
- Spring Boot 4 (Web MVC, Data JPA, Security, Thymeleaf)
- MySQL + Hibernate/JPA
- Maven

**Front-end**
- HTML, CSS e JavaScript puro (sem frameworks)

**Fontes de dados externas**
- [IBGE – API de Localidades](https://servicodados.ibge.gov.br/api/docs/localidades) (UFs e municípios)
- [Open-Meteo](https://open-meteo.com/) (clima)
- [SoilGrids](https://soilgrids.org/) (solo)
- iNaturalist e Wikipédia (imagens)

## 🚀 Como rodar

### Pré-requisitos
- JDK 17+
- MySQL 8+
- Acesso à internet (para buscar clima, solo e localidades)

### Passo a passo

1. **Clone o repositório**
   ```bash
   git clone https://github.com/DanielPrdev/Como_plantar.git
   cd Como_plantar
   ```

2. **Crie o banco de dados** executando o script de estrutura no MySQL:
   ```bash
   mysql -u root -p < sql/oqueplanta.sql
   ```

3. **Configure a conexão** em `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/oqueplanta?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC
   spring.datasource.username=SEU_USUARIO
   spring.datasource.password=SUA_SENHA
   ```

4. **Rode a aplicação**
   ```bash
   ./mvnw spring-boot:run
   ```
   No Windows: `mvnw.cmd spring-boot:run`

5. **Acesse** [http://localhost:8081](http://localhost:8081)

> Na primeira execução, se a tabela de plantas estiver vazia, o sistema carrega o catálogo inicial automaticamente (`src/main/resources/seed`).

## 📁 Estrutura do projeto

```
plantas/
├── sql/                          # Scripts do banco (estrutura e dados)
├── src/main/java/com/example/plantas/
│   ├── config/                   # Segurança e carga inicial de dados
│   ├── controller/               # API REST e páginas
│   ├── entity/                   # Entidades JPA
│   ├── repository/               # Acesso a dados
│   └── service/                  # Regras de negócio (recomendador, clima, solo, IBGE, imagens)
└── src/main/resources/
    ├── seed/                     # Catálogo inicial de plantas
    ├── static/                   # style.css e script.js
    └── templates/                # index.html (login/cadastro) e dashboard.html
```

## 🔌 Principais endpoints

| Método | Rota | Descrição |
|--------|------|-----------|
| `POST` | `/api/usuarios` | Cadastro de usuário |
| `POST` | `/api/auth/login` | Login |
| `PUT` | `/api/usuarios/me/regiao` | Define a cidade do usuário |
| `GET` | `/api/localidades/ufs` · `/municipios` | UFs e municípios (IBGE) |
| `GET` | `/api/regioes/me` | Clima e solo da região do usuário |
| `GET` | `/api/recomendacoes?mes=&ambiente=` | Plantas recomendadas |
| `GET` | `/api/plantas` · `/api/plantas/{id}` | Catálogo de plantas |
| `GET/POST/PUT/DELETE` | `/api/plantios` | Meus plantios |
| `GET/PUT` | `/api/avaliacoes` | Avaliações de plantas |

## 🗺️ Próximos passos

- [ ] Melhorar o carregamento e a precisão das imagens das plantas
- [ ] Autenticação com sessão/JWT e restrição das rotas
- [ ] Mais plantas no catálogo
- [ ] Testes automatizados para o motor de recomendação
- [ ] Deploy online

## 👨‍💻 Autor

**Daniel Prado**
Estudante de Análise e Desenvolvimento de Sistemas

[![GitHub](https://img.shields.io/badge/GitHub-DanielPrdev-181717?logo=github)](https://github.com/DanielPrdev)
