const login = field("login");
const editor = field("editor");
const select = field("select");
const question = field("question");
const answers = field("answers");

async function start() {
    const admin = await request("/admin");
    if (admin == null) return;
    login.hidden = admin;
    editor.hidden = !admin;
    if (!admin) return;

    const polls = await request("/polls");
    if (!polls) return;
    for (const poll of polls) {
        select.add(new Option(poll.question, poll.id));
    }
}

login.onsubmit = async function (event) {
    event.preventDefault();
    const ok = await request("/login", {
        name: field("name").value.trim(),
        password: field("password").value
    });
    if (ok) location.reload();
};

field("logout").onclick = async function () {
    if (await request("/logout", {})) location.reload();
};

// При редактировании меняется только текст вопроса.
select.onchange = function () {
    const edit = select.value != "";
    field("newOptions").hidden = edit;
    field("hint").hidden = !edit;
    field("delete").hidden = !edit;
    answers.disabled = edit;
    question.value = "";
    if (edit) question.value = select.options[select.selectedIndex].text;
};

field("delete").onclick = async function () {
    const title = select.options[select.selectedIndex].text;
    if (!confirm("Удалить опрос «" + title + "» вместе со всеми вариантами и голосами?")) return;
    if (await request("/polls/" + select.value + "/delete", {})) location.href = "/";
};

editor.onsubmit = async function (event) {
    event.preventDefault();
    const data = {question: question.value.trim(), options: []};
    if (!data.question) return error("Введите вопрос.");

    if (select.value) {
        data.id = Number(select.value);
    } else {
        const lines = answers.value.trim().split("\n");
        if (lines.length < 2 || lines.length > 8) return error("Нужно от 2 до 8 ответов.");
        const used = [];
        for (const line of lines) {
            const text = line.trim();
            if (!text || text.length > 80) return error("Каждый ответ должен содержать от 1 до 80 символов.");
            if (used.includes(text.toLowerCase())) return error("Ответы должны отличаться.");
            used.push(text.toLowerCase());
            data.options.push(text);
        }
    }
    if (await request("/polls", data)) location.href = "/";
};

start();

