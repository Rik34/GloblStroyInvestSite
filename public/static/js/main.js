
document.addEventListener("DOMContentLoaded", function () {

    // Плавная прокрутка к разделам сайта
    document.querySelectorAll('a[href^="#"]').forEach(function (link) {

        link.addEventListener("click", function (event) {

            const targetId = this.getAttribute("href");
            const target = document.querySelector(targetId);

            if (target) {
                event.preventDefault();

                target.scrollIntoView({
                    behavior: "smooth",
                    block: "start"
                });
            }

        });

    });


    // Анимация появления карточек при прокрутке
    const animatedElements = document.querySelectorAll(
        ".service-card, .advantage, .contact-item"
    );

    if ("IntersectionObserver" in window) {

        const observer = new IntersectionObserver(function (entries) {

            entries.forEach(function (entry) {

                if (entry.isIntersecting) {
                    entry.target.classList.add("visible");
                    observer.unobserve(entry.target);
                }

            });

        }, {
            threshold: 0.12
        });

        animatedElements.forEach(function (element) {
            element.classList.add("reveal");
            observer.observe(element);
        });

    }


    // Автоматическое обновление года в подвале
    const yearElement = document.getElementById("current-year");

    if (yearElement) {
        yearElement.textContent = new Date().getFullYear();
    }

});
