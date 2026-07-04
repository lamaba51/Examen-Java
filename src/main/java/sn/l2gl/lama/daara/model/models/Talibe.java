package sn.l2gl.lama.daara.model.models;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDate;


@Entity
@Table(name = "talibes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Talibe implements Serializable {


    @Id
    @Column(length = 200, unique = true, nullable = false)
    private String matricule;


    @Column(nullable = false)
    private String prenom;


    @Column(nullable = false)
    private String nom;


    private LocalDate dateNaissance;


    private String nomTuteur;


    private String telephoneTuteur;


    @ManyToOne(optional = false)
    @JoinColumn(name = "classe_code", nullable = false)
    private Classe classe;
}