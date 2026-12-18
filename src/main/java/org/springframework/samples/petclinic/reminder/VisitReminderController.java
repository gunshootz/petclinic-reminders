package org.springframework.samples.petclinic.reminder;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class VisitReminderController {

	private final VisitReminderService reminderService;
	private final OwnerRepository owners;

	public VisitReminderController(VisitReminderService reminderService,
								   OwnerRepository owners) {
		this.reminderService = reminderService;
		this.owners = owners;
	}

	@GetMapping("/reminders")
	public String list(@RequestParam(name = "filter", defaultValue = "upcoming") String filter,
					   Model model) {
		model.addAttribute("reminders", reminderService.getReminders(filter));
		model.addAttribute("filter", filter);
		model.addAttribute("today", LocalDate.now());
		return "reminders/list";
	}

	@PostMapping("/owners/{ownerId}/pets/{petId}/visits/{visitId}/reminders")
	public String save(@PathVariable("ownerId") int ownerId,
					   @PathVariable("petId") int petId,
					   @PathVariable("visitId") int visitId,
					   @RequestParam(name = "dueDate", defaultValue = "") String dueDateRaw,
					   @RequestParam(name = "comment", defaultValue = "") String comment,
					   RedirectAttributes redirectAttributes) {
		try {
			requireVisit(ownerId, petId, visitId);
			LocalDate dueDate = parseDate(dueDateRaw);
			reminderService.saveForVisit(petId, visitId, dueDate, comment);
			redirectAttributes.addFlashAttribute(
				"reminderMessage", "Напоминание сохранено.");
		} catch (IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute("reminderError", ex.getMessage());
		}
		return "redirect:/owners/" + ownerId;
	}

	@PostMapping("/reminders/{id}/date")
	public String changeDate(@PathVariable("id") int reminderId,
							 @RequestParam(name = "dueDate", defaultValue = "") String dueDateRaw,
							 RedirectAttributes redirectAttributes) {
		try {
			reminderService.updateDate(reminderId, parseDate(dueDateRaw));
			redirectAttributes.addFlashAttribute(
				"reminderMessage", "Дата напоминания изменена.");
		} catch (IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute("reminderError", ex.getMessage());
		}
		return "redirect:/reminders";
	}

	@PostMapping("/reminders/{id}/complete")
	public String complete(@PathVariable("id") int reminderId,
						   RedirectAttributes redirectAttributes) {
		try {
			reminderService.markCompleted(reminderId);
			redirectAttributes.addFlashAttribute(
				"reminderMessage", "Напоминание отмечено выполненным.");
		} catch (IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute("reminderError", ex.getMessage());
		}
		return "redirect:/reminders";
	}

	private LocalDate parseDate(String raw) {
		if (raw == null || raw.trim().isEmpty()) {
			throw new IllegalArgumentException("Дата повторного обращения обязательна.");
		}

		try {
			return LocalDate.parse(raw.trim());
		} catch (DateTimeParseException ex) {
			throw new IllegalArgumentException(
				"Некорректная дата. Используйте формат ГГГГ-ММ-ДД.");
		}
	}

	private void requireVisit(int ownerId, int petId, int visitId) {
		Owner owner = owners.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException(
				"Владелец с id=" + ownerId + " не найден."));

		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new IllegalArgumentException(
				"Питомец с id=" + petId + " не принадлежит владельцу id=" + ownerId + ".");
		}

		boolean exists = pet.getVisits().stream()
			.anyMatch(v -> v.getId() != null && v.getId() == visitId);

		if (!exists) {
			throw new IllegalArgumentException(
				"Посещение с id=" + visitId + " не принадлежит питомцу id=" + petId + ".");
		}
	}
}
