package com.gestioncontacts;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping("/")
    public String accueil(Model model) {

        model.addAttribute(
                "contacts",
                contactService.afficherTousLesContacts()
        );

        return "index";
    }

    @PostMapping("/contacts/ajouter")
    public String ajouterContact(
            @RequestParam String nom,
            @RequestParam String telephone,
            @RequestParam String email,
            @RequestParam(required = false) String adresse
    ) {
        try {
            contactService.ajouterContact(nom, telephone, email, adresse);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/";
    }
}