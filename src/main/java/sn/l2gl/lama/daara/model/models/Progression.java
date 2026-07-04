package sn.l2gl.lama.daara.model.models;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDate;


@Entity
@Table(name = "progressions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Progression implements Serializable {


    private static final long serialVersionUID = 1L;


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(optional = false)
    @JoinColumn(name = "talibe_matricule", nullable = false)
    private Talibe talibe;


    @Column(nullable = false)
    private String sourate;


    @Column(nullable = false)
    private int nombreVersets;


    @Column(nullable = false)
    private LocalDate dateEvaluation;


    private String appreciation;
}