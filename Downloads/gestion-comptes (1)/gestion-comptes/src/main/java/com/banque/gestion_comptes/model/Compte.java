package com.banque.gestion_comptes.model;
import jakarta.persistence.*;

@Entity
@Table(name = "comptes")

public class Compte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulaire;

    @Column(nullable = false)
    private double solde;

    @Column(nullable = false)
    private String type;

    public Compte(){
    }

    public Compte(String titulaire, double solde, String type){
        this.titulaire = titulaire;
        this.solde = solde;
        this.type = type;
    }

    public Long getId(){
        return id;
    }
    public String getTitulaire(){
        return titulaire;
    }
    public double getSolde(){
        return solde;
    }

    public String getType() {
        return type;
    }

    public void setId(Long id){
        this.id=id;
    }
    public void setTitulaire(String titulaire){
        this.titulaire=titulaire;
    }

    public void setSolde(double solde) {
        this.solde = solde;
    }

    public void setType(String type) {
        this.type = type;
    }
}
