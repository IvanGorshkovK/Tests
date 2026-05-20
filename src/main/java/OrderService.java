import java.util.Optional;

public class OrderService {
    private final OrderRepository orderRepository;
    //Внедрение зависимости через конструктор
    public OrderService(OrderRepository orderRepository){
        this.orderRepository=orderRepository;
    }

    public String processOrder(Order order){
        //Проверка не пустоту
        if(order==null){
            return "Ошибка! Заказ не выполнен";
        }

        try {
            int savedId = orderRepository.saveOrder(order);

            if (savedId > 0) {
                return "Order processed successfully";
            } else {
                return "Order processing failed";
            }
        } catch (Exception e) {

            return "Order processing failed";
        }
    }

    public double calculateTotal(int id){
        Optional<Order> orderOptional = orderRepository.getOrderById(id);

        if (orderOptional.isEmpty()) {
            throw new IllegalArgumentException("Order not found with id: " + id);
        }

        Order order = orderOptional.get();
        return order.getQuantity() * order.getUnitPrice();
    }

}

