package org.example;
import com.github.oxo42.stateless4j.StateMachine;
import com.github.oxo42.stateless4j.StateMachineConfig;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;


public class Shopping {
    // States
    enum State {
        ShoppingCart,
        PendingPayment,
        Paid,
        Shipped,
        Delivered,
        Canceled,
        Refunded,

        // Super-state
        ProcessingReturn,
        // Sub-states
        AwaitingPackage,
        InspectingPackage,
        RefundPending
    }

    // Triggers
    enum Trigger {
        Checkout,
        PaymentReceived,
        PaymentFailed,
        ApplyDiscount,
        Cancel,
        ShipOrder,
        ConfirmDelivery,
        RequestReturn,
        PackageReceived,
        ApproveReturn,
        RejectReturn,
        ProcessRefund
    }


    static class OrderContext {
        public double totalAmount = 100.0;
        public boolean stockAvailable;
        public LocalDate purchaseDate;
        public final int returnDaysPolicy = 30;

        public OrderContext(boolean stockAvailable) {
            this.stockAvailable = stockAvailable;
        }

        public void recalculateTotal() {
            this.totalAmount = this.totalAmount * 0.9;
            System.out.println("  [ACTION] Cupón aplicado. Nuevo total: " + this.totalAmount);
        }

        public void showPaymentError() {
            System.out.println("  [ACTION] Error en el pago. Intente con otro método.");
        }

        public void sendOrderConfirmation() {
            System.out.println("  [ACTION] Enviando email de confirmación de pedido.");
        }

        public void notifyWarehouse() {
            System.out.println("  [ACTION] Notificando al almacén para preparar el paquete.");
        }

        public void sendShippingEmail() {
            System.out.println("  [ACTION] Enviando email con número de guía.");
        }

        public void processRefundPayment() {
            System.out.println("  [ACTION] Procesando reembolso al método de pago original.");
        }

        // Guards
        public boolean isStockAvailable() {
            System.out.println("  [GUARD] Verificando stock... " + (stockAvailable ? "OK" : "FALLÓ"));
            return stockAvailable;
        }

        public boolean isWithinReturnWindow() {
            if (purchaseDate == null) return false;
            long daysSincePurchase = ChronoUnit.DAYS.between(purchaseDate, LocalDate.now());
            boolean inWindow = daysSincePurchase <= returnDaysPolicy;
            System.out.println("  [GUARD] Días desde la compra: " + daysSincePurchase + ". ¿En política de devolución? " + (inWindow ? "SÍ" : "NO"));
            return inWindow;
        }
    }

