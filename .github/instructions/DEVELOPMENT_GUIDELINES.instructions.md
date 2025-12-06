# Development Guidelines - DDD with Spring Boot

Este documento define as diretrizes de desenvolvimento para implementação de Domain Driven Design (DDD) com Spring Boot, incluindo estrutura de código, boas práticas e padrões.

---

## 📁 Code Organization

### Estrutura de Pacotes por Bounded Context

```
src/main/java/com/mba/ddd/
├── customer/                           # Customer Bounded Context
│   ├── domain/                         # Camada de Domínio (Core)
│   │   ├── model/                      # Modelos de Domínio (Entities com JPA)
│   │   │   ├── Customer.java           # Aggregate Root (Entity + JPA)
│   │   │   ├── CustomerId.java         # Value Object (ID)
│   │   │   ├── CPF.java                # Value Object (Embeddable)
│   │   │   └── CustomerName.java       # Value Object (Embeddable)
│   │   ├── service/                    # Domain Services
│   │   │   └── CustomerValidationService.java
│   │   └── repository/                 # Repository Interfaces (JPA)
│   │       └── CustomerRepository.java # Extends JpaRepository
│   ├── application/                    # Camada de Aplicação (Use Cases)
│   │   ├── usecase/                    # Casos de Uso
│   │   │   ├── CreateCustomerUseCase.java
│   │   │   └── FindCustomerByCpfUseCase.java
│   │   └── dto/                        # DTOs de entrada/saída
│   │       ├── CreateCustomerRequest.java
│   │       └── CustomerResponse.java
│   ├── infrastructure/                 # Camada de Infraestrutura (Adapters)
│   │   ├── config/                     # Configurações
│   │   │   └── CustomerDataLoader.java # Dados de exemplo
│   │   └── gateway/                    # Mock de integrações externas
│   └── presentation/                   # Camada de Apresentação (REST API)
│       ├── controller/                 # Controllers REST
│       │   └── CustomerController.java
│       └── dto/                        # DTOs de API (Request/Response)
│           ├── CreateCustomerApiRequest.java
│           └── CustomerApiResponse.java
│
├── checkout/                           # Checkout Bounded Context
│   ├── domain/
│   │   ├── model/
│   │   │   ├── Purchase.java           # Aggregate Root (Entity + JPA)
│   │   │   ├── PurchaseId.java         # Value Object
│   │   │   ├── CartItem.java           # Entity (parte do Aggregate + JPA)
│   │   │   ├── Product.java            # Entity (Produto com estoque + JPA)
│   │   │   ├── Money.java              # Value Object (compartilhado, Embeddable)
│   │   │   ├── Quantity.java           # Value Object
│   │   │   └── Stock.java              # Value Object
│   │   ├── service/
│   │   │   ├── StockVerificationService.java
│   │   │   └── PriceCalculationService.java
│   │   └── repository/
│   │       ├── PurchaseRepository.java # Extends JpaRepository
│   │       └── ProductRepository.java  # Extends JpaRepository
│   ├── application/
│   │   ├── usecase/
│   │   │   ├── CreatePurchaseUseCase.java
│   │   │   └── AddItemToPurchaseUseCase.java
│   │   └── dto/
│   │       ├── CreatePurchaseRequest.java
│   │       └── PurchaseResponse.java
│   ├── infrastructure/
│   │   └── config/
│   │       └── ProductDataLoader.java  # Dados de exemplo (produtos e estoque)
│   └── presentation/
│       ├── controller/
│       │   └── PurchaseController.java
│       └── dto/
│           └── PurchaseApiResponse.java
│
└── payment/                            # Payment Bounded Context
    ├── domain/
    │   ├── model/
    │   │   ├── Payment.java            # Aggregate Root (Entity + JPA)
    │   │   ├── PaymentId.java          # Value Object
    │   │   ├── Money.java              # Value Object (compartilhado, Embeddable)
    │   │   ├── PaymentMethod.java      # Value Object (Enum)
    │   │   ├── PaymentStatus.java      # Value Object (Enum)
    │   │   ├── CustomerInfo.java       # Value Object (Embeddable)
    │   │   └── AuthorizationCode.java  # Value Object
    │   ├── service/
    │   │   ├── PaymentAuthorizationService.java
    │   │   └── PaymentConfirmationService.java
    │   └── repository/
    │       └── PaymentRepository.java  # Extends JpaRepository
    ├── application/
    │   ├── usecase/
    │   │   ├── ProcessPaymentUseCase.java
    │   │   └── ConfirmPaymentUseCase.java
    │   └── dto/
    │       ├── ProcessPaymentRequest.java
    │       └── PaymentResponse.java
    ├── infrastructure/
    │   ├── persistence/
    │   │   ├── PaymentRepositoryImpl.java
    │   │   ├── PaymentJpaRepository.java
    │   └── dto/
    │       ├── ProcessPaymentRequest.java
    │       └── PaymentResponse.java
    ├── infrastructure/
    │   ├── config/
    │   │   └── PaymentDataLoader.java  # Dados de exemplo
    │   └── gateway/                    # Mock de gateway de pagamento
    │       └── MockPaymentGateway.java
    └── presentation/
        ├── controller/
        │   └── PaymentController.java
        └── dto/
            └── PaymentApiResponse.java
```

