package com.bcp.customer_service.infrastructure.adapter.out.persistence;

import com.bcp.customer_service.domain.model.Customer;
import com.bcp.customer_service.domain.model.CustomerSegment;
import com.bcp.customer_service.domain.model.CustomerStatus;
import com.bcp.customer_service.domain.model.DocumentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerPersistenceAdapterTest {

	@Mock
	private CustomerJpaRepository jpaRepository;

	@InjectMocks
	private CustomerPersistenceAdapter adapter;

	private CustomerEntity createSampleEntity() {
		return CustomerEntity.builder()
				.id(1L)
				.customerId("CUS-000001")
				.documentType("DNI")
				.documentNumber("12345678")
				.firstName("Juan")
				.lastName("Perez")
				.email("juan@email.com")
				.phone("999888777")
				.residenceCountry("PE")
				.segment("STANDARD")
				.status("ACTIVE")
				.createdAt(Instant.parse("2026-06-03T20:27:38Z"))
				.updatedAt(Instant.parse("2026-06-03T20:27:38Z"))
				.build();
	}

	@Test
	void saveShouldAssignTemporaryCustomerIdBeforeFirstInsertAndReturnFinalCustomerId() {
		Instant createdAt = Instant.parse("2026-06-03T20:27:38Z");
		List<String> savedCustomerIds = new ArrayList<>();

		Customer customer = Customer.builder()
				.documentType(DocumentType.DNI)
				.documentNumber("12345678")
				.firstName("Juan")
				.lastName("Pérez")
				.email("juan.perez@gmail.com")
				.phone("+51987654321")
				.residenceCountry("PE")
				.segment(CustomerSegment.PREMIUM)
				.status(CustomerStatus.ACTIVE)
				.createdAt(createdAt)
				.build();

		when(jpaRepository.save(any(CustomerEntity.class)))
				.thenAnswer(invocation -> {
					CustomerEntity firstSaved = invocation.getArgument(0);
					savedCustomerIds.add(firstSaved.getCustomerId());
					firstSaved.setId(1L);
					return firstSaved;
				})
				.thenAnswer(invocation -> {
					CustomerEntity secondSaved = invocation.getArgument(0);
					savedCustomerIds.add(secondSaved.getCustomerId());
					return secondSaved;
				});

		StepVerifier.create(adapter.save(customer))
				.assertNext(saved -> {
					assertThat(saved.getCustomerId()).isEqualTo("CUS-000001");
					assertThat(saved.getDocumentNumber()).isEqualTo("12345678");
				})
				.verifyComplete();

		assertThat(savedCustomerIds).hasSize(2);
		assertThat(savedCustomerIds.get(0)).isNotBlank();
		assertThat(savedCustomerIds.get(1)).isEqualTo("CUS-000001");
	}

	@Test
	void findById_whenFound_shouldReturnCustomer() {
		when(jpaRepository.findByCustomerId("CUS-000001"))
				.thenReturn(Optional.of(createSampleEntity()));

		StepVerifier.create(adapter.findById("CUS-000001"))
				.assertNext(c -> {
					assertThat(c.getCustomerId()).isEqualTo("CUS-000001");
					assertThat(c.getDocumentType()).isEqualTo(DocumentType.DNI);
				})
				.verifyComplete();
	}

	@Test
	void findById_whenNotFound_shouldReturnEmpty() {
		when(jpaRepository.findByCustomerId("INVALID"))
				.thenReturn(Optional.empty());

		StepVerifier.create(adapter.findById("INVALID"))
				.verifyComplete();
	}

	@Test
	void findByDocument_whenFound_shouldReturnCustomer() {
		when(jpaRepository.findByDocumentTypeAndDocumentNumber("DNI", "12345678"))
				.thenReturn(Optional.of(createSampleEntity()));

		StepVerifier.create(adapter.findByDocument(DocumentType.DNI, "12345678"))
				.assertNext(c -> assertThat(c.getDocumentNumber()).isEqualTo("12345678"))
				.verifyComplete();
	}

	@Test
	void existsByDocument_whenExists_shouldReturnTrue() {
		when(jpaRepository.existsByDocumentTypeAndDocumentNumber("DNI", "12345678"))
				.thenReturn(true);

		StepVerifier.create(adapter.existsByDocument(DocumentType.DNI, "12345678"))
				.assertNext(exists -> assertThat(exists).isTrue())
				.verifyComplete();
	}

	@Test
	void update_whenFound_shouldUpdateAndReturn() {
		CustomerEntity entity = createSampleEntity();
		when(jpaRepository.findByCustomerId("CUS-000001"))
				.thenReturn(Optional.of(entity));
		when(jpaRepository.save(any(CustomerEntity.class)))
				.thenAnswer(inv -> inv.getArgument(0));

		Customer updated = Customer.builder()
				.customerId("CUS-000001")
				.documentType(DocumentType.DNI)
				.documentNumber("12345678")
				.firstName("Juan")
				.lastName("Perez")
				.email("nuevo@email.com")
				.phone("988777666")
				.residenceCountry("PE")
				.segment(CustomerSegment.PREMIUM)
				.status(CustomerStatus.ACTIVE)
				.createdAt(Instant.parse("2026-06-03T20:27:38Z"))
				.updatedAt(Instant.parse("2026-06-03T21:00:00Z"))
				.build();

		StepVerifier.create(adapter.update(updated))
				.assertNext(c -> {
					assertThat(c.getEmail()).isEqualTo("nuevo@email.com");
					assertThat(c.getSegment()).isEqualTo(CustomerSegment.PREMIUM);
				})
				.verifyComplete();

		verify(jpaRepository).save(any(CustomerEntity.class));
	}
}

