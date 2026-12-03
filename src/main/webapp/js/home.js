document.addEventListener("DOMContentLoaded", function () {
    initHeroCarousel();
    initCategoryScroll();
});

function initHeroCarousel() {
    const slides = document.querySelectorAll(".hero-slide");
    const dots = document.querySelectorAll(".hero-dot");
    const previousButton = document.querySelector(".hero-prev");
    const nextButton = document.querySelector(".hero-next");
    const carousel = document.querySelector(".hero-carousel");

    if (
        !slides.length ||
        !dots.length ||
        !previousButton ||
        !nextButton ||
        !carousel
    ) {
        return;
    }

    let currentSlide = 0;
    let autoSlideTimer = null;

    function showSlide(index) {
        if (index < 0) {
            index = slides.length - 1;
        }
        if (index >= slides.length) {
            index = 0;
        }

        currentSlide = index;

        slides.forEach(function (slide, i) {
            slide.classList.toggle("active", i === currentSlide);
        });

        dots.forEach(function (dot, i) {
            dot.classList.toggle("active", i === currentSlide);
        });
    }

    function nextSlide() {
        showSlide(currentSlide + 1);
    }

    function previousSlide() {
        showSlide(currentSlide - 1);
    }

    function startAutoSlide() {
        clearInterval(autoSlideTimer);
        autoSlideTimer = setInterval(nextSlide, 5000);
    }

    function resetAutoSlide() {
        startAutoSlide();
    }

    nextButton.addEventListener("click", function () {
        nextSlide();
        resetAutoSlide();
    });

    previousButton.addEventListener("click", function () {
        previousSlide();
        resetAutoSlide();
    });

    dots.forEach(function (dot, index) {
        dot.addEventListener("click", function () {
            showSlide(index);
            resetAutoSlide();
        });
    });

    carousel.addEventListener("mouseenter", function () {
        clearInterval(autoSlideTimer);
    });

    carousel.addEventListener("mouseleave", function () {
        startAutoSlide();
    });

    showSlide(0);
    startAutoSlide();
}

function initCategoryScroll() {
    const catSection = document.querySelector(".category-section");
    const catContainer = document.getElementById("categoryScrollContainer");
    const catRow = catContainer ? catContainer.querySelector(".category-row") : null;
    const catPrev = document.getElementById("categoryScrollPrev");
    const catNext = document.getElementById("categoryScrollNext");

    if (!catContainer || !catRow) {
        return;
    }

    const originalItems = Array.from(catRow.querySelectorAll(".category-item"));
    if (originalItems.length === 0) {
        return;
    }

    function getSingleSetWidth() {
        if (originalItems.length === 0) return 0;
        const firstLeft = originalItems[0].offsetLeft;
        const firstClone = catRow.querySelector('.category-item[data-clone="true"]');
        if (firstClone) {
            return firstClone.offsetLeft - firstLeft;
        }
        return catRow.scrollWidth;
    }

    // Clone items enough times so the track always overflows smoothly for an infinite right-to-left loop
    function ensureLoopClones() {
        const baseWidth = catRow.scrollWidth;
        const targetMinWidth = Math.max(catContainer.clientWidth * 2 + baseWidth, baseWidth * 2);
        let guard = 0;

        while (catRow.scrollWidth < targetMinWidth && guard < 6) {
            originalItems.forEach(function (item) {
                const clone = item.cloneNode(true);
                clone.setAttribute("data-clone", "true");
                clone.setAttribute("aria-hidden", "true");
                clone.setAttribute("tabindex", "-1");
                catRow.appendChild(clone);
            });
            guard++;
        }
    }

    ensureLoopClones();

    let singleSetWidth = getSingleSetWidth();
    let virtualScroll = catContainer.scrollLeft;
    let isPaused = false;
    let manualScrollUntil = 0;
    let lastTimestamp = null;
    const speedPxPerSec = 46; // Smooth right-to-left movement

    window.addEventListener("resize", function () {
        ensureLoopClones();
        singleSetWidth = getSingleSetWidth();
    });

    function tick(timestamp) {
        if (lastTimestamp === null) {
            lastTimestamp = timestamp;
        }
        const dt = Math.min((timestamp - lastTimestamp) / 1000, 0.05);
        lastTimestamp = timestamp;

        if (!isPaused && performance.now() > manualScrollUntil && singleSetWidth > 0) {
            virtualScroll += speedPxPerSec * dt;
            if (virtualScroll >= singleSetWidth) {
                virtualScroll -= singleSetWidth;
            }
            catContainer.scrollLeft = virtualScroll;
        } else {
            virtualScroll = catContainer.scrollLeft;
        }

        requestAnimationFrame(tick);
    }

    requestAnimationFrame(tick);

    const pauseTarget = catSection || catContainer;
    pauseTarget.addEventListener("mouseenter", function () {
        isPaused = true;
    });
    pauseTarget.addEventListener("mouseleave", function () {
        virtualScroll = catContainer.scrollLeft;
        isPaused = false;
    });
    catContainer.addEventListener("focusin", function () {
        isPaused = true;
    });
    catContainer.addEventListener("focusout", function () {
        virtualScroll = catContainer.scrollLeft;
        isPaused = false;
    });
    catContainer.addEventListener("touchstart", function () {
        isPaused = true;
    }, { passive: true });
    catContainer.addEventListener("touchend", function () {
        manualScrollUntil = performance.now() + 1200;
        virtualScroll = catContainer.scrollLeft;
        isPaused = false;
    }, { passive: true });

    if (catPrev) {
        catPrev.addEventListener("click", function () {
            manualScrollUntil = performance.now() + 700;
            if (catContainer.scrollLeft <= 10 && singleSetWidth > 0) {
                catContainer.scrollLeft += singleSetWidth;
            }
            catContainer.scrollBy({ left: -280, behavior: "smooth" });
        });
    }

    if (catNext) {
        catNext.addEventListener("click", function () {
            manualScrollUntil = performance.now() + 700;
            if (singleSetWidth > 0 && catContainer.scrollLeft >= singleSetWidth) {
                catContainer.scrollLeft -= singleSetWidth;
            }
            catContainer.scrollBy({ left: 280, behavior: "smooth" });
        });
    }
}