---

## 🏗️ Estrutura das Camadas

### 1. Domain Layer (Camada de Domínio)
**Responsabilidade**: Contém a lógica de negócio pura com persistência JPA/Hibernate integrada.

#### **Model Package** (`domain/model/`)
- **Entities**: Classes com identidade única (podem ter anotações JPA/Hibernate)
- **Value Objects**: Classes imutáveis sem identidade (podem usar @Embeddable)
- **Aggregates**: Clusters de entidades com uma raiz
- **Domain Events**: Eventos de domínio (quando aplicável)

**Regras**:
- ✅ Anotações JPA/Hibernate são permitidas nas entidades (@Entity, @Table, @Id, etc.)
- ✅ Value Objects podem usar @Embeddable para serem incorporados nas entidades
- ✅ Proteger invariantes através de construtores e métodos
- ✅ Usar factory methods para criação complexa
- ✅ Value Objects devem ser imutáveis (`final` fields, sem setters)
- ✅ Validações de negócio dentro dos próprios objetos
- ⚠️ Hibernate requer construtor sem argumentos (pode ser protected)

#### **Service Package** (`domain/service/`)
- Domain Services para lógica que não pertence a nenhuma entidade específica
- Operações que envolvem múltiplos aggregates

**Regras**:
- ✅ Stateless (sem estado)
- ✅ Apenas lógica de domínio
- ✅ Pode injetar repositories e outros domain services

#### **Repository Package** (`domain/repository/`)
- Interfaces de repositório que estendem JpaRepository
- Definem contratos de persistência com Spring Data JPA

**Regras**:
- ✅ Estendem `JpaRepository<Entity, ID>`
- ✅ Trabalham com aggregate roots
- ✅ Spring Data JPA gera implementação automaticamente
- ✅ Métodos de query personalizados usando convenção de nomenclatura
- ✅ Sem necessidade de criar classes *RepositoryImpl

---

### 2. Application Layer (Camada de Aplicação)
**Responsabilidade**: Orquestração de casos de uso, coordenação entre domínio e infraestrutura.

#### **UseCase Package** (`application/usecase/`)
- Casos de uso da aplicação
- Orquestração de domain services e repositories
- Transações (quando necessário)

**Regras**:
- ✅ Um caso de uso por arquivo
- ✅ Nomeação clara: `CreateCustomerUseCase`, `ProcessPaymentUseCase`
- ✅ Anotação `@Service` do Spring
- ✅ Injeção de dependências via construtor
- ✅ Use `@Transactional` quando necessário

**Exemplo**:
```java
@Service
@RequiredArgsConstructor
public class CreateCustomerUseCase {
    private final CustomerRepository customerRepository;
    private final CustomerValidationService validationService;
    
    @Transactional
    public CustomerResponse execute(CreateCustomerRequest request) {
        // 1. Criar value objects
        CPF cpf = new CPF(request.cpf());
        CustomerName name = new CustomerName(request.name());
        
        // 2. Validar com domain service
        validationService.validateUniqueCpf(cpf);
        
        // 3. Criar aggregate
        Customer customer = Customer.create(CustomerId.generate(), name, cpf);
        
        // 4. Persistir
        customer = customerRepository.save(customer);
        
        // 5. Retornar DTO
        return CustomerResponse.from(customer);
    }
}
```

#### **DTO Package** (`application/dto/`)
- DTOs para entrada e saída de casos de uso
- Records do Java são ideais

**Regras**:
- ✅ Use Java Records
- ✅ Imutáveis
- ✅ Validações básicas (não de negócio)

---

### 3. Infrastructure Layer (Camada de Infraestrutura)
**Responsabilidade**: Implementação de detalhes técnicos (persistência, APIs externas, etc.).

#### **Persistence Package** (`infrastructure/persistence/`)

### 3. Infrastructure Layer (Camada de Infraestrutura)
**Responsabilidade**: Configurações, dados de exemplo e integrações externas mockadas.

#### **Config Package** (`infrastructure/config/`)
- Data Loaders para popular banco H2 com dados de exemplo
- Configurações específicas do contexto

