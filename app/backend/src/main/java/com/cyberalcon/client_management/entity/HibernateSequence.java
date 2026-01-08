package com.cyberalcon.client_management.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "hibernate_sequence")
@Getter
@Setter
public class HibernateSequence {

    @Id
    @Column(name = "next_val")
    private Long nextVal;
}
