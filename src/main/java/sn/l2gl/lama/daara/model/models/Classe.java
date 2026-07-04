package sn.l2gl.lama.daara.model.models;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;


@Entity
@Table(name = "classes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Classe implements Serializable {


    @Id
    @Column(length = 200, unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private String libelle;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Niveau niveau;


    @ManyToOne(optional = false)
    @JoinColumn(name = "maitre_matricule", nullable = false)
    private Maitre maitre;
}