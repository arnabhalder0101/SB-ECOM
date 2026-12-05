package com.ecommerce.project.service;

import com.ecommerce.project.exception.APIException;
import com.ecommerce.project.exception.ResourceNotFoundException;
import com.ecommerce.project.model.*;
import com.ecommerce.project.payload.OrderDTO;
import com.ecommerce.project.payload.OrderItemDTO;
import com.ecommerce.project.payload.OrderRequestDTO;
import com.ecommerce.project.repository.*;
import com.ecommerce.project.util.AuthUtil;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService{

    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private AddressRepository addressRepository;
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AuthUtil authUtil;
    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartService cartService;

    @Transactional
    @Override
    public OrderDTO placeOrder(String email, String paymentMethod, OrderRequestDTO orderRequestDTO) {
        // getting user cart
        Cart userCart = cartRepository.findCartByEmail(email);

        if(userCart == null){
            throw  new APIException("No Cart Exists for the user email: "+ email);
        }
        Address address = addressRepository.findById(orderRequestDTO.getAddressId())
                .orElseThrow(
                        ()-> new ResourceNotFoundException("Address", "addressId", orderRequestDTO.getAddressId())
                );

        List<CartItem> cartItems = userCart.getCartItems();
        if(cartItems.isEmpty()){
            throw  new APIException("Cart is Empty");
        }

//        List<OrderItem> orderItems = cartItems
//                .stream().map(
//                        item -> {
//
//                            OrderItem oi = modelMapper.map(item, OrderItem.class);
//
//                            oi.setOrder(order);
//                            return oi;
//                        }
//                ).toList();

        //create a new order with payment info
        Payment payment = new Payment();
        payment.setPaymentMethod(paymentMethod);
        payment.setPgPaymentId(orderRequestDTO.getPgPaymentId());
        payment.setPgName(orderRequestDTO.getPgName());
        payment.setPgStatus(orderRequestDTO.getPgStatus());
        payment.setPgResponseMessage(orderRequestDTO.getPgResponseMessage());

        payment = paymentRepository.save(payment);

        Order order = new Order();
        order.setPayment(payment);
        order.setOrderDate(LocalDateTime.now());
        order.setAddress(address);
        order.setEmail(email);
        order.setUser(authUtil.loggedInUser());
        order.setOrderStatus("Order Placed");
        order.setTotalAmount(userCart.getTotalPrice());

        List<OrderItem> orderItems = cartItems
                .stream().map(
                        item -> {

                            OrderItem oi = modelMapper.map(item, OrderItem.class);

                            oi.setOrder(order);
                            return oi;
                        }
                ).toList();

        order.setOrderItems(orderItems);

        Order savedOrder =  orderRepository.save(order);


        // get items from the cart into the order items

        // update product stocks
        cartItems.forEach(
                item -> {
                    Product p = item.getProduct();
                    p.setProductQuantity(p.getProductQuantity()- item.getQuantity());
                    productRepository.save(p);
                }
        );

        // Break bidirectional User <-> Cart link so Hibernate actually deletes the Cart
        User user = userCart.getUser();
        if (user != null) {
            user.setCart(null);
        }
        userCart.setUser(null);

        userCart.getCartItems().clear(); // triggers orphanRemoval = true on CartItem
        cartRepository.delete(userCart);

        // send order summary
        OrderDTO orderDTO = modelMapper.map(savedOrder, OrderDTO.class);

        // order data saving in orderitem table
        orderDTO.getOrderItems().forEach(item ->
                modelMapper.map(order, OrderDTO.class)
        );
        orderItemRepository.saveAll(orderItems);

        return orderDTO;
    }
}
