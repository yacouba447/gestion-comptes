package com.banque.gestion_comptes.service;
import com.banque.gestion_comptes.model.Compte;
import com.banque.gestion_comptes.repository.CompteRepository;
import exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CompteService {

    @Autowired
    private CompteRepository compteRepository;

    public List<Compte> getAllComptes() {
        return compteRepository.findAll();
    }

    public Compte getCompteById(Long id) {
        return compteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compte introuvable avec l'id : " + id));
    }

    public Compte createCompte(Compte compte) {
        return compteRepository.save(compte);
    }

    public Compte updateCompte(Long id, Compte compteDetails) {
        Compte compte = getCompteById(id);
        compte.setTitulaire(compteDetails.getTitulaire());
        compte.setSolde(compteDetails.getSolde());
        compte.setType(compteDetails.getType());
        return compteRepository.save(compte);
    }

    public void deleteCompte(Long id) {
        Compte compte = getCompteById(id);
        compteRepository.delete(compte);
    }
}