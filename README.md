# 🅿️ Sistema de Controle de Estacionamento

Developer: Guilherme Vieira Lima

Sistema de gerenciamento de vagas de estacionamento desenvolvido em Java, com persistência em banco de dados MySQL. Permite cadastrar, consultar, realocar e remover veículos de forma organizada, associando cada veículo ao seu proprietário por meio de um modelo orientado a objetos com herança, composição e reutilização de código.

---

## 📋 Índice

- [Funcionalidades](#-funcionalidades)
- [Tecnologias](#-tecnologias)
- [Estrutura do Projeto](#-estrutura-do-projeto)
- [Configuração e Execução](#-configuração-e-execução)
- [Banco de Dados](#-banco-de-dados)
- [Arquitetura e Design](#-arquitetura-e-design)
- [Documentação das Classes](#-documentação-das-classes)

---

## ✅ Funcionalidades

- Cadastrar veículos com dados do proprietário e atribuir a uma vaga
- Listar todos os veículos estacionados com nome do cliente, placa e vaga
- Realocar um veículo para outra vaga disponível
- Remover um veículo do estacionamento pelo CPF do proprietário
- Exibir vagas livres e ocupadas em tempo real
- Reutilizar cadastro de cliente caso o CPF já exista no sistema

---

## 🛠️ Tecnologias

| Tecnologia     | Versão   | Uso                        |
|----------------|----------|----------------------------|
| Java           | 17+      | Linguagem principal        |
| MySQL          | 8.0+     | Banco de dados relacional  |
| JDBC           | —        | Conexão com o banco        |
| Maven          | 3.8+     | Gerenciamento de dependências |

---

## 📁 Estrutura do Projeto

```
controle_de_estacionamento/
├── src/
│   └── main/
│       └── java/
│           └── br/com/estacionamento/
│               ├── Main.java
│               ├── dao/
│               │   ├── DAO.java              # Interface genérica
│               │   └── BaseDAO.java          # Classe abstrata de infraestrutura
│               ├── cliente/
│               │   ├── Cliente.java
│               │   └── ClienteDAO.java
│               ├── veiculo/
│               │   ├── Veiculo.java
│               │   └── VeiculoDAO.java
│               ├── estacionamento/
│               │   ├── Estacionamento.java
│               │   └── EstacionamentoDAO.java
│               ├── service/
│               │   └── EstacionamentoService.java
│               ├── menu/
│               │   └── Menu.java
│               └── util/
│                   └── Conexao.java
└── pom.xml
```

---

## ⚙️ Configuração e Execução

### Pré-requisitos

- Java 17 ou superior
- MySQL 8.0 ou superior
- Maven 3.8 ou superior

### 1. Clone o repositório

```bash
git clone https://github.com/seu-usuario/controle-de-estacionamento.git
cd controle-de-estacionamento
```

### 2. Configure o banco de dados

Execute o script SQL da seção [Banco de Dados](#-banco-de-dados) no seu MySQL.

Em seguida, edite as credenciais em `Conexao.java`:

```java
private static final String URL      = "jdbc:mysql://localhost:3306/estacionamento";
private static final String USER     = "seu_usuario";
private static final String PASSWORD = "sua_senha";
```

### 3. Compile e execute

```bash
mvn compile
mvn exec:java -Dexec.mainClass="br.com.estacionamento.Main"
```

---

## 🗄️ Banco de Dados

Execute os comandos abaixo para criar o schema e as tabelas:

```sql
CREATE DATABASE IF NOT EXISTS estacionamento;
USE estacionamento;

CREATE TABLE Cliente (
    cpf  VARCHAR(14) NOT NULL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL
);

CREATE TABLE Veiculo (
    placa       VARCHAR(10)  NOT NULL PRIMARY KEY,
    marca       VARCHAR(50)  NOT NULL,
    modelo      VARCHAR(50)  NOT NULL,
    tipo        VARCHAR(30)  NOT NULL,
    cpf_cliente VARCHAR(14)  NOT NULL,
    FOREIGN KEY (cpf_cliente) REFERENCES Cliente(cpf) ON DELETE CASCADE
);

CREATE TABLE Estacionamento (
    vaga         INT          NOT NULL PRIMARY KEY,
    placa        VARCHAR(10)  NOT NULL,
    data_entrada DATETIME     NOT NULL,
    FOREIGN KEY (placa) REFERENCES Veiculo(placa) ON DELETE CASCADE
);
```

### Relacionamentos

```
Cliente ──< Veiculo ──< Estacionamento
 (cpf)      (placa)       (vaga)
```

---

## 🏗️ Arquitetura e Design

### Padrões aplicados

**Composição** — `Veiculo` possui um objeto `Cliente` internamente. O CPF do proprietário é acessado via `veiculo.getCpfCliente()`, que delega para `cliente.getCpf()`, sem nenhuma variável duplicada.

**Herança + Interface** — todos os DAOs seguem a mesma hierarquia:

```
      «interface»
        DAO<T>
       salvar(T)
       buscar(String)
           ▲
           │ implements
      BaseDAO  (abstract)
    ┌──────────────────────┐
    │ executar()           │  INSERT / UPDATE / DELETE
    │ consultar()          │  SELECT → objeto único
    │ consultarLista()     │  SELECT → List<T>
    │ consultarListaComParam│ SELECT com parâmetros → List<T>
    │ existe()             │  SELECT 1 → boolean
    └──────────────────────┘
           ▲
    ┌──────┼──────┐
    │      │      │
ClienteDAO VeiculoDAO EstacionamentoDAO
```

**Camadas (Service / DAO / Model)** — o `Menu` só lida com entrada e saída. A lógica de negócio fica no `EstacionamentoService`. O acesso ao banco fica exclusivamente nos DAOs.

---

## 📚 Documentação das Classes

### `DAO<T>` — `dao/DAO.java`

Interface genérica que define o contrato mínimo para todos os DAOs.

| Método | Descrição |
|--------|-----------|
| `salvar(T obj)` | Persiste um objeto no banco de dados |
| `buscar(String chave)` | Busca e retorna um objeto pela chave primária |

---

### `BaseDAO` — `dao/BaseDAO.java`

Classe abstrata que centraliza toda a infraestrutura de acesso ao banco. Elimina a repetição de blocos `try/catch/Connection` nos DAOs filhos. Utiliza duas interfaces funcionais internas para receber lambdas: `ConfiguradorStmt` (configura parâmetros do `PreparedStatement`) e `MapeadorResultSet<T>` (converte uma linha do `ResultSet` em objeto).

| Método | Visibilidade | Descrição |
|--------|-------------|-----------|
| `executar(sql, configurador)` | `protected` | Executa INSERT, UPDATE ou DELETE. Retorna `true` se ao menos uma linha foi afetada |
| `consultar(sql, configurador, mapeador)` | `protected` | Executa SELECT e retorna um único objeto mapeado, ou `null` se não encontrado |
| `consultarLista(sql, mapeador)` | `protected` | Executa SELECT sem parâmetros e retorna `List<T>` |
| `consultarListaComParam(sql, configurador, mapeador)` | `protected` | Executa SELECT com parâmetros e retorna `List<T>` |
| `existe(sql, configurador)` | `protected` | Executa `SELECT 1 WHERE ...` e retorna `boolean` |

---

### `Cliente` — `cliente/Cliente.java`

Modelo que representa o proprietário do veículo.

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `cpf` | `String` | CPF do cliente — chave primária |
| `nome` | `String` | Nome completo |

---

### `ClienteDAO` — `cliente/ClienteDAO.java`

Estende `BaseDAO` e implementa `DAO<Cliente>`. Gerencia a persistência de clientes.

| Método | Descrição |
|--------|-----------|
| `salvar(Cliente)` | Insere um novo cliente no banco |
| `buscar(String cpf)` | Retorna um `Cliente` pelo CPF, ou `null` se não encontrado |
| `existePorCpf(String cpf)` | Verifica se um CPF já está cadastrado |
| `atualizar(String cpf, String nome)` | Atualiza o nome de um cliente existente |
| `deletar(String cpf)` | Remove o cliente e, por cascata, seu veículo e registro de vaga |
| `buscarDadosCompletos(String cpf, String placa)` | Retorna uma string formatada com nome, placa, marca, modelo e vaga atual via JOIN entre as três tabelas |

---

### `Veiculo` — `veiculo/Veiculo.java`

Modelo que representa um veículo. Aplica **composição** com `Cliente` — o objeto cliente é mantido internamente, e o CPF é obtido por delegação.

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `placa` | `String` | Placa do veículo — chave primária |
| `marca` | `String` | Marca (ex: Honda, Toyota) |
| `modelo` | `String` | Modelo (ex: Civic, Corolla) |
| `tipo` | `String` | Tipo (ex: Carro, Moto) |
| `cliente` | `Cliente` | Objeto do proprietário — composição |

| Método | Descrição |
|--------|-----------|
| `getCpfCliente()` | Atalho de composição: retorna `cliente.getCpf()` sem expor o objeto interno |
| `getCliente()` | Retorna o objeto `Cliente` completo |

---

### `VeiculoDAO` — `veiculo/VeiculoDAO.java`

Estende `BaseDAO` e implementa `DAO<Veiculo>`. Gerencia a persistência de veículos.

| Método | Descrição |
|--------|-----------|
| `salvar(Veiculo)` | Insere um novo veículo vinculado ao CPF do cliente (via composição) |
| `buscar(String placa)` | Retorna um `Veiculo` pela placa, já com o objeto `Cliente` montado via JOIN |
| `atualizar(String placa, String marca, String modelo)` | Atualiza marca e modelo de um veículo existente |

---

### `Estacionamento` — `estacionamento/Estacionamento.java`

Modelo que representa a ocupação de uma vaga.

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `vaga` | `int` | Número da vaga |
| `placa` | `String` | Placa do veículo estacionado |
| `entrada` | `LocalDateTime` | Data e hora de entrada (preenchida automaticamente) |

---

### `EstacionamentoDAO` — `estacionamento/EstacionamentoDAO.java`

Estende `BaseDAO` e implementa `DAO<Estacionamento>`. Gerencia a ocupação das vagas.

| Método | Descrição |
|--------|-----------|
| `salvar(Estacionamento)` | Registra um veículo em uma vaga |
| `buscar(String placa)` | Retorna o registro de estacionamento pela placa |
| `vagasOcupadas()` | Retorna `List<Integer>` com todos os números de vagas ocupadas |
| `vagaOcupada(int vaga)` | Verifica se uma vaga específica está ocupada |
| `atualizarVaga(String placa, int novaVaga)` | Altera o número da vaga de um veículo |
| `listarCompleto()` | Imprime todos os registros formatados com nome, placa, modelo e vaga via JOIN |

---

### `EstacionamentoService` — `service/EstacionamentoService.java`

Camada de negócio. Orquestra os três DAOs e garante a integridade das operações (ex: não cria cliente duplicado, não aloca vaga já ocupada).

| Método | Descrição |
|--------|-----------|
| `adicionar(nome, cpf, placa, marca, modelo, tipo, vaga)` | Fluxo completo de entrada: busca ou cria o cliente, cria o veículo por composição e registra a vaga |
| `realocarVeiculo(String placa, int novaVaga)` | Valida disponibilidade e atualiza a vaga do veículo |
| `existeCliente(String cpf)` | Verifica se um CPF está cadastrado |
| `vagaOcupada(int vaga)` | Verifica disponibilidade de uma vaga |
| `vagasOcupadas()` | Retorna a lista de vagas ocupadas |
| `buscarDadosVeiculo(String cpf, String placa)` | Retorna os dados formatados de um veículo e seu proprietário |
| `remover(String cpf)` | Remove o cliente e todos os seus registros associados |
| `exibirVagas()` | Delega a listagem completa ao `EstacionamentoDAO` |

---

### `Menu` — `menu/Menu.java`

Responsável exclusivamente pela interface com o usuário via terminal. Não contém lógica de negócio — toda operação é delegada ao `EstacionamentoService`.

| Método | Descrição |
|--------|-----------|
| `exibirMenu()` | Imprime as opções disponíveis no terminal |
| `lerOpcao()` | Lê e retorna a opção digitada pelo usuário |
| `processarOpcao(int op)` | Direciona para o método correto com base na opção escolhida |
| `adicionarVeiculo()` | Coleta todos os dados necessários e chama `service.adicionar()` |
| `editarVeiculo()` | Valida CPF, exibe dados atuais e solicita nova vaga para realocar |
| `removerVeiculo()` | Solicita CPF e chama `service.remover()` |
| `exibirVagas(int total)` | Exibe um resumo visual com vagas livres e ocupadas |

---

### `Conexao` — `util/Conexao.java`

Utilitário de conexão com o banco. Centraliza a URL, usuário e senha do MySQL.

| Método | Descrição |
|--------|-----------|
| `conectar()` | Abre e retorna uma nova `Connection` JDBC. Lança `RuntimeException` em caso de falha |

---

### `Main` — `Main.java`

Ponto de entrada da aplicação. Executa o loop principal do menu até que o usuário escolha sair.

---

## 🤝 Contribuindo

1. Faça um fork do projeto
2. Crie uma branch para sua feature: `git checkout -b feature/minha-feature`
3. Faça commit das alterações: `git commit -m 'feat: adiciona minha feature'`
4. Envie para o repositório remoto: `git push origin feature/minha-feature`
5. Abra um Pull Request

---

## 📄 Licença

Este projeto está sob a licença MIT. Consulte o arquivo [LICENSE](LICENSE) para mais detalhes.
