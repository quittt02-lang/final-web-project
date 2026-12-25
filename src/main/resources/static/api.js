// Общие для двух страниц функции.
function field(id) {
    return document.getElementById(id);
}

function error(text) {
    field("message").textContent = text;
}

// Без данных читаем с сервера. С данными отправляем форму.
async function request(url, data) {
    error("");
    try {
        let response;
        if (data) {
            response = await fetch(url, {
                method: "POST",
                headers: {"Content-Type": "application/json"},
                body: JSON.stringify(data)
            });
        } else {
            response = await fetch(url);
        }

        if (response.ok) {
            if (data) return true;
            return await response.json();
        }

        if (response.status == 401) error("Неверный логин или пароль.");
        else if (response.status == 403) error("Войдите снова. Обновите страницу входа.");
        else if (response.status == 409) error("Ваш голос уже учтён.");
        else if (response.status == 400) error("Проверьте вопрос и варианты ответа.");
        else if (response.status == 404) error("Опрос или ответ не найден. Обновите страницу.");
        else error("Ошибка сервера. Попробуйте позже.");
    } catch {
        error("Нет связи с сервером. Проверьте запуск Spring.");
    }
    return null;
}
