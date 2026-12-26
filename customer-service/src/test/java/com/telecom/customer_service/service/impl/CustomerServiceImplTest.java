package com.telecom.customer_service.service.impl;

import com.telecom.customer_service.entity.Customer;
import com.telecom.customer_service.exception.CustomerNotFoundException;
import com.telecom.customer_service.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    @Test
    void createCustomer_shouldReturnSavedCustomer() {

        Customer customer = new Customer();
        customer.setName("John");
        customer.setEmail("john@gmail.com");
        customer.setPhoneNumber("0715133689");
        customer.setAddress("Colombo");

        when(customerRepository.save(customer)).thenReturn(customer);

        Customer savedCustomer = customerService.createCustomer(customer);

        assertSame(customer, savedCustomer);

        verify(customerRepository).save(customer);

    }

    @Test
    void getCustomerById_shouldReturnCustomer_whenCustomerExists() {

    Customer customer = new Customer();
    customer.setName("John");
    customer.setEmail("john@gmail.com");
    customer.setPhoneNumber("0715133689");
    customer.setAddress("Colombo");

    when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

    Customer foundCustomer = customerService.getCustomerById(1L);

    assertSame(customer, foundCustomer);
    verify(customerRepository).findById(1L);

    }

    @Test
    void getCustomerById_shouldThrowException_whenCustomerDoesNotExist() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, ()->customerService.getCustomerById(99L));

        verify(customerRepository).findById(99L);

    }

    @Test
    void getAllCustomers_shouldReturnAllCustomers() {

        Customer customer1 = new Customer();
        customer1.setName("John");
        customer1.setEmail("john@gmail.com");
        customer1.setPhoneNumber("0715133689");
        customer1.setAddress("Colombo");

        Customer customer2 = new Customer();
        customer2.setName("David");
        customer2.setEmail("david@gmail.com");
        customer2.setPhoneNumber("0715133725");
        customer2.setAddress("Galle");

        Customer customer3 = new Customer();
        customer3.setName("Samson");
        customer3.setEmail("samson@gmail.com");
        customer3.setPhoneNumber("0715133743");
        customer3.setAddress("Kaluthara");

        List<Customer> customers = Arrays.asList(customer1, customer2, customer3);
        when(customerRepository.findAll()).thenReturn(customers);

        assertSame(customers, customerService.getAllCustomers());

        verify(customerRepository).findAll();


    }

    @Test
    void updateCustomer_shouldReturnUpdatedCustomer() {

        Customer existingCustomer = new Customer();
        existingCustomer.setName("John");
        existingCustomer.setEmail("john@gmail.com");
        existingCustomer.setPhoneNumber("0715133689");
        existingCustomer.setAddress("Colombo");

        Customer updatedCustomer = new Customer();
        updatedCustomer.setName("Wick");
        updatedCustomer.setEmail("wickj@gmail.com");
        updatedCustomer.setPhoneNumber("0715133999");
        updatedCustomer.setAddress("Ambalangoda");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(existingCustomer));

        when(customerRepository.save(existingCustomer))
                .thenReturn(existingCustomer);

        Customer result = customerService.updateCustomer(1L,updatedCustomer);

        assertEquals("Wick", result.getName());
        assertEquals("wickj@gmail.com", result.getEmail());
        assertEquals("0715133999", result.getPhoneNumber());
        assertEquals("Ambalangoda", result.getAddress());

        verify(customerRepository).findById(1L);
        verify(customerRepository).save(existingCustomer);


    }

    @Test
    void deleteCustomer_shouldDeleteCustomer_whenCustomerExists() {

        // 1. Create a Customer object
        Customer customer = new Customer();
        customer.setName("John");
        customer.setEmail("john@gmail.com");
        customer.setPhoneNumber("0715133689");
        customer.setAddress("Colombo");

        // 2. Mock findById(1L) to return the customer
        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        // 3. Call customerService.deleteCustomer(1L);

        customerService.deleteCustomer(1L);

        // 4. Verify repository.delete() was called with the customer

        verify(customerRepository).delete(customer);

    }

    @Test
    void deleteCustomer_shouldThrowException_whenCustomerDoesNotExist(){

        when(customerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(CustomerNotFoundException.class,
                () -> customerService.deleteCustomer(99L));
        verify(customerRepository).findById(99L);
        verify(customerRepository,never()).deleteById(99L);

    }

    @Test
    void createCustomer_shouldThrowException_whenDatabaseFails() {

        Customer customer = new Customer();
        customer.setName("John");
        customer.setEmail("john@gmail.com");

        // TODO 1: Mock the repository to throw RuntimeException
        when(customerRepository.save(any(Customer.class)))
                .thenThrow(new RuntimeException("Database unavailable"));

        // TODO 2: Assert that createCustomer() throws RuntimeException
        assertThrows(RuntimeException.class,
                () -> customerService.createCustomer(customer));

    }

}