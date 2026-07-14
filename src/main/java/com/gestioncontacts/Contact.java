package com.gestioncontacts;

public class Contact {
private  int id;
private String nom;
private String telephone;
private String email;
private String adresse;

public Contact(int id, String nom, String telephone, String email, String adresse){
    this.nom =nom;
    this.id =id;
    this.adresse= adresse;
    this.email =email;
    this.telephone= telephone;
}

    public int getId() {
        return id;
    }
    public String getNom(){
    return nom;
    }

    public String getAdresse() {
        return adresse;
    }

    public String getEmail() {
        return email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setId(int id) {
        this.id = id;
    }
    public void setNom(String nom){
     this.nom =nom;
    }
    public void setTelephone(String telephone){
    this.telephone=telephone;
    }
    public void setEmail(String email){
    this.email =email;

    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    /**convertit le contact  en ligne Csv()**/

    public String versligneCsv(){
        return id +","+nom+","+telephone+","+email+","+adresse;
    }

    /**
     * Reconstruit un com.gestioncontacts.Contact à partir d'une ligne CSV lue dans le fichier.
     */
    public static Contact depuisLigneCsv(String ligne) {
        String[] champs = ligne.split(",", -1);
        int id = Integer.parseInt(champs[0].trim());
        String nom = champs[1].trim();
        String telephone = champs[2].trim();
        String email = champs[3].trim();
        String adresse = champs[4].trim();
        return new Contact(id, nom, telephone, email, adresse);
    }
    @Override
    public String toString() {
        return "ID: " + id + " | Nom: " + nom + " | Téléphone: " + telephone + " | Email: " + email + " | Adresse: " + adresse;
    }


}
