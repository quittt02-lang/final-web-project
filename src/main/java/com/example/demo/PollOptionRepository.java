package com.example.demo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PollOptionRepository extends JpaRepository<PollOption, PollOption.Key> {
    List<PollOption> findByPollIdOrderByNumber(Long pollId);
}
