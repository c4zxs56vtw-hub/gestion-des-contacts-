import java.util.List;
import java.util.Scanner;

/**
 * Point d'entrée du programme.
 * Permet de gérer les contacts avec une base de données SQLite.
 */
public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // Création de la base et de la table si elles n'existent pas
        Database.creerTable();

        ContactService service = new ContactService();

        boolean continuer = true;

        while (continuer) {

            afficherMenu();

            String choix = scanner.nextLine().trim();

            switch (choix) {

                case "1":
                    ajouterContact(scanner, service);
                    break;

                case "2":
                    modifierContact(scanner, service);
                    break;

                case "3":
                    supprimerContact(scanner, service);
                    break;

                case "4":
                    rechercher(scanner, service);
                    break;

                case "5":
                    afficherTous(service);
                    break;

                case "0":
                    continuer = false;
                    break;

                default:
                    System.out.println(
                            "Choix invalide. Veuillez réessayer."
                    );
            }
        }

        scanner.close();

        System.out.println("Au revoir !");
    }

    /**
     * Affiche le menu principal.
     */
    private static void afficherMenu() {

        System.out.println("\n==============================");
        System.out.println("   GESTIONNAIRE DE CONTACTS");
        System.out.println("==============================");
        System.out.println("1. Ajouter un contact");
        System.out.println("2. Modifier un contact");
        System.out.println("3. Supprimer un contact");
        System.out.println("4. Rechercher un contact");
        System.out.println("5. Afficher tous les contacts");
        System.out.println("0. Quitter");
        System.out.print("Votre choix : ");
    }

    /**
     * Ajoute un contact dans la base de données.
     */
    private static void ajouterContact(
            Scanner scanner,
            ContactService service
    ) {

        System.out.print("Nom : ");
        String nom = scanner.nextLine().trim();

        System.out.print("Téléphone : ");
        String telephone = scanner.nextLine().trim();

        System.out.print("Email : ");
        String email = scanner.nextLine().trim();

        System.out.print("Adresse : ");
        String adresse = scanner.nextLine().trim();

        try {

            Contact contact = service.ajouterContact(
                    nom,
                    telephone,
                    email,
                    adresse
            );

            System.out.println(
                    "Contact ajouté avec succès."
            );

            System.out.println(contact);

        } catch (Exception e) {

            System.out.println(
                    "Erreur : " + e.getMessage()
            );
        }
    }

    /**
     * Modifie un contact existant.
     */
    private static void modifierContact(
            Scanner scanner,
            ContactService service
    ) {

        int id = lireEntier(
                scanner,
                "ID du contact à modifier : "
        );

        System.out.print("Nouveau nom : ");
        String nom = scanner.nextLine().trim();

        System.out.print("Nouveau téléphone : ");
        String telephone = scanner.nextLine().trim();

        System.out.print("Nouvel email : ");
        String email = scanner.nextLine().trim();

        System.out.print("Nouvelle adresse : ");
        String adresse = scanner.nextLine().trim();

        try {

            service.modifierContact(
                    id,
                    nom,
                    telephone,
                    email,
                    adresse
            );

            System.out.println(
                    "Contact modifié avec succès."
            );

        } catch (Exception e) {

            System.out.println(
                    "Erreur : " + e.getMessage()
            );
        }
    }

    /**
     * Supprime un contact.
     */
    private static void supprimerContact(
            Scanner scanner,
            ContactService service
    ) {

        int id = lireEntier(
                scanner,
                "ID du contact à supprimer : "
        );

        try {

            service.supprimerContact(id);

            System.out.println(
                    "Contact supprimé avec succès."
            );

        } catch (Exception e) {

            System.out.println(
                    "Erreur : " + e.getMessage()
            );
        }
    }

    /**
     * Recherche un contact par nom ou téléphone.
     */
    private static void rechercher(
            Scanner scanner,
            ContactService service
    ) {

        System.out.println("\nRechercher par :");
        System.out.println("1. Nom");
        System.out.println("2. Téléphone");
        System.out.print("Votre choix : ");

        String choix = scanner.nextLine().trim();

        if (choix.equals("1")) {

            rechercherParNom(scanner, service);

        } else if (choix.equals("2")) {

            rechercherParTelephone(scanner, service);

        } else {

            System.out.println("Choix invalide.");
        }
    }

    /**
     * Recherche des contacts par nom.
     */
    private static void rechercherParNom(
            Scanner scanner,
            ContactService service
    ) {

        System.out.print("Nom à rechercher : ");

        String nom = scanner.nextLine().trim();

        List<Contact> resultats =
                service.rechercherParNom(nom);

        if (resultats.isEmpty()) {

            System.out.println(
                    "Aucun contact trouvé."
            );

        } else {

            System.out.println(
                    "\nContacts trouvés :"
            );

            for (Contact contact : resultats) {
                System.out.println(contact);
            }
        }
    }

    /**
     * Recherche un contact par téléphone.
     */
    private static void rechercherParTelephone(
            Scanner scanner,
            ContactService service
    ) {

        System.out.print(
                "Téléphone à rechercher : "
        );

        String telephone =
                scanner.nextLine().trim();

        Contact contact =
                service.rechercherParTelephone(telephone);

        if (contact == null) {

            System.out.println(
                    "Aucun contact trouvé."
            );

        } else {

            System.out.println(
                    "Contact trouvé :"
            );

            System.out.println(contact);
        }
    }

    /**
     * Affiche tous les contacts de la base.
     */
    private static void afficherTous(
            ContactService service
    ) {

        List<Contact> contacts =
                service.afficherTousLesContacts();

        if (contacts.isEmpty()) {

            System.out.println(
                    "Aucun contact enregistré."
            );

        } else {

            System.out.println("\nListe des contacts :");

            System.out.println(
                    "----------------------------------------------"
            );

            for (Contact contact : contacts) {
                System.out.println(contact);
            }

            System.out.println(
                    "----------------------------------------------"
            );

            System.out.println(
                    "Nombre total de contacts : "
                            + contacts.size()
            );
        }
    }

    /**
     * Lit un nombre entier saisi par l'utilisateur.
     */
    private static int lireEntier(
            Scanner scanner,
            String message
    ) {

        while (true) {

            System.out.print(message);

            String saisie =
                    scanner.nextLine().trim();

            try {

                return Integer.parseInt(saisie);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Veuillez saisir un nombre entier valide."
                );
            }
        }
    }
}