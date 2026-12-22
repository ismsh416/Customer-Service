package com.ijsolutions.Customer_Service.service

import com.ijsolutions.Customer_Service.domain.Customer
import com.ijsolutions.Customer_Service.exception.NotFoundException
import com.ijsolutions.Customer_Service.model.CustomerRequest
import com.ijsolutions.Customer_Service.repository.CustomerRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.mockito.ArgumentMatchers.any
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.never
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when

class CustomerServiceTests {

    CustomerRepository repository
    CustomerService service

    @BeforeEach
    void setUp() {
        repository = mock(CustomerRepository)
        service = new CustomerService(customerRepository: repository)
    }

    @Test
    void createCustomerSavesAndReturnsCustomer() {
        when(repository.save(any(Customer))).thenAnswer { invocation ->
            Customer saved = invocation.getArgument(0)
            saved.customerId = 1L
            saved
        }

        def response = service.createCustomer(
                new CustomerRequest(firstName: 'Asha', lastName: 'Rao', contactNumber: 9000000001L))

        assertEquals(1L, response.customerId)
        assertEquals('Asha', response.firstName)
        assertEquals('Rao', response.lastName)
        assertEquals(9000000001L, response.contactNumber)
    }

    @Test
    void getByCustomerIdReturnsCustomer() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Customer(customerId: 1L, firstName: 'Asha')))

        assertEquals('Asha', service.getByCustomerId(1L).firstName)
    }

    @Test
    void getByCustomerIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty())

        def ex = assertThrows(NotFoundException) { service.getByCustomerId(99L) }
        assertEquals('customerId 99 not found', ex.message)
    }

    @Test
    void getAllCustomerReturnsEveryCustomer() {
        when(repository.findAll()).thenReturn([new Customer(customerId: 1L), new Customer(customerId: 2L)])

        assertEquals([1L, 2L], service.getAllCustomer()*.customerId)
    }

    @Test
    void deleteByIdDeletesExistingCustomer() {
        def customer = new Customer(customerId: 1L)
        when(repository.findById(1L)).thenReturn(Optional.of(customer))

        service.deleteById(1L)

        verify(repository).delete(customer)
    }

    @Test
    void deleteByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty())

        assertThrows(NotFoundException) { service.deleteById(99L) }
        verify(repository, never()).delete(any(Customer))
    }
}
