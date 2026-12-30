package com.example.payment.builder;

/**
 * Builder pattern: creates an immutable PaymentReceipt with readable step-by-step methods.
 */
public final class PaymentReceipt {

    private final String receiptId;
    private final String customerName;
    private final String paymentMethod;
    private final String providerName;
    private final double amount;
    private final String transactionStatus;
    private final String transactionReference;

    private PaymentReceipt(Builder builder) {
        this.receiptId = builder.receiptId;
        this.customerName = builder.customerName;
        this.paymentMethod = builder.paymentMethod;
        this.providerName = builder.providerName;
        this.amount = builder.amount;
        this.transactionStatus = builder.transactionStatus;
        this.transactionReference = builder.transactionReference;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getReceiptId() {
        return receiptId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getProviderName() {
        return providerName;
    }

    public double getAmount() {
        return amount;
    }

    public String getTransactionStatus() {
        return transactionStatus;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    @Override
    public String toString() {
        return "PaymentReceipt{"
                + "receiptId='" + receiptId + '\''
                + ", customer='" + customerName + '\''
                + ", method='" + paymentMethod + '\''
                + ", provider='" + providerName + '\''
                + ", amount=" + amount
                + ", status='" + transactionStatus + '\''
                + ", ref='" + transactionReference + '\''
                + '}';
    }

    public static final class Builder {
        private String receiptId;
        private String customerName;
        private String paymentMethod;
        private String providerName;
        private double amount;
        private String transactionStatus;
        private String transactionReference;

        public Builder receiptId(String receiptId) {
            this.receiptId = receiptId;
            return this;
        }

        public Builder customerName(String customerName) {
            this.customerName = customerName;
            return this;
        }

        public Builder paymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
            return this;
        }

        public Builder providerName(String providerName) {
            this.providerName = providerName;
            return this;
        }

        public Builder amount(double amount) {
            this.amount = amount;
            return this;
        }

        public Builder transactionStatus(String transactionStatus) {
            this.transactionStatus = transactionStatus;
            return this;
        }

        public Builder transactionReference(String transactionReference) {
            this.transactionReference = transactionReference;
            return this;
        }

        public PaymentReceipt build() {
            return new PaymentReceipt(this);
        }
    }
}
