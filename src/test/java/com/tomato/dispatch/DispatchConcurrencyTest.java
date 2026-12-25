package com.tomato.dispatch;

import com.tomato.BaseIntegrationTest;
import com.tomato.customer.Customer;
import com.tomato.customer.CustomerRepository;
import com.tomato.order.Order;
import com.tomato.order.OrderRepository;
import com.tomato.order.OrderStatus;
import com.tomato.restaurant.Restaurant;
import com.tomato.restaurant.RestaurantRepository;
import com.tomato.rider.AvailabilityStatus;
import com.tomato.rider.Rider;
import com.tomato.rider.RiderRepository;
import com.tomato.user.Role;
import com.tomato.user.User;
import com.tomato.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DispatchConcurrencyTest extends BaseIntegrationTest {

    @Autowired UserRepository userRepository;
    @Autowired CustomerRepository customerRepository;
    @Autowired RestaurantRepository restaurantRepository;
    @Autowired RiderRepository riderRepository;
    @Autowired OrderRepository orderRepository;
    @Autowired RiderOfferRepository riderOfferRepository;
    @Autowired RiderOfferService riderOfferService;

    @Test
    void concurrentOfferAccept_onlyOneSucceeds() throws InterruptedException {
        User custUser = userRepository.save(new User("Cust", "cust-race@test.com", "pass", Role.CUSTOMER));
        Customer customer = customerRepository.save(new Customer(custUser));

        User restUser = userRepository.save(new User("Rest", "rest-race@test.com", "pass", Role.RESTAURANT));
        Restaurant restaurant = restaurantRepository.save(new Restaurant(restUser, "Race Rest", 12.0, 77.0));

        User riderUser = userRepository.save(new User("Rider", "rider-race@test.com", "pass", Role.RIDER));
        Rider rider = new Rider(riderUser, 1);
        rider.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
        riderRepository.save(rider);

        Order order = new Order(customer, restaurant, BigDecimal.TEN, 12.9, 77.5, null);
        order.setStatus(OrderStatus.ACCEPTED);
        orderRepository.save(order);

        RiderOffer offer = riderOfferRepository.save(
                new RiderOffer(order, rider, LocalDateTime.now().plusSeconds(30)));

        int threads = 2;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < threads; i++) {
            futures.add(executor.submit(() -> {
                try {
                    latch.await();
                    riderOfferService.acceptOffer(offer.getId(), riderUser);
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failCount.incrementAndGet();
                }
            }));
        }

        latch.countDown();
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        assertThat(successCount.get()).isEqualTo(1);
        assertThat(failCount.get()).isEqualTo(1);
    }
}
