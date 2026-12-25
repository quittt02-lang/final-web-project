const vote = field("vote");
const results = field("results");
let current;

// Номер этого браузера сохраняется после обновления страницы.
if (!localStorage.getItem("voter")) {
    localStorage.setItem("voter", crypto.randomUUID());
}

async function load() {
    const polls = await request("/polls");
    if (!polls) return;
    field("list").textContent = "";
    field("home").hidden = false;
    field("poll").hidden = true;
    if (polls.length == 0) field("list").textContent = "Опросов пока нет.";

    for (const poll of polls) {
        let total = 0;
        for (const count of poll.counts) {
            total = total + count;
        }
        const button = document.createElement("button");
        const title = document.createElement("strong");
        const info = document.createElement("small");
        title.textContent = poll.question;
        info.textContent = "Голосов: " + total + "  →";
        button.append(title, info);
        button.onclick = function () {
            show(poll, total);
        };
        field("list").append(button);
        if (current && current.id == poll.id) show(poll, total);
    }
}

function show(poll, total) {
    error("");
    current = poll;
    field("home").hidden = true;
    field("poll").hidden = false;
    field("title").textContent = poll.question;
    field("status").textContent = "Всего голосов: " + total;
    vote.hidden = localStorage.getItem("voted-" + poll.id) == "yes";
    if (vote.hidden) {
        field("status").textContent += " · Вы проголосовали";
        results.open = true;
    }

    field("choices").textContent = "";
    field("bars").textContent = "";
    for (let i = 0; i < poll.options.length; i++) {
        // Вариант ответа.
        const label = document.createElement("label");
        const radio = document.createElement("input");
        radio.type = "radio";
        radio.name = "choice";
        radio.value = i;
        radio.required = true;
        label.append(radio, " " + poll.options[i]);
        field("choices").append(label);

        // Результат для этого же варианта.
        let percent = 0;
        if (total > 0) percent = Math.round(poll.counts[i] * 100 / total);
        const text = document.createElement("p");
        text.textContent = poll.options[i] + " — " + percent + "% (" + poll.counts[i] + ")";
        const bar = document.createElement("progress");
        bar.max = 100;
        bar.value = percent;
        field("bars").append(text, bar);
    }
}

vote.onsubmit = async function (event) {
    event.preventDefault();
    const id = current.id;
    const saved = await request("/polls/" + id + "/vote", {
        choice: Number(vote.elements.choice.value),
        voter: localStorage.getItem("voter")
    });
    if (saved) {
        localStorage.setItem("voted-" + id, "yes");
        await load();
    }
};

field("refresh").onclick = load;
load();


