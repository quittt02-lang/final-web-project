package com.example.demo;

import jakarta.persistence.*;

@Entity
@Table(name = "poll_votes", uniqueConstraints =
    @UniqueConstraint(columnNames = {"poll_id", "voter"}))
public class Vote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    // Вариант определяют номер опроса и номер ответа в нём.
    @ManyToOne(optional = false)
    @JoinColumns({
        @JoinColumn(name = "poll_id", referencedColumnName = "poll_id", nullable = false),
        @JoinColumn(name = "option_number", referencedColumnName = "option_number", nullable = false)
    })
    public PollOption option;

    @Column(nullable = false, length = 50)
    public String voter;
}
