package com.example.projet_dev.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "admin")
public class Admin extends Utilisateur {

    public Admin() {
        setRole(Role.ROLE_ADMIN);
    }
    // gererUtilisateurs(), gererCentres(), gererHopitaux()
    // -> implemented later in AdminService when the other entities exist
}