**Regras**:
- ✅ Usar `@Component` ou `@Configuration`
- ✅ Implementar `CommandLineRunner` ou `ApplicationRunner` para carregar dados
- ✅ Dados de exemplo devem ser realistas e úteis para testes

#### **Gateway Package** (`infrastructure/gateway/`)
- Mocks de integrações externas (gateway de pagamento)
- Simular respostas de APIs externas

**Regras**:
- ✅ Usar `@Service` para mocks
- ✅ Simular comportamentos realistas (sucesso e falha)
- ✅ Logs para facilitar debugging

**Exemplo - JPA Repository (Spring Data JPA)**:
```java
@Repository
public interface CustomerRepository extends JpaRepository<Customer, String> {
    Optional<Customer> findByCpfValue(String cpf);
    boolean existsByCpfValue(String cpf);
}
```

**Entity com JPA (Domain Model)**:
```java
@Entity
@Table(name = "customers")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // Requerido pelo Hibernate
public class Customer {
    
    @Id
    private String id;
    
    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "name", nullable = false))
    private CustomerName name;
    
    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "cpf", nullable = false, unique = true))
    private CPF cpf;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    // Construtor privado - use factory methods
    private Customer(String id, CustomerName name, CPF cpf) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.name = Objects.requireNonNull(name, "Nome não pode ser nulo");
        this.cpf = Objects.requireNonNull(cpf, "CPF não pode ser nulo");
    }
    
    // Factory method para criação
    public static Customer create(String id, CustomerName name, CPF cpf) {
        return new Customer(id, name, cpf);
    }
    
    // Métodos de negócio
    public void updateName(CustomerName newName) {
        this.name = Objects.requireNonNull(newName, "Nome não pode ser nulo");
    }
}
```

**Value Object como Embeddable**:
```java
@Embeddable
public record CPF(String value) {
    
    public CPF {
        Objects.requireNonNull(value, "CPF não pode ser nulo");
        String cleaned = value.replaceAll("\\D", "");
        
        if (cleaned.length() != 11) {
            throw new IllegalArgumentException("CPF deve conter 11 dígitos");
        }
        
        if (!isValid(cleaned)) {
            throw new IllegalArgumentException("CPF inválido");
        }
        
        value = cleaned;
    }
    
    // Construtor sem argumentos para Hibernate
    public CPF() {
        this("00000000000"); // Valor padrão (nunca usado em produção)
    }
    
    private static boolean isValid(String cpf) {
        // Validação do CPF
        if (cpf.matches("(\\d)\\1{10}")) return false;
        
        int[] digits = cpf.chars().map(c -> c - '0').toArray();
        
        int sum1 = 0;
        for (int i = 0; i < 9; i++) {
            sum1 += digits[i] * (10 - i);
        }
        int digit1 = 11 - (sum1 % 11);
        if (digit1 >= 10) digit1 = 0;
        
        int sum2 = 0;
        for (int i = 0; i < 10; i++) {
            sum2 += digits[i] * (11 - i);
        }
        int digit2 = 11 - (sum2 % 11);
        if (digit2 >= 10) digit2 = 0;
        
        return digits[9] == digit1 && digits[10] == digit2;
    }
    
    public String formatted() {
        return value.substring(0, 3) + "." +
               value.substring(3, 6) + "." +
               value.substring(6, 9) + "-" +
               value.substring(9, 11);
    }
}
```

**Data Loader (Dados de Exemplo)**:
```java
@Component
@RequiredArgsConstructor
@Slf4j
public class CustomerDataLoader implements CommandLineRunner {
    
    private final CustomerRepository customerRepository;
    
    @Override
    public void run(String... args) {
        if (customerRepository.count() == 0) {
            log.info("Carregando dados de exemplo de clientes...");
            
            Customer customer1 = Customer.create(
                UUID.randomUUID().toString(),
                new CustomerName("João Silva"),
                new CPF("12345678901")
            );
            
            Customer customer2 = Customer.create(
                UUID.randomUUID().toString(),
                new CustomerName("Maria Santos"),
                new CPF("98765432109")
            );
            
            customerRepository.saveAll(List.of(customer1, customer2));
            log.info("Dados de exemplo carregados: {} clientes", customerRepository.count());
        }
    }
}
```

---

### 4. Presentation Layer (Camada de Apresentação)
**Responsabilidade**: Controllers REST, DTOs de API, validações de entrada.

#### **Controller Package** (`presentation/controller/`)

**Regras**:
- ✅ Anotação `@RestController`
- ✅ Um controller por aggregate root
- ✅ Validação de entrada com Bean Validation
- ✅ Tratamento de exceções
- ✅ Status HTTP apropriados

