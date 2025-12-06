# DDD Example - Spring Boot Project

## 📋 Descrição
Projeto base em Spring Boot para exemplos de Domain Driven Design (DDD) no MBA de Engenharia de Software.

Este é um projeto **educacional** que demonstra a implementação de DDD com:
- Modelagem estratégica (Bounded Contexts, Context Map, Linguagem Ubíqua)
- Modelagem tática (Aggregates, Entities, Value Objects, Services, Repositories)
- Banco de dados H2 em memória
- Gateway de pagamento mockado
- Dados de exemplo pré-carregados

## 🛠️ Tecnologias
- **Java**: 17
- **Spring Boot**: 3.2.0
- **Spring Data JPA**: Persistência e repositórios
- **H2 Database**: Banco de dados em memória (para exemplos)
- **Maven**: Gerenciamento de dependências
- **Lombok**: Redução de boilerplate (opcional)
- **Arquitetura**: Domain Driven Design (DDD)

## 📁 Estrutura do Projeto

O projeto segue a estrutura de DDD com três Bounded Contexts:

```
src/main/java/com/mba/ddd/
├── customer/      # Contexto de Cliente
├── checkout/      # Contexto de Compra  
└── payment/       # Contexto de Pagamento
```

Cada contexto é organizado em camadas:
- **domain**: Entidades, Value Objects, Services e Repositories
- **application**: Use Cases e DTOs
- **infrastructure**: Configurações, Data Loaders e Mocks
- **presentation**: Controllers REST e DTOs de API

Consulte `.github/instructions/DEVELOPMENT_GUIDELINES.instructions.md` para detalhes completos.

## 🚀 Como Executar

### Pré-requisitos
- Java 17 ou superior
- Maven 3.6+ instalado

### Compilar o projeto
```bash
mvn clean compile
```

### Executar a aplicação
```bash
mvn spring-boot:run
```

A aplicação iniciará em `http://localhost:8080`

### Acessar o Console H2
Durante a execução, acesse o console do banco H2:
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:ddddb`
- Username: `sa`
- Password: (deixe em branco)

### Executar os testes
```bash
mvn test
```

## 📚 Documentação

### Modelagem DDD
Consulte `.github/instructions/DDD_MODELING.instructions.md` para:
- Linguagem Ubíqua
- Bounded Contexts
- Context Map
- Invariantes de negócio
- Definições de Entities, Aggregates, Value Objects, etc.

### Guidelines de Desenvolvimento
Consulte `.github/instructions/DEVELOPMENT_GUIDELINES.instructions.md` para:
- Estrutura detalhada de código
- Exemplos de implementação
- Boas práticas DDD + Spring Boot
- Padrões de nomenclatura
- Ordem de implementação

## 🎯 Princípios DDD Implementados

### Modelagem Estratégica
- **Bounded Contexts**: Customer, Checkout, Payment
- **Context Map**: Mapeamento de dependências entre contextos
- **Linguagem Ubíqua**: Termos do domínio refletidos no código

### Modelagem Tática
- **Entities**: Objetos com identidade (Customer, Payment, Purchase)
- **Value Objects**: Objetos imutáveis (CPF, Money, PaymentMethod)
- **Aggregates**: Clusters com raiz (Payment Aggregate protege invariantes)
- **Domain Services**: Lógica que não pertence a entidades
- **Repositories**: Persistência via Spring Data JPA
- **Use Cases**: Orquestração de lógica de aplicação

## 💾 Banco de Dados H2

O projeto usa H2 em memória para facilitar exemplos:
- ✅ Banco é **recriado** a cada inicialização (`create-drop`)
- ✅ Dados de exemplo são **automaticamente carregados** via DataLoaders
- ✅ Console H2 disponível em `/h2-console` para visualização
- ⚠️ Todos os dados são **perdidos** ao parar a aplicação

### Dados de Exemplo
Ao iniciar, a aplicação carrega automaticamente:
- **Clientes**: João Silva, Maria Santos
- **Produtos**: (a serem implementados nos DataLoaders)
- **Pagamentos**: (via testes e uso da API)

## 🔌 Mock Gateway

O projeto inclui um `MockPaymentGateway` que simula um gateway de pagamento:
- Taxa de aprovação: 90% (configurável via `application.yml`)
- Delay simulado de rede: 500ms
- Logs detalhados para debugging
- Códigos de autorização gerados automaticamente

## 🧪 Testes

O projeto suporta três tipos de testes:
- **Testes Unitários**: Domain logic (Entities, Value Objects, Aggregates)
- **Testes de Integração**: Repositories com `@DataJpaTest`
- **Testes de API**: Controllers com `@SpringBootTest`

## 👨‍🏫 Objetivo Pedagógico

Este é um projeto educacional criado para demonstrar a aplicação prática dos conceitos de DDD em um contexto de MBA de Engenharia de Software.

**Caso de uso**: Sistema de pagamento onde um cliente realiza um pagamento para uma compra, e o pagamento só pode ser confirmado quando o valor for válido e o método de pagamento estiver autorizado.

## 📝 Próximos Passos

Para implementar novas features, siga o checklist em `DEVELOPMENT_GUIDELINES.instructions.md`:
1. Criar Value Objects com validações
2. Criar Entities com anotações JPA
3. Implementar Aggregates com proteção de invariantes
4. Criar Repositories estendendo JpaRepository
5. Implementar Use Cases
6. Criar Controllers REST
7. Adicionar testes

## 🤝 Contribuindo

Este é um projeto educacional. Sinta-se livre para:
- Adicionar novos bounded contexts
- Implementar novos use cases
- Melhorar a modelagem DDD
- Adicionar testes

Sempre seguindo os princípios DDD documentados nas instruções!
