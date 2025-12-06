# Spring Boot DDD Project - Payment System

## Project Overview
This is a Spring Boot Java project implementing Domain Driven Design (DDD) for a payment confirmation system in an MBA Software Engineering course.

## Business Requirement
**Um cliente realiza um pagamento para uma compra, e o pagamento só pode ser confirmado quando o valor for válido e o método de pagamento estiver autorizado.**

---

## PARTE 1: MODELAGEM ESTRATÉGICA (Strategic Design)

### 1. Linguagem Ubíqua (Ubiquitous Language)
Termos do domínio que devem ser usados consistentemente em código, documentação e conversas:

- **Cliente**: Pessoa que realiza uma compra
- **Pagamento**: Transação financeira associada a uma compra
- **Compra**: Conjunto de itens selecionados para aquisição
- **Valor**: Montante monetário da transação
- **Método de Pagamento**: Forma utilizada para efetuar o pagamento (cartão, PIX, etc.)
- **Confirmar Pagamento**: Ação de validar e efetivar um pagamento
- **Autorização**: Validação externa do método de pagamento

### 2. Bounded Contexts
O sistema está dividido em três contextos delimitados:

#### **Customer Context** (Contexto de Cliente)
- **Responsabilidade**: Gerenciar informações e identificação de clientes
- **Conceitos principais**: Cliente, CPF, Nome
- **Localização no código**: `com.mba.ddd.customer`

#### **Checkout Context** (Contexto de Compra)
- **Responsabilidade**: Gerenciar o processo de seleção e preparação de itens para compra
- **Conceitos principais**: Compra, Carrinho, Item, Estoque
- **Localização no código**: `com.mba.ddd.checkout`

#### **Payment Context** (Contexto de Pagamento)
- **Responsabilidade**: Processar e confirmar pagamentos
- **Conceitos principais**: Pagamento, Valor, Método de Pagamento, Autorização, Confirmação
- **Localização no código**: `com.mba.ddd.payment`

### 3. Context Map (Mapa de Contextos)
Relacionamento e dependências entre os bounded contexts:

```
Customer (U) → Checkout (D) → Payment (D)
```

- **Customer → Checkout**: Relacionamento Upstream/Downstream
  - Customer fornece informações do cliente (Nome, CPF) para Checkout
  - Checkout consome dados do cliente
  
- **Checkout → Payment**: Relacionamento Upstream/Downstream
  - Checkout fornece informações da compra (Valor, Items) para Payment
  - Payment processa o pagamento baseado nas informações do Checkout

### 4. Invariantes de Negócio

#### **Checkout Context**
- ✅ Estoque > 0 (deve haver produtos disponíveis)
- ✅ Carrinho > 0 (deve haver ao menos um item no carrinho)

#### **Payment Context**
- ✅ Valor > 0 (o valor do pagamento deve ser positivo)
- ✅ Método de pagamento deve ser válido
- ✅ Pagamento só pode ser confirmado após autorização
- ✅ Informações do cliente (Nome e CPF) devem estar presentes

---

## PARTE 2: MODELAGEM TÁTICA (Tactical Design)

### 1. Entities (Entidades)
Objetos com identidade única que possuem ciclo de vida:

#### **Customer Context**
- `Customer`: Entidade raiz com ID único, nome e CPF

#### **Checkout Context**
- `Purchase` (Compra): Entidade raiz com ID único, lista de itens, status
- `CartItem` (Item do Carrinho): Entidade com referência ao produto, quantidade

#### **Payment Context**
- `Payment`: Entidade raiz com ID único, status, histórico de estados

### 2. Aggregates & Aggregate Roots
Clusters de objetos tratados como uma unidade, com uma raiz controlando o acesso:

#### **Customer Aggregate**
- **Aggregate Root**: `Customer`
- **Invariantes**: 
  - CPF deve ser válido
  - Nome não pode ser vazio

#### **Checkout Aggregate**
- **Aggregate Root**: `Purchase`
- **Entidades internas**: `CartItem`
- **Invariantes**:
  - Deve ter pelo menos um item (Carrinho > 0)
  - Cada item deve ter estoque disponível (Estoque > 0)
  - Valor total deve ser calculado corretamente

#### **Payment Aggregate**
- **Aggregate Root**: `Payment`
- **Value Objects internos**: `PaymentMethod`, `Money`, `CustomerInfo`
- **Invariantes**:
  - Valor deve ser maior que zero
  - Método de pagamento deve estar autorizado antes de confirmar
  - Informações do cliente (Nome e CPF) devem estar presentes
  - Pagamento confirmado não pode ser alterado

### 3. Value Objects
Objetos imutáveis sem identidade, definidos por seus atributos:

#### **Customer Context**
- `CPF`: Documento único brasileiro (validação específica)
- `CustomerName`: Nome do cliente com validações

#### **Checkout Context**
- `Money`: Valor monetário (valor + moeda)
- `Quantity`: Quantidade de itens (sempre > 0)
- `Stock`: Estoque disponível

#### **Payment Context**
- `Money`: Valor do pagamento (valor + moeda)
- `PaymentMethod`: Tipo de método (CREDIT_CARD, DEBIT_CARD, PIX, BOLETO)
- `PaymentStatus`: Status do pagamento (PENDING, AUTHORIZED, CONFIRMED, REJECTED)
- `CustomerInfo`: Informações do cliente necessárias para pagamento (Nome e CPF)
- `AuthorizationCode`: Código de autorização do gateway

### 4. Domain Services
Operações que não pertencem naturalmente a uma entidade ou value object:

#### **Customer Context**
- `CustomerValidationService`: Valida informações do cliente (CPF, etc.)

#### **Checkout Context**
- `StockVerificationService`: Verifica disponibilidade de estoque
- `PriceCalculationService`: Calcula valores totais e descontos

#### **Payment Context**
- `PaymentAuthorizationService`: Comunica com gateway externo para autorização
- `PaymentConfirmationService`: Orquestra o processo de confirmação de pagamento

### 5. Repositories
Abstrações para persistência e recuperação de agregados:

#### **Customer Context**
- `CustomerRepository`: Persistência de clientes
  - `findById(CustomerId): Optional<Customer>`
  - `findByCpf(CPF): Optional<Customer>`
  - `save(Customer): Customer`

#### **Checkout Context**
- `PurchaseRepository`: Persistência de compras
  - `findById(PurchaseId): Optional<Purchase>`
  - `save(Purchase): Purchase`
  - `findByCustomerId(CustomerId): List<Purchase>`

#### **Payment Context**
- `PaymentRepository`: Persistência de pagamentos
  - `findById(PaymentId): Optional<Payment>`
  - `save(Payment): Payment`
  - `findByPurchaseId(PurchaseId): Optional<Payment>`

---

## Próximos Passos

Para implementação do código, consulte o arquivo **DEVELOPMENT_GUIDELINES.instructions.md** que contém:
- Organização de código e estrutura de pacotes
- Convenções de nomenclatura
- Princípios de design e boas práticas
- Ordem de implementação
- Padrões de codificação DDD com Spring Boot