**Exemplo**:
```java
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {
    
    private final CreateCustomerUseCase createCustomerUseCase;
    private final FindCustomerByCpfUseCase findCustomerByCpfUseCase;
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerApiResponse create(@Valid @RequestBody CreateCustomerApiRequest request) {
        CreateCustomerRequest useCaseRequest = new CreateCustomerRequest(
            request.name(),
            request.cpf()
        );
        
        CustomerResponse response = createCustomerUseCase.execute(useCaseRequest);
        
        return CustomerApiResponse.from(response);
    }
    
    @GetMapping("/cpf/{cpf}")
    public CustomerApiResponse findByCpf(@PathVariable String cpf) {
        CustomerResponse response = findCustomerByCpfUseCase.execute(cpf);
        return CustomerApiResponse.from(response);
    }
}
```

#### **DTO Package** (`presentation/dto/`)
- DTOs específicos de API
- Validações com Bean Validation

**Exemplo**:
```java
public record CreateCustomerApiRequest(
    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 3, max = 100, message = "Nome deve ter entre 3 e 100 caracteres")
    String name,
    
    @NotBlank(message = "CPF é obrigatório")
    @Pattern(regexp = "\\d{11}", message = "CPF deve conter 11 dígitos")
    String cpf
) {}
```

---

## 🎯 Padrões DDD - Tactical Design

### 1. Entities (Entidades)

**Características**:
- Possuem identidade única
- Podem mudar de estado ao longo do tempo
- Igualdade baseada no ID

**Exemplo**:
```java
public class Customer {
    private final CustomerId id;
    private CustomerName name;
    private final CPF cpf;
    
    // Construtor privado - use factory methods
    private Customer(CustomerId id, CustomerName name, CPF cpf) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.name = Objects.requireNonNull(name, "Nome não pode ser nulo");
        this.cpf = Objects.requireNonNull(cpf, "CPF não pode ser nulo");
    }
    
    // Factory method para criação
    public static Customer create(CustomerId id, CustomerName name, CPF cpf) {
        return new Customer(id, name, cpf);
    }
    
    // Factory method para reconstrução (do banco)
    public static Customer reconstruct(CustomerId id, CustomerName name, CPF cpf) {
        return new Customer(id, name, cpf);
    }
    
    // Métodos de negócio
    public void updateName(CustomerName newName) {
        this.name = Objects.requireNonNull(newName, "Nome não pode ser nulo");
    }
    
    // Getters
    public CustomerId getId() { return id; }
    public CustomerName getName() { return name; }
    public CPF getCpf() { return cpf; }
    
    // Equals e HashCode baseados no ID
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer customer)) return false;
        return id.equals(customer.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
```

---

### 2. Value Objects (Objetos de Valor)

**Características**:
- Imutáveis
- Sem identidade
- Igualdade baseada em todos os atributos
- Encapsulam validações

**Exemplo - CPF**:
```java
public record CPF(String value) {
    
    public CPF {
        Objects.requireNonNull(value, "CPF não pode ser nulo");
        String cleaned = value.replaceAll("\\D", "");
        
        if (cleaned.length() != 11) {
            throw new IllegalArgumentException("CPF deve conter 11 dígitos");
        }
        
        if (!isValid(cleaned)) {
            throw new IllegalArgumentException("CPF inválido");
        }
        
        value = cleaned; // Normalizado
    }
    
    private static boolean isValid(String cpf) {
        // Implementar algoritmo de validação de CPF
        if (cpf.matches("(\\d)\\1{10}")) return false; // 111.111.111-11
        
        // Validação dos dígitos verificadores
        int[] digits = cpf.chars().map(c -> c - '0').toArray();
        
        int sum1 = 0;
        for (int i = 0; i < 9; i++) {
            sum1 += digits[i] * (10 - i);
        }
        int digit1 = 11 - (sum1 % 11);
        if (digit1 >= 10) digit1 = 0;
        
        int sum2 = 0;
        for (int i = 0; i < 10; i++) {
            sum2 += digits[i] * (11 - i);
        }
        int digit2 = 11 - (sum2 % 11);
        if (digit2 >= 10) digit2 = 0;
        
        return digits[9] == digit1 && digits[10] == digit2;
    }
    
    public String formatted() {
        return value.substring(0, 3) + "." +
               value.substring(3, 6) + "." +
               value.substring(6, 9) + "-" +
               value.substring(9, 11);
    }
}
```

**Exemplo - Money**:
```java
public record Money(BigDecimal amount, String currency) {
    
    public Money {
        Objects.requireNonNull(amount, "Valor não pode ser nulo");
        Objects.requireNonNull(currency, "Moeda não pode ser nula");
        
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor não pode ser negativo");
        }
        
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }
    
    public static Money of(BigDecimal amount, String currency) {
        return new Money(amount, currency);
    }
    
    public static Money ofBRL(BigDecimal amount) {
        return new Money(amount, "BRL");
    }
    
    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Moedas diferentes");
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }
    
    public boolean isGreaterThan(BigDecimal value) {
        return this.amount.compareTo(value) > 0;
    }
}
```

