package org.springframework.samples.petclinic.reminder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VisitReminderService {

	public static final int MAX_COMMENT_LENGTH = 500;

	private final VisitReminderRepository reminderRepository;

	public VisitReminderService(VisitReminderRepository reminderRepository) {
		this.reminderRepository = reminderRepository;
	}

	@Transactional(readOnly = true)
	public List<VisitReminder> getReminders(String filter) {
		String f = (filter == null || filter.isBlank())
			? "upcoming"
			: filter.trim().toLowerCase();

		LocalDate today = LocalDate.now();

		return switch (f) {
			case "overdue" -> reminderRepository
				.findByCompletedFalseAndDueDateLessThanOrderByDueDateAscIdAsc(today);
			case "completed" -> reminderRepository
				.findByCompletedTrueOrderByDueDateDescIdDesc();
			default -> reminderRepository
				.findByCompletedFalseAndDueDateGreaterThanEqualOrderByDueDateAscIdAsc(today);
		};
	}

	@Transactional(readOnly = true)
	public Map<Integer, VisitReminder> getReminderMapForVisits(Collection<Integer> visitIds) {
		if (visitIds == null || visitIds.isEmpty()) {
			return Collections.emptyMap();
		}

		Map<Integer, VisitReminder> result = new HashMap<>();
		for (VisitReminder reminder : reminderRepository.findByVisitIdIn(visitIds)) {
			result.put(reminder.getVisitId(), reminder);
		}
		return result;
	}

	@Transactional
	public VisitReminder saveForVisit(Integer petId,
									  Integer visitId,
									  LocalDate dueDate,
									  String rawComment) {
		validatePetId(petId);
		validateVisitId(visitId);
		validateDueDate(dueDate);
		String comment = validateComment(rawComment);

		VisitReminder reminder = reminderRepository.findByVisitId(visitId)
			.orElseGet(VisitReminder::new);

		if (reminder.getId() == null) {
			reminder.setCompleted(false);
			reminder.setCreatedAt(LocalDateTime.now());
		}

		reminder.setPetId(petId);
		reminder.setVisitId(visitId);
		reminder.setDueDate(dueDate);
		reminder.setComment(comment);

		return reminderRepository.save(reminder);
	}

	@Transactional
	public VisitReminder updateDate(Integer reminderId, LocalDate dueDate) {
		validateDueDate(dueDate);

		VisitReminder reminder = reminderRepository.findById(reminderId)
			.orElseThrow(() -> new IllegalArgumentException("Напоминание не найдено."));

		reminder.setDueDate(dueDate);
		return reminderRepository.save(reminder);
	}

	@Transactional
	public VisitReminder markCompleted(Integer reminderId) {
		VisitReminder reminder = reminderRepository.findById(reminderId)
			.orElseThrow(() -> new IllegalArgumentException("Напоминание не найдено."));

		reminder.setCompleted(true);
		return reminderRepository.save(reminder);
	}

	private void validatePetId(Integer petId) {
		if (petId == null || petId <= 0) {
			throw new IllegalArgumentException("Некорректный идентификатор питомца.");
		}
	}

	private void validateVisitId(Integer visitId) {
		if (visitId == null || visitId <= 0) {
			throw new IllegalArgumentException("Некорректный идентификатор посещения.");
		}
	}

	private void validateDueDate(LocalDate dueDate) {
		if (dueDate == null) {
			throw new IllegalArgumentException("Дата повторного обращения обязательна.");
		}
	}

	private String validateComment(String rawComment) {
		if (rawComment == null || rawComment.trim().isEmpty()) {
			throw new IllegalArgumentException("Комментарий обязателен.");
		}

		String comment = rawComment.trim();
		if (comment.length() > MAX_COMMENT_LENGTH) {
			throw new IllegalArgumentException(
				"Комментарий не должен превышать " + MAX_COMMENT_LENGTH + " символов.");
		}
		return comment;
	}
}
