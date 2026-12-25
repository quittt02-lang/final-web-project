package com.example.demo;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/polls")
public class PollController {
    private final PollRepository polls;
    private final PollOptionRepository options;
    private final VoteRepository votes;

    public PollController(PollRepository polls, PollOptionRepository options, VoteRepository votes) {
        this.polls = polls;
        this.options = options;
        this.votes = votes;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<Poll> getPolls() {
        List<Poll> list = polls.findAll(Sort.by("id").descending());
        for (Poll poll : list) {
            for (PollOption option : options.findByPollIdOrderByNumber(poll.id)) {
                poll.options.add(option.text);
            }
            poll.counts = new int[poll.options.size()];
            for (Vote vote : votes.findByOptionPollId(poll.id)) {
                poll.counts[vote.option.number]++;
            }
        }
        return list;
    }

    // Только администратор может создавать и редактировать опросы.
    @PostMapping(consumes = "application/json")
    @Transactional
    public Long save(@RequestBody Poll form, HttpSession session) {
        if (!Boolean.TRUE.equals(session.getAttribute("admin"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        String question = checkText(form.question, 150);
        if (form.id != null) {
            Poll poll = polls.findById(form.id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            poll.question = question;
            return polls.save(poll).id;
        }
        return create(question, form.options);
    }

    private Long create(String question, List<String> answers) {
        if (answers == null || answers.size() < 2 || answers.size() > 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        Poll poll = new Poll();
        poll.question = question;
        polls.save(poll);
        for (int i = 0; i < answers.size(); i++) {
            String text = checkText(answers.get(i), 80);
            for (int j = 0; j < i; j++) {
                if (text.equalsIgnoreCase(answers.get(j).strip())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
                }
            }
            PollOption option = new PollOption();
            option.poll = poll;
            option.number = i;
            option.text = text;
            options.save(option);
        }
        return poll.id;
    }

    private String checkText(String text, int limit) {
        if (text == null || text.isBlank() || text.strip().length() > limit) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return text.strip();
    }

    @PostMapping(value = "/{id}/vote", consumes = "application/json")
    public void vote(@PathVariable Long id, @RequestBody Answer answer) {
        if (answer.choice == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        Vote vote = new Vote();
        vote.voter = checkText(answer.voter, 50);
        vote.option = options.findById(new PollOption.Key(id, answer.choice)).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        try {
            votes.save(vote);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    public record Answer(Integer choice, String voter) {}

    // Сначала удаляем голоса, затем варианты, затем сам опрос.
    @PostMapping(value = "/{id}/delete", consumes = "application/json")
    @Transactional
    public void delete(@PathVariable Long id, HttpSession session) {
        if (!Boolean.TRUE.equals(session.getAttribute("admin"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (!polls.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        votes.deleteAll(votes.findByOptionPollId(id));
        options.deleteAll(options.findByPollIdOrderByNumber(id));
        polls.deleteById(id);
    }

    // Примеры добавляем только при первом запуске локальной базы.
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void examples() {
        if (DemoApplication.firstRun && polls.count() == 0) {
            create("Где удобнее готовиться к занятиям?", List.of("Дома", "В библиотеке", "В кафе"));
            Long id = create("Куда пойдём в выходные?", List.of("В кино", "В парк", "На выставку"));
            vote(id, new Answer(0, "demo-1"));
            vote(id, new Answer(1, "demo-2"));
            vote(id, new Answer(1, "demo-3"));
        }
    }
}
