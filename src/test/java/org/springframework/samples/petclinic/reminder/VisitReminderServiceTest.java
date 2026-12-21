package org.springframework.samples.petclinic.reminder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VisitReminderServiceTest {

	@Mock
	private VisitReminderRepository reminderRepository;

	@InjectMocks
	private VisitReminderService reminderService;

	private VisitReminder reminder;

	@BeforeEach
	void setUp() {
		reminder = new VisitReminder();
		reminder.setId(1);
		reminder.setPetId(7);
		reminder.setVisitId(1);
		reminder.setDueDate(LocalDate.now().plusDays(5));
		reminder.setComment("Повторный осмотр");
		reminder.setCompleted(false);
		reminder.setCreatedAt(LocalDateTime.now());
	}

	@Test
	void getReminders_upcoming_delegatesToRepository() {
		LocalDate today = LocalDate.now();
		when(reminderRepository
			.findByCompletedFalseAndDueDateGreaterThanEqualOrderByDueDateAscIdAsc(today))
			.thenReturn(List.of(reminder));

		List<VisitReminder> result = reminderService.getReminders("upcoming");

		assertThat(result).containsExactly(reminder);
		verify(reminderRepository)
			.findByCompletedFalseAndDueDateGreaterThanEqualOrderByDueDateAscIdAsc(today);
	}

	@Test
	void getReminders_overdue_delegatesToRepository() {
		LocalDate today = LocalDate.now();
		when(reminderRepository
			.findByCompletedFalseAndDueDateLessThanOrderByDueDateAscIdAsc(today))
			.thenReturn(List.of(reminder));

		List<VisitReminder> result = reminderService.getReminders("overdue");

		assertThat(result).containsExactly(reminder);
		verify(reminderRepository)
			.findByCompletedFalseAndDueDateLessThanOrderByDueDateAscIdAsc(today);
	}

	@Test
	void getReminders_completed_delegatesToRepository() {
		reminder.setCompleted(true);
		when(reminderRepository.findByCompletedTrueOrderByDueDateDescIdDesc())
			.thenReturn(List.of(reminder));

		List<VisitReminder> result = reminderService.getReminders("completed");

		assertThat(result).containsExactly(reminder);
		verify(reminderRepository).findByCompletedTrueOrderByDueDateDescIdDesc();
	}

	@Test
	void getReminders_defaultFilterIsUpcoming() {
		LocalDate today = LocalDate.now();
		when(reminderRepository
			.findByCompletedFalseAndDueDateGreaterThanEqualOrderByDueDateAscIdAsc(today))
			.thenReturn(List.of(reminder));

		List<VisitReminder> result = reminderService.getReminders(null);

		assertThat(result).containsExactly(reminder);
	}

	@Test
	void saveForVisit_createsNewReminder() {
		LocalDate dueDate = LocalDate.now().plusDays(10);
		when(reminderRepository.findByVisitId(1)).thenReturn(Optional.empty());
		when(reminderRepository.save(any(VisitReminder.class)))
			.thenAnswer(invocation -> invocation.getArgument(0));

		VisitReminder saved = reminderService.saveForVisit(7, 1, dueDate, "  Контрольный осмотр  ");

		assertThat(saved.getId()).isNull();
		assertThat(saved.getPetId()).isEqualTo(7);
		assertThat(saved.getVisitId()).isEqualTo(1);
		assertThat(saved.getDueDate()).isEqualTo(dueDate);
		assertThat(saved.getComment()).isEqualTo("Контрольный осмотр");
		assertThat(saved.isCompleted()).isFalse();
		assertThat(saved.getCreatedAt()).isNotNull();
		verify(reminderRepository).save(any(VisitReminder.class));
	}

	@Test
	void saveForVisit_updatesExistingReminder() {
		LocalDate newDate = LocalDate.now().plusDays(20);
		when(reminderRepository.findByVisitId(1)).thenReturn(Optional.of(reminder));
		when(reminderRepository.save(any(VisitReminder.class)))
			.thenAnswer(invocation -> invocation.getArgument(0));

		VisitReminder saved = reminderService.saveForVisit(7, 1, newDate, "Обновлённый комментарий");

		assertThat(saved.getId()).isEqualTo(1);
		assertThat(saved.getDueDate()).isEqualTo(newDate);
		assertThat(saved.getComment()).isEqualTo("Обновлённый комментарий");
	}

	@Test
	void saveForVisit_rejectsBlankComment() {
		assertThatThrownBy(() -> reminderService.saveForVisit(7, 1, LocalDate.now(), "   "))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("Комментарий обязателен");

		verify(reminderRepository, never()).save(any(VisitReminder.class));
	}

	@Test
	void saveForVisit_rejectsTooLongComment() {
		String tooLong = "а".repeat(VisitReminderService.MAX_COMMENT_LENGTH + 1);

		assertThatThrownBy(() -> reminderService.saveForVisit(7, 1, LocalDate.now(), tooLong))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("не должен превышать");

		verify(reminderRepository, never()).save(any(VisitReminder.class));
	}

	@Test
	void saveForVisit_rejectsNullDueDate() {
		assertThatThrownBy(() -> reminderService.saveForVisit(7, 1, null, "Комментарий"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("Дата повторного обращения обязательна");
	}

	@Test
	void saveForVisit_rejectsInvalidPetId() {
		assertThatThrownBy(() -> reminderService.saveForVisit(0, 1, LocalDate.now(), "Комментарий"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("Некорректный идентификатор питомца");
	}

	@Test
	void updateDate_updatesExistingReminder() {
		LocalDate newDate = LocalDate.now().plusDays(30);
		when(reminderRepository.findById(1)).thenReturn(Optional.of(reminder));
		when(reminderRepository.save(any(VisitReminder.class)))
			.thenAnswer(invocation -> invocation.getArgument(0));

		VisitReminder updated = reminderService.updateDate(1, newDate);

		assertThat(updated.getDueDate()).isEqualTo(newDate);
		verify(reminderRepository).save(reminder);
	}

	@Test
	void updateDate_rejectsNullDate() {
		assertThatThrownBy(() -> reminderService.updateDate(1, null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("Дата повторного обращения обязательна");
	}

	@Test
	void markCompleted_setsCompletedTrue() {
		when(reminderRepository.findById(1)).thenReturn(Optional.of(reminder));
		when(reminderRepository.save(any(VisitReminder.class)))
			.thenAnswer(invocation -> invocation.getArgument(0));

		VisitReminder completed = reminderService.markCompleted(1);

		assertThat(completed.isCompleted()).isTrue();
		verify(reminderRepository).save(reminder);
	}

	@Test
	void markCompleted_throwsWhenNotFound() {
		when(reminderRepository.findById(99)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> reminderService.markCompleted(99))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("Напоминание не найдено");
	}

	@Test
	void getReminderMapForVisits_buildsMapByVisitId() {
		when(reminderRepository.findByVisitIdIn(List.of(1, 2)))
			.thenReturn(List.of(reminder));

		Map<Integer, VisitReminder> result =
			reminderService.getReminderMapForVisits(List.of(1, 2));

		assertThat(result).containsEntry(1, reminder);
		assertThat(result).doesNotContainKey(2);
	}

	@Test
	void getReminderMapForVisits_returnsEmptyForEmptyInput() {
		Map<Integer, VisitReminder> result =
			reminderService.getReminderMapForVisits(List.of());

		assertThat(result).isEmpty();
		verify(reminderRepository, never()).findByVisitIdIn(any());
	}
}