---

### 3. Aggregates & Aggregate Roots

**Características**:
- Aggregate Root é a entidade raiz que controla o acesso
- Protege invariantes do aggregate
- Transações devem ser por aggregate
- Repositories trabalham apenas com roots

**Exemplo - Payment Aggregate**:
```java
public class Payment {
    private final PaymentId id;
    private final Money amount;
    private final PaymentMethod method;
    private final CustomerInfo customerInfo;
    private PaymentStatus status;
    private AuthorizationCode authorizationCode;
    
    private Payment(PaymentId id, Money amount, PaymentMethod method, 
                    CustomerInfo customerInfo) {
        // Proteger invariantes
        this.id = Objects.requireNonNull(id);
        this.amount = Objects.requireNonNull(amount);
        this.method = Objects.requireNonNull(method);
        this.customerInfo = Objects.requireNonNull(customerInfo);
        this.status = PaymentStatus.PENDING;
        
        // Invariante: valor > 0
        if (!amount.isGreaterThan(BigDecimal.ZERO)) {
            throw new IllegalArgumentException("Valor do pagamento deve ser maior que zero");
        }
    }
    
    public static Payment create(PaymentId id, Money amount, PaymentMethod method,
                                 CustomerInfo customerInfo) {
        return new Payment(id, amount, method, customerInfo);
    }
    
    // Método de negócio que protege invariantes
    public void authorize(AuthorizationCode code) {
        // Invariante: só pode autorizar se estiver pendente
        if (this.status != PaymentStatus.PENDING) {
            throw new IllegalStateException("Pagamento só pode ser autorizado quando pendente");
        }
        
        // Invariante: método deve ser válido
        if (!method.isValid()) {
            throw new IllegalStateException("Método de pagamento inválido");
        }
        
        this.authorizationCode = Objects.requireNonNull(code);
        this.status = PaymentStatus.AUTHORIZED;
    }
    
    // Método de negócio que protege invariantes
    public void confirm() {
        // Invariante: só confirma se autorizado
        if (this.status != PaymentStatus.AUTHORIZED) {
            throw new IllegalStateException(
                "Pagamento só pode ser confirmado após autorização"
            );
        }
        
        this.status = PaymentStatus.CONFIRMED;
    }
    
    public void reject(String reason) {
        if (this.status == PaymentStatus.CONFIRMED) {
            throw new IllegalStateException("Pagamento confirmado não pode ser rejeitado");
        }
        
        this.status = PaymentStatus.REJECTED;
    }
    
    // Getters
    public PaymentId getId() { return id; }
    public Money getAmount() { return amount; }
    public PaymentMethod getMethod() { return method; }
    public CustomerInfo getCustomerInfo() { return customerInfo; }
    public PaymentStatus getStatus() { return status; }
    public Optional<AuthorizationCode> getAuthorizationCode() {
        return Optional.ofNullable(authorizationCode);
    }
    
    public boolean isConfirmed() {
        return status == PaymentStatus.CONFIRMED;
    }
}
```

---

### 4. Domain Services

**Quando usar**:
- Lógica de domínio que envolve múltiplas entidades
- Operações que não pertencem naturalmente a nenhum aggregate
- Integrações com sistemas externos (gateways)

**Exemplo**:
```java
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentAuthorizationService {
    
    private final MockPaymentGateway paymentGateway;
    
    public AuthorizationCode authorize(Payment payment) {
        // Validar pré-condições
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new IllegalStateException("Pagamento não está pendente");
        }
        
        log.info("Autorizando pagamento {} no gateway mock", payment.getId());
        
        // Comunicar com gateway mock
        AuthorizationResponse response = paymentGateway.authorize(
            payment.getAmount(),
            payment.getMethod(),
            payment.getCustomerInfo()
        );
        
        if (!response.isApproved()) {
            log.warn("Pagamento {} rejeitado pelo gateway", payment.getId());
            throw new PaymentAuthorizationException("Pagamento não autorizado: " + response.getReason());
        }
        
        log.info("Pagamento {} autorizado com código {}", payment.getId(), response.getCode());
        return new AuthorizationCode(response.getCode());
    }
}

// Mock Gateway
@Service
@Slf4j
public class MockPaymentGateway {
    
    private final Random random = new Random();
    
    public AuthorizationResponse authorize(Money amount, PaymentMethod method, CustomerInfo customerInfo) {
        log.info("[MOCK GATEWAY] Processando autorização de {} via {}", amount, method);
        
        // Simular delay de rede
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // 90% de aprovação, 10% de rejeição
        boolean approved = random.nextInt(100) < 90;
        
        if (approved) {
            String code = "AUTH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            log.info("[MOCK GATEWAY] Autorizado: {}", code);
            return new AuthorizationResponse(true, code, null);
        } else {
            log.warn("[MOCK GATEWAY] Rejeitado: Saldo insuficiente");
            return new AuthorizationResponse(false, null, "Saldo insuficiente");
        }
    }
}

record AuthorizationResponse(boolean approved, String code, String reason) {
    public boolean isApproved() {
        return approved;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getReason() {
        return reason;
    }
}
```

