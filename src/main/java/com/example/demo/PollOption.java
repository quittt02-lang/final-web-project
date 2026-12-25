package com.example.demo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "poll_options")
@IdClass(PollOption.Key.class)
public class PollOption {
    // В каждом опросе варианты нумеруются заново с нуля.
    public record Key(Long poll, int number) implements Serializable {}

    @Id
    @ManyToOne
    @JoinColumn(name = "poll_id")
    public Poll poll;

    @Id
    @Column(name = "option_number")
    public int number;

    @Column(name = "option_text", nullable = false, length = 80)
    public String text;
}
