/**
 * FreshBox Restaurante - Lógica Interactiva Principal
 * 100 % nativo (sin librerías): animaciones al hacer scroll con IntersectionObserver,
 * visor de imágenes y videos con <dialog>, botón para regresar al menú principal,
 * música de fondo, filtrado, buscador, carrito, recetas y formulario de reserva.
 */

document.addEventListener('DOMContentLoaded', () => {
    /* ======================================================================
       0. ANIMACIONES AL HACER SCROLL Y VISOR DE IMÁGENES (100 % NATIVO)
       ====================================================================== */

    // 0.1 Animaciones al hacer scroll con IntersectionObserver.
    // Cada elemento con data-animar empieza oculto (ver styles.css). Cuando entra
    // en pantalla le agregamos .visible; cuando sale, se la quitamos para que
    // se vuelva a animar al regresar.
    const animables = document.querySelectorAll('[data-animar]');
    animables.forEach(el => {
        if (el.dataset.retraso) el.style.setProperty('--retraso', el.dataset.retraso + 'ms');
        if (el.dataset.duracion) el.style.setProperty('--duracion', el.dataset.duracion + 'ms');
    });

    if ('IntersectionObserver' in window) {
        const observador = new IntersectionObserver(entradas => {
            entradas.forEach(entrada => {
                entrada.target.classList.toggle('visible', entrada.isIntersecting);
            });
        }, { rootMargin: '0px 0px -70px 0px', threshold: 0.12 });
        animables.forEach(el => observador.observe(el));
    } else {
        animables.forEach(el => el.classList.add('visible'));
    }

    // 0.2 Visor de imágenes y videos con <dialog>.
    // Los enlaces con class="lightbox" se agrupan por data-galeria; el visor
    // muestra uno a la vez y permite pasar al anterior y al siguiente.
    const visor = document.getElementById('visor');
    const visorMedio = document.getElementById('visor-medio');
    const visorTitulo = document.getElementById('visor-titulo');
    const visorDescripcion = document.getElementById('visor-descripcion');
    const visorContador = document.getElementById('visor-contador');
    const btnAnterior = document.getElementById('visor-anterior');
    const btnSiguiente = document.getElementById('visor-siguiente');
    let galeriaActual = [];
    let indiceActual = 0;

    function mostrarEnVisor() {
        const enlace = galeriaActual[indiceActual];
        const url = enlace.getAttribute('href');
        const esVideo = /\.(mp4|webm)$/i.test(url);
        visorMedio.innerHTML = '';
        if (esVideo) {
            const video = document.createElement('video');
            video.src = url;
            video.controls = true;
            video.autoplay = true;
            video.playsInline = true;
            visorMedio.append(video);
        } else {
            const img = document.createElement('img');
            img.src = url;
            img.alt = enlace.dataset.titulo || '';
            visorMedio.append(img);
        }
        visorTitulo.textContent = enlace.dataset.titulo || '';
        visorDescripcion.textContent = enlace.dataset.descripcion || '';
        const varios = galeriaActual.length > 1;
        visorContador.textContent = varios ? (indiceActual + 1) + ' / ' + galeriaActual.length : '';
        btnAnterior.hidden = !varios;
        btnSiguiente.hidden = !varios;
    }

    function moverVisor(paso) {
        indiceActual = (indiceActual + paso + galeriaActual.length) % galeriaActual.length;
        mostrarEnVisor();
    }

    document.querySelectorAll('a.lightbox').forEach(enlace => {
        enlace.addEventListener('click', e => {
            if (!visor || !visor.showModal) return; // navegador muy antiguo: abre el archivo
            e.preventDefault();
            const nombre = enlace.dataset.galeria;
            galeriaActual = nombre
                ? Array.from(document.querySelectorAll('a.lightbox[data-galeria="' + nombre + '"]'))
                : [enlace];
            indiceActual = galeriaActual.indexOf(enlace);
            mostrarEnVisor();
            visor.showModal();
        });
    });

    if (visor) {
        document.getElementById('visor-cerrar').addEventListener('click', () => visor.close());
        btnAnterior.addEventListener('click', () => moverVisor(-1));
        btnSiguiente.addEventListener('click', () => moverVisor(1));
        // Clic fuera de la imagen (en el fondo) cierra el visor
        visor.addEventListener('click', e => { if (e.target === visor) visor.close(); });
        // Flechas del teclado; Esc ya lo maneja <dialog>
        visor.addEventListener('keydown', e => {
            if (e.key === 'ArrowLeft') moverVisor(-1);
            if (e.key === 'ArrowRight') moverVisor(1);
        });
        // Al cerrar, detener el video que estuviera sonando
        visor.addEventListener('close', () => { visorMedio.innerHTML = ''; });
        // Deslizar con el dedo en el celular
        let inicioX = null;
        visor.addEventListener('touchstart', e => { inicioX = e.touches[0].clientX; }, { passive: true });
        visor.addEventListener('touchend', e => {
            if (inicioX === null) return;
            const dx = e.changedTouches[0].clientX - inicioX;
            if (Math.abs(dx) > 50 && galeriaActual.length > 1) moverVisor(dx < 0 ? 1 : -1);
            inicioX = null;
        });
    }

    // Mostrar/Ocultar botón para regresar al menú principal al bajar el scroll
    const scrollTopBtn = document.getElementById('scroll-top-btn');
    function handleScrollButton() {
        if (!scrollTopBtn) return;
        if (window.scrollY > 300) {
            scrollTopBtn.classList.add('visible');
        } else {
            scrollTopBtn.classList.remove('visible');
        }
    }

    window.addEventListener('scroll', handleScrollButton, { passive: true });
    handleScrollButton();

    if (scrollTopBtn) {
        scrollTopBtn.addEventListener('click', (e) => {
            e.preventDefault();
            window.scrollTo({ top: 0, behavior: 'smooth' });
        });
    }

    /* ======================================================================
       1. CONTROL DE MÚSICA DE FONDO (AUTOPLAY + BOTÓN SILENCIAR/ACTIVAR)
       ====================================================================== */
    const bgMusic = document.getElementById('bg-music');
    const floatingMusicBtn = document.getElementById('floating-music-btn');
    const floatingMusicText = document.getElementById('floating-music-text');
    const navMusicBtn = document.getElementById('nav-music-btn');
    const iconSoundOn = document.getElementById('icon-sound-on');
    const iconSoundOff = document.getElementById('icon-sound-off');

    let isMutedByUser = false;
    let musicStarted = false;

    if (bgMusic) {
        bgMusic.volume = 0.45;
    }

    function updateMusicUI(playing) {
        if (playing && !bgMusic.muted) {
            floatingMusicBtn.classList.remove('muted');
            floatingMusicText.textContent = 'Silenciar Música';
            navMusicBtn.classList.add('playing');
            iconSoundOn.classList.remove('hidden');
            iconSoundOff.classList.add('hidden');
        } else {
            floatingMusicBtn.classList.add('muted');
            floatingMusicText.textContent = 'Activar Música';
            navMusicBtn.classList.remove('playing');
            iconSoundOn.classList.add('hidden');
            iconSoundOff.classList.remove('hidden');
        }
    }

    function tryStartMusic() {
        if (!bgMusic || isMutedByUser || musicStarted) return;
        bgMusic.muted = false;
        const playPromise = bgMusic.play();
        if (playPromise !== undefined) {
            playPromise
                .then(() => {
                    musicStarted = true;
                    updateMusicUI(true);
                })
                .catch(() => {
                    // El navegador espera la primera interacción del usuario
                    updateMusicUI(false);
                });
        }
    }

    function toggleMusic(e) {
        if (e) e.stopPropagation();
        if (!bgMusic) return;

        if (bgMusic.paused || bgMusic.muted) {
            isMutedByUser = false;
            bgMusic.muted = false;
            bgMusic.play().then(() => {
                musicStarted = true;
                updateMusicUI(true);
                showToast('🎵 Música de fondo activada');
            }).catch(() => {});
        } else {
            isMutedByUser = true;
            bgMusic.muted = true;
            bgMusic.pause();
            updateMusicUI(false);
            showToast('🔇 Música silenciada');
        }
    }

    if (floatingMusicBtn) floatingMusicBtn.addEventListener('click', toggleMusic);
    if (navMusicBtn) navMusicBtn.addEventListener('click', toggleMusic);

    // Intentar reproducir al cargar la página
    tryStartMusic();

    // Si el navegador bloquea el autoplay inicial, activar al primer clic/scroll/tecla
    const unlockEvents = ['click', 'touchstart', 'keydown', 'scroll'];
    function unlockAudioOnInteraction() {
        if (!isMutedByUser && !musicStarted) {
            tryStartMusic();
        }
        if (musicStarted || isMutedByUser) {
            unlockEvents.forEach(evt => document.removeEventListener(evt, unlockAudioOnInteraction));
        }
    }
    unlockEvents.forEach(evt => document.addEventListener(evt, unlockAudioOnInteraction, { passive: true }));

    /* ======================================================================
       2. FILTRADO INTERACTIVO POR CATEGORÍAS Y BUSCADOR
       ====================================================================== */
    const categoryCards = document.querySelectorAll('.category-card');
    const filterPills = document.querySelectorAll('.filter-pill');
    const dishCards = document.querySelectorAll('.dish-card');

    function filterDishes(category) {
        dishCards.forEach(card => {
            const cardCategories = card.getAttribute('data-category') || '';
            if (category === 'todos' || cardCategories.includes(category)) {
                card.classList.remove('hidden');
            } else {
                card.classList.add('hidden');
            }
        });

        // Sincronizar píldoras inferiores
        filterPills.forEach(pill => {
            pill.classList.toggle('active', pill.getAttribute('data-category') === category);
        });

    }

    categoryCards.forEach(card => {
        card.addEventListener('click', () => {
            const selectedCat = card.getAttribute('data-category');
            const alreadyActive = card.classList.contains('active');

            categoryCards.forEach(c => {
                c.classList.remove('active');
                c.setAttribute('aria-selected', 'false');
            });

            if (alreadyActive) {
                filterDishes('todos');
            } else {
                card.classList.add('active');
                card.setAttribute('aria-selected', 'true');
                filterDishes(selectedCat);
            }
        });
    });

    filterPills.forEach(pill => {
        pill.addEventListener('click', () => {
            const selectedCat = pill.getAttribute('data-category');
            categoryCards.forEach(c => {
                const match = c.getAttribute('data-category') === selectedCat;
                c.classList.toggle('active', match);
                c.setAttribute('aria-selected', match ? 'true' : 'false');
            });
            filterDishes(selectedCat);
        });
    });

    // Buscador desplegable
    const searchToggleBtn = document.getElementById('search-toggle-btn');
    const searchCloseBtn = document.getElementById('search-close-btn');
    const searchDrawer = document.getElementById('search-drawer');
    const dishSearchInput = document.getElementById('dish-search-input');

    if (searchToggleBtn && searchDrawer) {
        searchToggleBtn.addEventListener('click', () => {
            searchDrawer.classList.toggle('hidden');
            if (!searchDrawer.classList.contains('hidden')) {
                dishSearchInput.focus();
            }
        });
    }

    if (searchCloseBtn && searchDrawer) {
        searchCloseBtn.addEventListener('click', () => {
            searchDrawer.classList.add('hidden');
            dishSearchInput.value = '';
            filterDishes('todos');
        });
    }

    if (dishSearchInput) {
        dishSearchInput.addEventListener('input', (e) => {
            const query = e.target.value.trim().toLowerCase();
            dishCards.forEach(card => {
                const text = card.textContent.toLowerCase();
                card.classList.toggle('hidden', !text.includes(query));
            });
        });
    }

    /* ======================================================================
       3. MENÚ MÓVIL Y NAVEGACIÓN ACTIVA
       ====================================================================== */
    const mobileMenuBtn = document.getElementById('mobile-menu-btn');
    const navLinks = document.getElementById('nav-links');

    if (mobileMenuBtn && navLinks) {
        mobileMenuBtn.addEventListener('click', () => {
            navLinks.classList.toggle('open');
        });

        navLinks.querySelectorAll('a').forEach(link => {
            link.addEventListener('click', () => {
                navLinks.classList.remove('open');
                navLinks.querySelectorAll('a').forEach(a => a.classList.remove('active'));
                link.classList.add('active');
            });
        });
    }

    /* ======================================================================
       4. CARRITO DE PEDIDOS INTERACTIVO
       ====================================================================== */
    const cart = [];
    const cartCountEl = document.getElementById('cart-count');
    const cartModal = document.getElementById('cart-modal');
    const cartOpenBtn = document.getElementById('cart-open-btn');
    const cartCloseBtn = document.getElementById('cart-close-btn');
    const cartItemsContainer = document.getElementById('cart-items-container');
    const cartTotalPriceEl = document.getElementById('cart-total-price');
    const checkoutBtn = document.getElementById('checkout-btn');

    function renderCart() {
        cartCountEl.textContent = cart.length;
        if (cart.length === 0) {
            cartItemsContainer.innerHTML = '<p class="empty-cart-msg">Aún no has agregado platos a tu pedido.</p>';
            cartTotalPriceEl.textContent = '$0.00';
            return;
        }

        let total = 0;
        cartItemsContainer.innerHTML = cart.map((item, idx) => {
            total += item.price;
            return `
                <div class="cart-item-row">
                    <span><strong>${item.name}</strong></span>
                    <div>
                        <span>$${item.price.toFixed(2)}</span>
                        <button class="cart-item-remove" data-remove-idx="${idx}">Quitar</button>
                    </div>
                </div>
            `;
        }).join('');

        cartTotalPriceEl.textContent = `$${total.toFixed(2)}`;

        cartItemsContainer.querySelectorAll('[data-remove-idx]').forEach(btn => {
            btn.addEventListener('click', () => {
                const idx = parseInt(btn.getAttribute('data-remove-idx'), 10);
                cart.splice(idx, 1);
                renderCart();
            });
        });
    }

    document.querySelectorAll('[data-add-dish]').forEach(btn => {
        btn.addEventListener('click', () => {
            const name = btn.getAttribute('data-add-dish');
            const price = parseFloat(btn.getAttribute('data-price') || '0');
            cart.push({ name, price });
            renderCart();
            showToast(`✅ Agregado: ${name}`);
        });
    });

    if (cartOpenBtn && cartModal) {
        cartOpenBtn.addEventListener('click', () => cartModal.classList.remove('hidden'));
    }
    if (cartCloseBtn && cartModal) {
        cartCloseBtn.addEventListener('click', () => cartModal.classList.add('hidden'));
    }
    if (checkoutBtn) {
        checkoutBtn.addEventListener('click', () => {
            if (cart.length === 0) {
                showToast('⚠️ Agrega al menos un plato a tu pedido');
                return;
            }
            cart.length = 0;
            renderCart();
            cartModal.classList.add('hidden');
            showToast('🎉 ¡Pedido recibido! Lo estamos preparando al instante.');
        });
    }

    /* ======================================================================
       5. MODAL DE RECETAS DEL CHEF
       ====================================================================== */
    const recipesData = {
        saltado: {
            title: 'El Secreto del Lomo Saltado Ahumado',
            steps: [
                '1. Corta 400g de lomo fino en tiras gruesas y sazona con sal, pimienta y comino.',
                '2. Calienta el wok a fuego máximo hasta que humee ligeramente con un chorrito de aceite vegetal.',
                '3. Sella la carne rápidamente por 90 segundos para lograr el aroma ahumado (wok hei).',
                '4. Agrega cebolla roja en gajos, tomate, ají amarillo en tiras, sillao y un toque de vinagre tinto.',
                '5. Termina con culantro fresco picado y sirve acompañado de papas nativas crujientes y arroz graneado.'
            ]
        },
        chaufa: {
            title: 'Arroz Chaufa Graneado al Wok',
            steps: [
                '1. Utiliza arroz del día anterior bien graneado para lograr la textura perfecta.',
                '2. Saltea trozos de pollo o cerdo asado con kión (jengibre) finamente picado a fuego alto.',
                '3. Incorpora el arroz, salsa de soya premium, gotas de aceite de ajonjolí tostado y tortilla de huevo en trozos.',
                '4. Saltea constantemente y finaliza con abundante cebolla china fresca picada.'
            ]
        },
        caldo: {
            title: 'Caldo Blanco Sustancioso de Casa',
            steps: [
                '1. Hierve a fuego lento las presas seleccionadas junto con apio, poro, nabo y ajo entero durante 40 minutos.',
                '2. Añade garbanzos previamente remojados, yuca amarilla y papas blancas.',
                '3. Retira las verduras aromáticas y rectifica la sal al gusto.',
                '4. Sirve bien caliente espolvoreando perejil y yerbabuena fresca picada con limón y rocoto al gusto.'
            ]
        }
    };

    const recipeModal = document.getElementById('recipe-modal');
    const recipeModalTitle = document.getElementById('recipe-modal-title');
    const recipeModalBody = document.getElementById('recipe-modal-body');
    const recipeCloseBtn = document.getElementById('recipe-close-btn');

    document.querySelectorAll('[data-recipe]').forEach(btn => {
        btn.addEventListener('click', () => {
            const key = btn.getAttribute('data-recipe');
            const recipe = recipesData[key];
            if (!recipe) return;
            recipeModalTitle.textContent = recipe.title;
            recipeModalBody.innerHTML = recipe.steps
                .map(step => `<p style="margin-bottom:10px; font-size:0.93rem;">${step}</p>`)
                .join('');
            recipeModal.classList.remove('hidden');
        });
    });

    if (recipeCloseBtn && recipeModal) {
        recipeCloseBtn.addEventListener('click', () => recipeModal.classList.add('hidden'));
    }

    // Cerrar modales al hacer clic fuera de la caja
    [cartModal, recipeModal].forEach(modal => {
        if (!modal) return;
        modal.addEventListener('click', (e) => {
            if (e.target === modal) modal.classList.add('hidden');
        });
    });

    /* ======================================================================
       6. FORMULARIO DE RESERVACIÓN Y NOTIFICACIONES TOAST
       ====================================================================== */
    const reservationForm = document.getElementById('reservation-form');
    if (reservationForm) {
        reservationForm.addEventListener('submit', (e) => {
            e.preventDefault();
            const name = document.getElementById('res-name').value;
            const guests = document.getElementById('res-guests').value;
            reservationForm.reset();
            showToast(`🍽️ ¡Reserva confirmada para ${name} (${guests})!`);
        });
    }

    let toastTimer = null;
    function showToast(message) {
        const toast = document.getElementById('toast');
        if (!toast) return;
        toast.textContent = message;
        toast.classList.add('show');
        clearTimeout(toastTimer);
        toastTimer = setTimeout(() => {
            toast.classList.remove('show');
        }, 3200);
    }
});
