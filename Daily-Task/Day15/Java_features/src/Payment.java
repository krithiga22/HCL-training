package Day15.Java_features.src;

// Sealed interface
public sealed interface Payment permits Card, Upi, Cash {

    double amount();
}

// Permitted implementations
record Card(double amount) implements Payment {
}

record Upi(double amount) implements Payment {
}

record Cash(double amount) implements Payment {
}
