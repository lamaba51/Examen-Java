package sn.l2gl.lama.daara.model.models;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;



@Entity
@Table(name = "maitres")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Maitre implements Serializable {


    @Id
    @Column(length = 200, unique = true, nullable = false)
    private String matricule;


    @Column(nullable = false)
    private String nomComplet;

    @Column(unique = true)
    private String telephone;

}