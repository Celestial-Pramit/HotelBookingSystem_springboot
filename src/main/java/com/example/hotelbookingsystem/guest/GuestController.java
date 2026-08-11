package com.example.hotelbookingsystem.guest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/guests")
public class GuestController {

    private final GuestService guestService;

    // List + Search
    @GetMapping
    public String list(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        model.addAttribute("guests", guestService.search(keyword));
        model.addAttribute("guest", new Guest());
        return "guest";
    }
//both are same bcz of search method
    // Add form
    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("guests", guestService.getAll());
        model.addAttribute("guest", new Guest());
        return "guest";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute Guest guest, BindingResult bindingResult, Model model) {
        log.info("Guest submitted: {}", guest);

        if (bindingResult.hasErrors()) {
            model.addAttribute("guests", guestService.getAll());//list jate show kore
            return "guest";
        }

        guestService.save(guest);
        log.info("Guest {} has been saved", guest.getId());

        return "redirect:/guests";
    }

    // Edit form
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Integer id, Model model) {
        model.addAttribute("guests", guestService.getAll());
        model.addAttribute("guest", guestService.getById(id));
        return "guest";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute Guest guest, BindingResult bindingResult, Model model) {
        log.info("Guest updated: {}", guest);

        if (bindingResult.hasErrors()) {
            model.addAttribute("guests", guestService.getAll());
            return "guest";
        }

        guestService.save(guest);
        log.info("Guest {} has been updated", guest.getId());

        return "redirect:/guests";
    }

    // Delete
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        if (!guestService.deleteById(id)) {
            redirectAttributes.addFlashAttribute("error",
                    "Cannot delete this guest because they have existing bookings. Delete those bookings first.");
            return "redirect:/guests";
        }
        log.info("Guest {} has been deleted", id);
        return "redirect:/guests";
    }
}
