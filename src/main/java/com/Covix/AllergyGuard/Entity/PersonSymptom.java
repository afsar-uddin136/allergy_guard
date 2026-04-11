package com.Covix.AllergyGuard.Entity;

import com.Covix.AllergyGuard.Entity.Person;
import com.Covix.AllergyGuard.Entity.Symptom;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "person_symptoms")
@Data
public class PersonSymptom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ps_id") // ডাটাবেসের কলাম নাম
    private int psId;       // জাভার ভেরিয়েবল নাম (ps_id থেকে psId করলাম)

    @ManyToOne
    @JoinColumn(name = "person_id")
    private Person person;

    @ManyToOne
    @JoinColumn(name = "symptom_id")
    private Symptom symptom;

    private String severity;
}