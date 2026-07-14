package com.gestioncontacts;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.stereotype.Service;

/**
 * com.gestioncontacts.ContactService
 * Contient toute la logique métier : gestion de la liste des contacts,
 * validation des règles de gestion, et sauvegarde/chargement sur fichier.
 */
@Service
public class ContactService {

    private final List<Contact> contacts = new ArrayList<>();
    private int prochainId = 1;

    // Regex simple mais suffisante pour valider un format d'email classique
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    private static final String NOM_FICHIER = "contacts.csv";

    /**
     * Ajoute un nouveau contact après validation des règles de gestion :
     * - le téléphone ne doit pas déjà exister
     * - l'email doit être dans un format valide
     */
    public Contact ajouterContact(String nom, String telephone, String email, String adresse)
            throws TelephoneExisteDejaException, EmailInvalideException {

        verifierTelephoneUnique(telephone, -1);
        verifierFormatEmail(email);

        Contact contact = new Contact(prochainId, nom, telephone, email, adresse);
        contacts.add(contact);
        prochainId++;
        return contact;
    }

    /**
     * Modifie un contact existant identifié par son id.
     * Les mêmes règles de gestion s'appliquent (téléphone unique, email valide),
     * en excluant le contact lui-même de la vérification d'unicité.
     */
    public void modifierContact(int id, String nom, String telephone, String email, String adresse)
            throws ContactIntrouvableException, TelephoneExisteDejaException, EmailInvalideException {

        Contact contact = trouverParId(id);

        verifierTelephoneUnique(telephone, id);
        verifierFormatEmail(email);

        contact.setNom(nom);
        contact.setTelephone(telephone);
        contact.setEmail(email);
        contact.setAdresse(adresse);
    }

    /**
     * Supprime un contact identifié par son id.
     */
    public void supprimerContact(int id) throws ContactIntrouvableException {
        Contact contact = trouverParId(id);
        contacts.remove(contact);
    }

    /**
     * Recherche les contacts dont le nom contient la chaîne donnée (insensible à la casse).
     */
    public List<Contact> rechercherParNom(String nom) {
        List<Contact> resultats = new ArrayList<>();
        for (Contact c : contacts) {
            if (c.getNom().toLowerCase().contains(nom.toLowerCase())) {
                resultats.add(c);
            }
        }
        return resultats;
    }

    /**
     * Recherche un contact par numéro de téléphone exact.
     * Retourne null si aucun contact ne correspond.
     */
    public Contact rechercherParTelephone(String telephone) {
        for (Contact c : contacts) {
            if (c.getTelephone().equals(telephone)) {
                return c;
            }
        }
        return null;
    }

    /**
     * Retourne la liste complète des contacts.
     */
    public List<Contact> afficherTousLesContacts() {
        return contacts;
    }

    /**
     * Sauvegarde tous les contacts dans un fichier CSV.
     */
    public void sauvegarder() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(NOM_FICHIER))) {
            for (Contact c : contacts) {
                writer.write(c.versligneCsv());
                writer.newLine();
            }
        }
    }

    public Contact rechercherParId(int id) throws Exception {

        String sql = """
            SELECT *
            FROM contacts
            WHERE id = ?
            """;

        try (
                Connection connexion = Database.getConnection();
                PreparedStatement statement =
                        connexion.prepareStatement(sql)
        ) {
            statement.setInt(1, id);

            ResultSet resultat = statement.executeQuery();

            if (resultat.next()) {
                return new Contact(
                        resultat.getInt("id"),
                        resultat.getString("nom"),
                        resultat.getString("telephone"),
                        resultat.getString("email"),
                        resultat.getString("adresse")
                );
            }

            throw new Exception("Contact introuvable.");

        } catch (SQLException e) {
            throw new Exception(
                    "Erreur lors de la recherche : "
                            + e.getMessage()
            );
        }
    }

    /**
     * Charge les contacts depuis le fichier CSV au démarrage.
     * Si le fichier n'existe pas encore, ne fait rien (premier lancement).
     */
    public void charger() throws IOException {
        File fichier = new File(NOM_FICHIER);
        if (!fichier.exists()) {
            return;
        }

        contacts.clear();
        int idMax = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(fichier))) {
            String ligne;
            while ((ligne = reader.readLine()) != null) {
                if (ligne.isBlank()) {
                    continue;
                }
                Contact contact = Contact.depuisLigneCsv(ligne);
                contacts.add(contact);
                if (contact.getId() > idMax) {
                    idMax = contact.getId();
                }
            }
        }

        prochainId = idMax + 1;
    }

    // --- Méthodes privées de validation ---

    private Contact trouverParId(int id) throws ContactIntrouvableException {
        for (Contact c : contacts) {
            if (c.getId() == id) {
                return c;
            }
        }
        throw new ContactIntrouvableException(id);
    }

    private void verifierTelephoneUnique(String telephone, int idAIgnorer)
            throws TelephoneExisteDejaException {
        for (Contact c : contacts) {
            if (c.getTelephone().equals(telephone) && c.getId() != idAIgnorer) {
                throw new TelephoneExisteDejaException(telephone);
            }
        }
    }

    private void verifierFormatEmail(String email) throws EmailInvalideException {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new EmailInvalideException(email);
        }
    }
}
