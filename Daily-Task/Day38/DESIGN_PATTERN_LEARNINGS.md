# Design Pattern Lab — Learnings

## 1. What Is a Design Pattern?
A **design pattern** is a proven, reusable solution to a common software design problem. It keeps code flexible, readable, and easy to extend.

## 2. Strategy Pattern
Defines a family of interchangeable algorithms behind a common interface (`PaymentStrategy`).
- Implementations: `CardPaymentStrategy`, `UpiPaymentStrategy`, `WalletPaymentStrategy`.
- `PaymentService` works with `PaymentStrategy` without caring how Card, UPI, or Wallet work internally.

## 3. Why Use a Map of Spring Beans?
When Spring injects `Map<String, PaymentStrategy>`, it **automatically** maps each `@Component("KEY")` bean name to its bean:
- `"CARD"` -> `CardPaymentStrategy`
- `"UPI"` -> `UpiPaymentStrategy`
- `"WALLET"` -> `WalletPaymentStrategy`

This eliminates long `if-else` / `switch` chains — adding a new strategy bean automatically registers it in the map.

## 4. Factory Pattern
`PaymentProviderFactory` centralizes the decision of **which provider object to return** (`INTERNAL` vs. `GATEWAY`) so provider selection stays separate from `PaymentService`'s payment processing logic.

## 5. Strategy vs. Factory in This Project

| Pattern | Responsibility | Example Here |
|---|---|---|
| **Strategy** | Encapsulates **how** a payment method behaves (interchangeable behavior). | `CardPaymentStrategy`, `UpiPaymentStrategy`, `WalletPaymentStrategy` |
| **Factory** | Decides **which provider instance** to return for a given key. | `PaymentProviderFactory.getProvider("GATEWAY")` |

## 6. Adapter Pattern
Converts one interface into another interface that the application expects.
- Our app expects `PaymentProvider.execute(PaymentRequest)`.
- `FakeThirdPartyGateway` uses an incompatible method (`chargeCustomer(ExternalChargeRequest)` with paise instead of rupees).
- `ThirdPartyGatewayAdapter` translates the request, calls the gateway, and translates the result back.

## 7. Why Use an Adapter for Third-Party Services?
Third-party APIs change independently and rarely match your app's naming or DTOs. Putting an Adapter in between isolates external changes to **one class** instead of spreading them across your business logic.

## 8. Builder Pattern
`PaymentReceipt.builder()...build()` constructs an **immutable** `PaymentReceipt` step by step using readable, named methods.

## 9. Why Builder Instead of a Large Constructor?
A constructor like `new PaymentReceipt("R1", "Ananya", "CARD", "INTERNAL", 1500, "SUCCESS", "REF1")` is hard to read and easy to mix up (especially with multiple `String` parameters). Builder makes every field self-documenting and produces an immutable object.

## 10. Complete Payment Flow
1. Receive `PaymentRequest("Karthik", "UPI", "GATEWAY", 499.50)`.
2. Look up `"UPI"` in the injected `Map<String, PaymentStrategy>` -> `UpiPaymentStrategy`.
3. Call `PaymentProviderFactory.getProvider("GATEWAY")` -> `ThirdPartyGatewayAdapter`.
4. Adapter converts `499.50` rupees to `49950` paise, calls `FakeThirdPartyGateway.chargeCustomer(...)`, and converts the result back to `ProviderResponse`.
5. Build an immutable `PaymentReceipt` using `PaymentReceipt.builder()...build()`.
6. Return the receipt.
