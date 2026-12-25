package com.example.demo;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "polls")
public class Poll {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 150)
    public String question;

    // Список для обмена с браузером. В базе варианты хранит PollOption.
    @Transient
    public List<String> options = new ArrayList<>();

    // Количество голосов считаем при открытии опроса.
    @Transient
    public int[] counts;
}
