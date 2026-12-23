
document.addEventListener("DOMContentLoaded", function () {

    const header = document.getElementById("site-header");
    const menuButton = document.querySelector(".menu-toggle");
    const navigation = document.getElementById("main-navigation");
    const yearElement = document.getElementById("current-year");


    // Мобильное меню

    function closeMenu() {

        if (!menuButton || !navigation) {
            return;
        }

        menuButton.classList.remove("active");
        navigation.classList.remove("open");

        menuButton.setAttribute("aria-expanded", "false");
        menuButton.setAttribute("aria-label", "Открыть меню");

        document.body.classList.remove("menu-open");
    }


    if (menuButton && navigation) {

        menuButton.addEventListener("click", function () {

            const isOpen = navigation.classList.toggle("open");

            menuButton.classList.toggle("active", isOpen);
            menuButton.setAttribute("aria-expanded", String(isOpen));

            menuButton.setAttribute(
                "aria-label",
                isOpen ? "Закрыть меню" : "Открыть меню"
            );

            document.body.classList.toggle("menu-open", isOpen);

        });


        // Закрываем меню после перехода по ссылке

        navigation.querySelectorAll("a").forEach(function (link) {

            link.addEventListener("click", function () {
                closeMenu();
            });

        });


        // Закрываем меню по Escape

        document.addEventListener("keydown", function (event) {

            if (event.key === "Escape") {
                closeMenu();
            }

        });


        // Закрываем меню при клике вне него

        document.addEventListener("click", function (event) {

            const clickedInsideMenu = navigation.contains(event.target);
            const clickedMenuButton = menuButton.contains(event.target);

            if (!clickedInsideMenu && !clickedMenuButton) {
                closeMenu();
            }

        });

    }


    // Эффект шапки при прокрутке

    function updateHeader() {

        if (!header) {
            return;
        }

        if (window.scrollY > 25) {
            header.classList.add("scrolled");
        } else {
            header.classList.remove("scrolled");
        }

    }

    window.addEventListener("scroll", updateHeader, {
        passive: true
    });

    updateHeader();


    // Анимация появления элементов

    const animatedElements = document.querySelectorAll(
        ".service-card, .advantage, .contact-item, " +
        ".about-heading, .about-description, .about-image, " +
        ".section-heading, .contacts-heading"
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

    } else {

        animatedElements.forEach(function (element) {
            element.classList.add("visible");
        });

    }


    // Автоматическое обновление года

    if (yearElement) {
        yearElement.textContent = new Date().getFullYear();
    }


    // Плавная прокрутка к разделам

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

});