---

### 5. Repositories

**Repository Interface (Spring Data JPA)**:
```java
@Repository
public interface PaymentRepository extends JpaRepository<Payment, String> {
    
    Optional<Payment> findByPurchaseId(String purchaseId);
    
    List<Payment> findByCustomerInfoCpfValue(String cpf);
    
    List<Payment> findByStatus(PaymentStatus status);
    
    @Query("SELECT p FROM Payment p WHERE p.amount.amount > :minAmount")
    List<Payment> findPaymentsAboveAmount(@Param("minAmount") BigDecimal minAmount);
}
```

---

## 🎨 Naming Conventions

### Classes
- **Entities**: `Customer`, `Payment`, `Purchase`
- **Value Objects**: `CPF`, `Money`, `PaymentMethod`
- **Aggregates**: Mesmo nome da entidade raiz
- **Domain Services**: `{Action}Service` → `PaymentAuthorizationService`
- **Application Services/UseCases**: `{Action}UseCase` → `CreateCustomerUseCase`
- **Repositories**: `{Entity}Repository` → `CustomerRepository` (extends JpaRepository)
- **Controllers**: `{Entity}Controller` → `CustomerController`
- **DTOs**: `{Action}{Entity}Request/Response` → `CreateCustomerRequest`
- **Data Loaders**: `{Context}DataLoader` → `CustomerDataLoader`
- **Mock Services**: `Mock{Service}` → `MockPaymentGateway`

### Métodos
- **Factory methods**: `create()`, `of()`, `from()`
- **Reconstruction**: `reconstruct()`
- **Business methods**: verbos de negócio → `authorize()`, `confirm()`, `addItem()`
- **Query methods**: `findBy...()`, `getAll...()`, `is...()`, `has...()`

### Pacotes
- Sempre em minúsculo
- Singular quando representar conceito: `model`, `service`, `repository`
- Plural quando coleção: `entities` (se necessário separar)

---

## 🛡️ Design Principles & Best Practices

### 1. **Proteção de Invariantes**
```java
// ✅ BOM - Aggregate protege suas invariantes
public void addItem(CartItem item) {
    Objects.requireNonNull(item, "Item não pode ser nulo");
    
    // Invariante: estoque > 0
    if (!item.hasStock()) {
        throw new InsufficientStockException("Item sem estoque");
    }
    
    // Invariante: quantidade > 0
    if (!item.getQuantity().isPositive()) {
        throw new IllegalArgumentException("Quantidade deve ser positiva");
    }
    
    this.items.add(item);
}

// ❌ RUIM - Invariantes não protegidas
public void setItems(List<CartItem> items) {
    this.items = items; // Permite lista nula ou com itens inválidos
}
```

### 2. **Imutabilidade de Value Objects**
```java
// ✅ BOM - Value Object imutável com validação
public record CPF(String value) {
    public CPF {
        validate(value);
        value = normalize(value);
    }
}

// ❌ RUIM - Value Object mutável
public class CPF {
    private String value;
    public void setValue(String value) { this.value = value; }
}
```

### 3. **Encapsulamento**
```java
// ✅ BOM - Retorna cópia defensiva
public List<CartItem> getItems() {
    return Collections.unmodifiableList(items);
}

// ❌ RUIM - Expõe coleção mutável
public List<CartItem> getItems() {
    return items; // Permite modificação externa
}
```

### 4. **Factory Methods**
```java
// ✅ BOM - Factory methods descritivos
public static Money ofBRL(BigDecimal amount) {
    return new Money(amount, "BRL");
}

public static Customer create(CustomerId id, CustomerName name, CPF cpf) {
    return new Customer(id, name, cpf);
}

public static Customer reconstruct(CustomerId id, CustomerName name, CPF cpf) {
    return new Customer(id, name, cpf);
}
```

### 5. **Dependency Injection (Constructor Injection)**
```java
// ✅ BOM - Injeção via construtor (imutável)
@Service
@RequiredArgsConstructor
public class CreateCustomerUseCase {
    private final CustomerRepository customerRepository;
    private final CustomerValidationService validationService;
}

// ❌ RUIM - Field injection
@Service
public class CreateCustomerUseCase {
    @Autowired
    private CustomerRepository customerRepository;
}
```

