# AveTrack - Testes unitários

Este módulo contém a implementação inicial dos testes unitários do AveTrack. Os
cenários foram derivados do documento `Casos de Testes.docx.pdf` e organizados
por caso de uso da camada de aplicação.

## Tecnologias

- Java 17
- Maven
- JUnit 5.11.4
- Mockito 5.22.0
- AssertJ 3.27.7
- Maven Surefire Plugin 3.5.2

As dependências de teste estão declaradas com escopo `test` no `pom.xml`, não
sendo incluídas no artefato final da aplicação.

## Organização

```text
src/
|-- main/java/com/avetrack/
|   |-- application/   Casos de uso e objetos de resultado
|   |-- domain/        Entidades e regras de domínio
|   `-- port/          Contratos de repositórios e gateways
`-- test/java/com/avetrack/application/
    |-- AutenticacaoUseCaseTest.java
    |-- CadastroInsumoUseCaseTest.java
    `-- CadastroLoteUseCaseTest.java
```

Os repositórios e gateways são representados por interfaces na pasta `port`.
Nos testes, essas interfaces são substituídas por mocks para que cada caso de
uso seja verificado isoladamente, sem banco de dados ou serviço externo.

## Estratégia TDD

O desenvolvimento segue o ciclo TDD:

1. **RED:** o teste é escrito a partir da regra de negócio e falha porque o
   comportamento ainda não existe.
2. **GREEN:** implementa-se o mínimo necessário para satisfazer o contrato do
   teste.
3. **REFACTOR:** o código pode ser reorganizado sem alterar o comportamento já
   protegido pelos testes.

Cada método utiliza a estrutura AAA:

- **Arrange:** cria os dados e configura os mocks.
- **Act:** executa o comportamento testado.
- **Assert:** verifica o resultado, as exceções e as interações.

Nos cenários de exceção, Act e Assert aparecem no mesmo bloco porque o AssertJ
recebe a chamada testada por meio de uma expressão lambda.

## Autenticação

Arquivo: `AutenticacaoUseCaseTest.java`

### Autenticação e redirecionamento

`deveAutenticarUsuarioERedirecionarParaPainelDoPerfil` configura um usuário com
perfil `GESTOR`, valida sua senha e simula a abertura da sessão. O teste confirma:

- nome do usuário autenticado;
- painel de destino `/painel/gestor`;
- token de sessão `token-123`;
- chamada ao `SessionGateway`.

### Rejeição de credenciais

`naoDeveAutenticarUsuarioERedirecionarParaPainelDoPerfil` usa uma senha inválida
e verifica:

- lançamento de `IllegalArgumentException`;
- mensagem genérica de credenciais inválidas;
- incremento do contador de falhas;
- persistência do novo estado do usuário;
- ausência de abertura de sessão.

### Bloqueio após cinco falhas

`deveBloquearLoginAposCincoTentativasFalhasConsecutivas` executa cinco tentativas
com senha inválida. As quatro primeiras produzem erro de credenciais e a quinta
bloqueia a conta por 15 minutos. Nenhuma sessão pode ser aberta.

### Expiração da sessão

`deveConsiderarSessaoExpiradaAposInatividadeDeTrintaMinutos` testa diretamente
a entidade `SessaoUsuario`. Uma consulta após 31 minutos retorna sessão expirada,
enquanto uma consulta após 29 minutos ainda retorna sessão válida.

**Estado atual:** GREEN. As classes de aplicação, domínio e portas necessárias
estão implementadas.

## Cadastro de insumos

Arquivo: `CadastroInsumoUseCaseTest.java`

### Cadastro com sucesso

`testCadastroInsumoComSucesso` configura o repositório para informar que a
combinação `Ração + Alimento` está disponível. O objeto retornado deve preservar
nome, categoria, unidade, fornecedor, referência e nível mínimo.

### Rejeição de duplicidade

`testRejeicaoDuplicataInsumo` simula uma combinação de nome e categoria já
cadastrada. O caso de uso deve lançar `IllegalArgumentException` com a mensagem
prevista no documento e não deve chamar `save`.

### Chave composta

`testNomeECategoryDevemSerUnicosJuntos` confirma que nome e categoria são
repassados juntos ao repositório e permanecem inalterados no objeto criado.

**Estado atual:** GREEN. `CadastroInsumoUseCase`, `Insumo` e
`InsumoRepository` estão implementados.

## Cadastro de lotes

Arquivo: `CadastroLoteUseCaseTest.java`

### Cadastro e geração de código

`testCadastroLoteComSucesso` especifica que o lote deve manter espécie, raça e
quantidade inicial, além de receber automaticamente um código iniciado por
`LOT-`. Um `ArgumentCaptor` verifica o objeto enviado ao repositório.

### Unicidade do código

`testCodigoLoteEhAutoGerado` cadastra dois lotes com os mesmos dados e exige que
ambos os códigos usem o prefixo `LOT-`, mas sejam diferentes.

**Estado atual:** RED intencional. `CadastroLoteUseCase`, `Lote` e
`LoteRepository` ainda não foram implementados. Por isso, a suíte completa falha
na compilação de testes até a execução da etapa GREEN desse caso de uso.

## Execução

Pré-requisitos:

- JDK 17 ou superior;
- Maven 3.9 ou superior disponível no `PATH`.

Na pasta `avetrack`, execute:

```bash
mvn test
```

Para limpar os artefatos e executar novamente:

```bash
mvn clean test
```

Quando todos os casos de uso estiverem na etapa GREEN, o Surefire executará os
testes e produzirá os relatórios em:

```text
target/surefire-reports/
```

No estado atual, `mvn test` deve falhar durante `testCompile` devido às classes
de lote deliberadamente ausentes. Essa falha representa o estágio RED descrito
acima.

## Convenções adotadas

- Um arquivo de teste por caso de uso.
- Nomes de testes descrevem o comportamento ou preservam o identificador do
  método definido no documento de casos de teste.
- Datas fixas são usadas para manter os testes determinísticos.
- Dependências externas são simuladas com Mockito.
- Resultados e exceções são verificados com AssertJ.
- Cenários inválidos também verificam a ausência de efeitos colaterais.
