import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TestOrderService {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    private Order order;

    @BeforeEach
    void setUp(){
        order = new Order(1,"Какой-то товар", 3,100);
    }
    //Успешная обработка заказа
    //Дано: Корректный объект Order
    //Когда: OrderRepository.saveOrder() возвращает валидный id
    //Тогда: Метод возвращает "Order processed successfully"
    //Проект. Модуль тестирование [PDF] 2
    //Проверка: Вызов saveOrder() происходит один раз с правильным заказом
    @Test
    void processOrderTest(){
        when(orderRepository.saveOrder(order)).thenReturn(1);

        String result = orderService.processOrder(order);

        assertEquals("Order processed successfully", result);

        verify(orderRepository, times(1)).saveOrder(order);
    }
    //Успешное вычисление стоимости
    //Дано: OrderRepository.getOrderById(id) возвращает заказ с quantity = 3 и unitPrice = 100.0
    //Тогда: Метод возвращает 300.0
    //Проверка: Вызов репозитория произошёл один раз с нужным id
    @Test
    void calculateTotalTest(){
        when(orderRepository.getOrderById(1)).thenReturn(Optional.ofNullable(order));

        Double result = orderService.calculateTotal(1);

        assertEquals(300.0,result);

        verify(orderRepository, times(1)).getOrderById(1);
    }

    //Неудачная обработка заказа
    //Дано: Корректный объект Order
    //Когда: OrderRepository.saveOrder() выбрасывает исключение
    //Тогда: Метод возвращает "Order processing failed"
    //Проверка: Обработаны возможные ошибки репозитория

    @Test
    void failProcessOrderTest(){
        when(orderRepository.saveOrder(order)).thenThrow(new RuntimeException());

        String result = orderService.processOrder(order);

        assertEquals("Order processing failed", result);

        verify(orderRepository, times(1)).saveOrder(order);
    }

    // Заказ не найден
    //Дано: OrderRepository.getOrderById(id) возвращает пустой Optional
    //Тогда: Метод выбрасывает исключение или возвращает 0.0 (в зависимости от реализации)
    //Проверка: Правильная обработка отсутствия заказа

    @Test
    void orderNotFoundTest(){
        when(orderRepository.getOrderById(600)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.calculateTotal(600)
        );

        assertEquals("Order not found with id: 600", exception.getMessage());
        verify(orderRepository, times(1)).getOrderById(600);

    }
    //Корректное вычисление с нулевым количеством или ценой
    //Дано: Заказ с quantity = 0 или unitPrice = 0.0
    //Тогда: Метод возвращает 0.0
    //Проверка: Обработка граничных значений
    @Test
    void correctCalculationWithZeroQuantityOrPriceTest(){
        Order zeroOrder = new Order(99, "Продукт", 0, 0.0);
        when(orderRepository.getOrderById(99)).thenReturn(Optional.of(zeroOrder));

        // Act
        double total = orderService.calculateTotal(99);

        // Assert
        assertEquals(0.0, total);
    }

}