    static void main(String[] args) {
        System.out.println("--- Iniciando simulación de FSM de Pedido E-commerce ---");

        OrderContext context = new OrderContext(true);
        StateMachineConfig<State, Trigger> config = new StateMachineConfig<>();

        config.configure(State.ShoppingCart)
                .permit(Trigger.Checkout, State.PendingPayment);

        config.configure(State.PendingPayment)
                .onEntry(() -> IO.println("-> [PendingPayment] Esperando pago del cliente."))
                .permitInternal(Trigger.ApplyDiscount, context::recalculateTotal)
                .permitReentry(Trigger.PaymentFailed, context::showPaymentError)
                .permit(Trigger.PaymentReceived, State.Paid)
                .permit(Trigger.Cancel, State.Canceled);

        config.configure(State.Paid)
                .onEntry(context::sendOrderConfirmation)
                .onEntry(() -> {
                    context.notifyWarehouse();
                    context.purchaseDate = LocalDate.now();
                })
                .permitIf(Trigger.ShipOrder, State.Shipped, context::isStockAvailable, () -> IO.println("Enviando paquete"))
                .permit(Trigger.Cancel, State.Canceled);

        config.configure(State.Shipped)
                .onEntry(context::sendShippingEmail)
                .permit(Trigger.ConfirmDelivery, State.Delivered)
                .onExit(() -> IO.println("<- [Shipped] Pedido entregado."));

        config.configure(State.Delivered)
                .onEntry(() -> IO.println("-> [Delivered] El cliente ha recibido el pedido."))
                .permitIf(Trigger.RequestReturn, State.AwaitingPackage, context::isWithinReturnWindow);

        config.configure(State.ProcessingReturn)
                .onEntry(() -> System.out.println("-> [ProcessingReturn] (Super-estado) Devolución iniciada."))
                .onExit(() -> System.out.println("<- [ProcessingReturn] (Super-estado) Devolución finalizada."));

        config.configure(State.AwaitingPackage)
                .substateOf(State.ProcessingReturn)
                .onEntry(() -> System.out.println("  -> [AwaitingPackage] (Sub-estado) Esperando paquete del cliente."))
                .permit(Trigger.PackageReceived, State.InspectingPackage);

        config.configure(State.InspectingPackage)
                .substateOf(State.ProcessingReturn)
                .onEntry(() -> System.out.println("  -> [InspectingPackage] (Sub-estado) Revisando condición del producto."))
                .permit(Trigger.ApproveReturn, State.RefundPending)
                .permit(Trigger.RejectReturn, State.Delivered);

        config.configure(State.RefundPending)
                .substateOf(State.ProcessingReturn)
                .onEntry(context::processRefundPayment)
                .permit(Trigger.ProcessRefund, State.Refunded);

        config.configure(State.Canceled)
                .onEntry(() -> System.out.println("-> [Canceled] Pedido cancelado."));

        config.configure(State.Refunded)
                .onEntry(() -> System.out.println("-> [Refunded] Pedido reembolsado."));


        StateMachine<State, Trigger> fsm = new StateMachine<>(State.ShoppingCart, config);

        System.out.println("\n--- INICIA SIMULACIÓN (Happy Path + Devolución) ---");
        printState(fsm);

        tryFire(fsm, Trigger.Checkout);
        printState(fsm);

        tryFire(fsm, Trigger.ApplyDiscount);
        printState(fsm);

        tryFire(fsm, Trigger.PaymentFailed);
        printState(fsm);

        tryFire(fsm, Trigger.PaymentReceived);
        printState(fsm);

        System.out.println("\nDISPARO: ShipOrder (Prueba de Guarda de Stock)");
        tryFire(fsm, Trigger.ShipOrder);
        printState(fsm);

        tryFire(fsm, Trigger.ConfirmDelivery);
        printState(fsm);

        System.out.println("\n--- Probando Guarda de Devolución (simulando que pasaron 40 días) ---");
        context.purchaseDate = LocalDate.now().minusDays(40);
        System.out.println("\nDISPARO: RequestReturn (Debería fallar la guarda)");
        tryFire(fsm, Trigger.RequestReturn);
        printState(fsm);

        System.out.println("\n--- Probando Devolución (simulando que pasaron 5 días) ---");
        context.purchaseDate = LocalDate.now().minusDays(5);
        System.out.println("\nDISPARO: RequestReturn (Debería pasar la guarda)");
        tryFire(fsm, Trigger.RequestReturn);
        printState(fsm);

        tryFire(fsm, Trigger.PackageReceived);
        printState(fsm);

        tryFire(fsm, Trigger.ApproveReturn);
        printState(fsm);

        tryFire(fsm, Trigger.ProcessRefund);
        printState(fsm);

        System.out.println("\n--- FIN SIMULACIÓN ---");
    }

    static void printState(StateMachine<State, Trigger> fsm) {
        System.out.println("=====================================");
        System.out.println("ESTADO ACTUAL: " + fsm.getState());
        System.out.println("=====================================");
    }

    static void tryFire(StateMachine<State, Trigger> fsm, Trigger t) {
        try {
            fsm.fire(t);
        } catch (Exception e) {
            System.out.println("  (Transición '" + t + "' RECHAZADA: " + e.getMessage() + ")");
        }
    }
}