### 6. **Clean Code - Métodos Pequenos e Focados**
```java
// ✅ BOM - Métodos pequenos, uma responsabilidade
public Payment processPayment(ProcessPaymentRequest request) {
    Payment payment = createPayment(request);
    AuthorizationCode code = authorizePayment(payment);
    payment.authorize(code);
    return paymentRepository.save(payment);
}

private Payment createPayment(ProcessPaymentRequest request) {
    Money amount = Money.ofBRL(request.amount());
    PaymentMethod method = PaymentMethod.valueOf(request.method());
    CustomerInfo customerInfo = new CustomerInfo(
        new CustomerName(request.customerName()),
        new CPF(request.customerCpf())
    );
    return Payment.create(PaymentId.generate(), amount, method, customerInfo);
}

private AuthorizationCode authorizePayment(Payment payment) {
    return authorizationService.authorize(payment);
}
```

### 7. **Exception Handling**
```java
// Domain Exceptions
public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}

public class PaymentAuthorizationException extends DomainException {
    public PaymentAuthorizationException(String message) {
        super(message);
    }
}

// Global Exception Handler
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handleDomainException(DomainException ex) {
        ErrorResponse error = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            ex.getMessage(),
            LocalDateTime.now()
        );
        return ResponseEntity.badRequest().body(error);
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        ErrorResponse error = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            ex.getMessage(),
            LocalDateTime.now()
        );
        return ResponseEntity.badRequest().body(error);
    }
}
```

---

## 📋 Implementation Order (Ordem de Implementação)

Para cada Bounded Context, siga esta ordem:

### 1. **Value Objects** (Base, sem dependências)
- CPF, CustomerName, Money, PaymentMethod, etc.
- Implementar validações
- Testes unitários

### 2. **Entities** (Usando Value Objects)
- Customer, Payment, Purchase
- Factory methods
- Testes unitários

### 3. **Aggregates** (Com invariantes)
- Definir raiz do aggregate
- Implementar métodos de negócio
- Proteger invariantes
- Testes de invariantes

### 4. **Domain Services** (Lógica complexa)
- Services que não pertencem a aggregates
- Testes unitários com mocks

### 5. **Repository Interfaces** (Ports)
- Definir contratos no domain
- Métodos baseados em aggregate roots

### 6. **Infrastructure - Persistence**
- Entities JPA
- JPA Repositories
- Mappers
- Repository Implementations
- Testes de integração

### 7. **Application - Use Cases**
- Implementar casos de uso
- DTOs de aplicação
- Testes de integração

### 8. **Presentation - API**
- Controllers REST
- DTOs de API
- Validações de entrada
- Testes de API (REST Assured ou MockMvc)

---

## 🧪 Testing Strategy

### Unit Tests (Domain)
```java
class PaymentTest {
    
    @Test
    void shouldCreatePaymentSuccessfully() {
        Money amount = Money.ofBRL(new BigDecimal("100.00"));
        PaymentMethod method = PaymentMethod.CREDIT_CARD;
        CustomerInfo customerInfo = createCustomerInfo();
        
        Payment payment = Payment.create(
            PaymentId.generate(),
            amount,
            method,
            customerInfo
        );
        
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(payment.getAmount()).isEqualTo(amount);
    }
    
    @Test
    void shouldThrowExceptionWhenAmountIsZero() {
        Money amount = Money.ofBRL(BigDecimal.ZERO);
        
        assertThatThrownBy(() -> 
            Payment.create(PaymentId.generate(), amount, 
                PaymentMethod.CREDIT_CARD, createCustomerInfo())
        )
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("maior que zero");
    }
    
    @Test
    void shouldAuthorizePaymentWhenPending() {
        Payment payment = createPendingPayment();
        AuthorizationCode code = new AuthorizationCode("AUTH123");
        
        payment.authorize(code);
        
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.AUTHORIZED);
        assertThat(payment.getAuthorizationCode()).contains(code);
    }
}
```

### Integration Tests (Repository com H2)
```java
@DataJpaTest
class CustomerRepositoryTest {
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Test
    void shouldSaveAndRetrieveCustomer() {
        Customer customer = Customer.create(
            UUID.randomUUID().toString(),
            new CustomerName("João Silva"),
            new CPF("12345678901")
        );
        
        Customer saved = customerRepository.save(customer);
        
        Optional<Customer> found = customerRepository.findById(saved.getId());
        
        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(customer.getId());
        assertThat(found.get().getCpf()).isEqualTo(customer.getCpf());
    }
    
    @Test
    void shouldFindCustomerByCpf() {
        Customer customer = Customer.create(
            UUID.randomUUID().toString(),
            new CustomerName("Maria Santos"),
            new CPF("98765432109")
        );
        customerRepository.save(customer);
        
        Optional<Customer> found = customerRepository.findByCpfValue("98765432109");
        
        assertThat(found).isPresent();
        assertThat(found.get().getName().value()).isEqualTo("Maria Santos");
    }
}
```

