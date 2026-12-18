package org.springframework.samples.petclinic.reminder;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitReminderRepository extends JpaRepository<VisitReminder, Integer> {

	Optional<VisitReminder> findByVisitId(Integer visitId);

	List<VisitReminder> findByCompletedFalseAndDueDateGreaterThanEqualOrderByDueDateAscIdAsc(
		LocalDate dueDate);

	List<VisitReminder> findByCompletedFalseAndDueDateLessThanOrderByDueDateAscIdAsc(
		LocalDate dueDate);

	List<VisitReminder> findByCompletedTrueOrderByDueDateDescIdDesc();

	List<VisitReminder> findByVisitIdIn(Collection<Integer> visitIds);
}