---

## 📚 Spring Boot Best Practices

### 1. **Application Configuration (YAML)**
```yaml
# application.yml
spring:
  application:
    name: ddd-example
  
  # H2 Database Configuration
  datasource:
    url: jdbc:h2:mem:ddddb
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  
  # H2 Console (para desenvolvimento)
  h2:
    console:
      enabled: true
      path: /h2-console
  
  # JPA / Hibernate
  jpa:
    hibernate:
      ddl-auto: create-drop  # Recria o banco a cada inicialização
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.H2Dialect
    defer-datasource-initialization: true  # Permite data.sql após criação das tabelas

# Logging
logging:
  level:
    com.mba.ddd: DEBUG
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE

# Mock Gateway Configuration
payment:
  gateway:
    mock:
      enabled: true
      approval-rate: 90  # 90% de aprovação
```

### 2. **Profile-Specific Configuration**
```yaml
# application-dev.yml
spring:
  jpa:
    show-sql: true
  h2:
    console:
      enabled: true

logging:
  level:
    com.mba.ddd: DEBUG

# application-prod.yml  
spring:
  jpa:
    show-sql: false
    hibernate:
      ddl-auto: validate
  h2:
    console:
      enabled: false

logging:
  level:
    com.mba.ddd: INFO
```

### 3. **Data Initialization (Optional)**
Criar arquivo `src/main/resources/data.sql` para dados SQL diretos:
```sql
-- Exemplo de dados adicionais (os DataLoaders já populam via código)
-- INSERT INTO customers (id, name, cpf, created_at) VALUES 
--   ('uuid-1', 'João Silva', '12345678901', CURRENT_TIMESTAMP);
```

### 4. **Accessing H2 Console**
Durante desenvolvimento, acesse o console H2 em:
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:ddddb`
- Username: `sa`
- Password: (deixe em branco)

---

## 📦 Dependencies (pom.xml)

Adicione as seguintes dependências ao `pom.xml`:

```xml
<dependencies>
    <!-- Spring Boot Starter Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Boot Starter Data JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    
    <!-- H2 Database -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>
    
    <!-- Spring Boot Starter Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    
    <!-- Lombok (opcional, para reduzir boilerplate) -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    
    <!-- Spring Boot Starter Test -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## ✅ Checklist de Implementação

Para cada nova feature:

- [ ] Value Objects criados e testados (com @Embeddable se necessário)
- [ ] Entities criadas com anotações JPA e factory methods
- [ ] Aggregate com invariantes protegidas
- [ ] Domain Services (se necessário)
- [ ] Repository interface estendendo JpaRepository
- [ ] Data Loader criado para dados de exemplo (se necessário)
- [ ] Mock Gateway implementado (se necessário)
- [ ] Use Case implementado com @Service
- [ ] DTOs de aplicação criados
- [ ] Controller REST criado
- [ ] DTOs de API com validações Bean Validation
- [ ] Exception handling global
- [ ] Testes unitários (domain)
- [ ] Testes de integração com @DataJpaTest
- [ ] Testes de API com @SpringBootTest
- [ ] Documentação atualizada

---

## 📝 Notas Importantes

### Database H2
- O banco H2 é **em memória** - todos os dados são perdidos ao reiniciar a aplicação
- Use **DataLoaders** para popular dados de exemplo automaticamente
- Acesse o console H2 em `/h2-console` para visualizar o banco durante desenvolvimento

### Mock Gateway
- O `MockPaymentGateway` simula um gateway de pagamento real
- Taxa de aprovação configurável via `application.yml`
- Adicione logs para facilitar debugging
- Use random ou lógica específica para simular diferentes cenários

### Value Objects com JPA
- Use `@Embeddable` em Value Objects que serão incorporados
- Records do Java 17 funcionam bem com `@Embeddable`
- Lembre-se do construtor sem argumentos (pode ser privado/protected)
- Use `@AttributeOverride` quando necessário

### Sem Mappers
- Entidades de domínio **são** entidades JPA - não há separação
- Isso simplifica o código e reduz boilerplate
- As validações e invariantes ainda estão protegidas no domínio
- Hibernate requer construtor sem argumentos (use `protected`)

---

**Lembre-se**: DDD é sobre modelar o domínio do negócio, não sobre tecnologia. O código deve refletir a linguagem ubíqua e as regras de negócio de forma clara e explícita. Este projeto é um **exemplo educacional** com H2 e mocks para facilitar o aprendizado.