(function () {
    var MEAT = ['beef', 'pork', 'chicken', 'ham', 'prosciutto', 'bacon', 'pancetta', 'guanciale', 'speck', 'salami', 'sausage', 'lamb', 'veal', 'duck', 'turkey', 'rabbit', 'steak', 'meat', 'meatball', 'ragu', 'bolognese', 'mortadella', 'liver', 'oxtail'];
    var SEA = ['fish', 'anchovy', 'anchovies', 'tuna', 'salmon', 'cod', 'sea bass', 'sea bream', 'sardine', 'trout', 'swordfish', 'seafood', 'shrimp', 'prawn', 'crab', 'lobster', 'langoustine', 'scampi', 'octopus', 'squid', 'calamari', 'clam', 'mussel', 'oyster', 'scallop', 'cuttlefish'];
    var ANIMAL = ['milk', 'dairy', 'cheese', 'butter', 'cream', 'egg', 'honey', 'mayonnaise', 'parmesan', 'pecorino', 'mozzarella', 'burrata', 'ricotta', 'mascarpone', 'yogurt', 'gelato', 'custard', 'carbonara', 'tiramisu'];

    var DIETS = [
        { id: 'any', label: 'No restrictions', words: [] },
        { id: 'pesc', label: 'Pescatarian', words: MEAT },
        { id: 'veg', label: 'Vegetarian', words: MEAT.concat(SEA) },
        { id: 'vegan', label: 'Vegan', words: MEAT.concat(SEA, ANIMAL) }
    ];

    var diet = 'any';
    var dislikes = [];

    function rx(w) {
        return new RegExp('\\b' + w.replace(/[.*+?^${}()|[\]\\]/g, '\\$&') + '(es|s)?\\b', 'i');
    }
    function h(tag, className, text) {
        var node = document.createElement(tag);
        if (className) { node.className = className; }
        if (text) { node.textContent = text; }
        return node;
    }

    var style = document.createElement('style');
    style.textContent = 'body .pref-note { color: var(--brick); font-weight: 600; font-size: 14px; margin: 6px 0; }'
        + 'body .item.pref-dim { opacity: .55; }';
    document.head.appendChild(style);

    // ---------- Panel ----------
    var panel = h('div', 'helper');
    panel.style.display = 'none';
    panel.appendChild(h('h2', null, 'Your tastes'));
    panel.appendChild(h('div', 'note', 'Pick your diet and add ingredients you do not like. Dishes that do not fit are dimmed and marked.'));

    var dietChips = h('div', 'chips');
    DIETS.forEach(function (d) {
        var b = h('button', 'chip', d.label);
        b.type = 'button';
        b.dataset.id = d.id;
        b.onclick = function () { diet = d.id; apply(); };
        dietChips.appendChild(b);
    });
    panel.appendChild(dietChips);

    var row = h('div', 'chat-row');
    var input = document.createElement('input');
    input.type = 'text';
    input.placeholder = 'Ingredient you dislike (e.g. mushrooms)';
    input.maxLength = 40;
    var add = h('button', 'chip on', 'Add');
    add.type = 'button';
    row.appendChild(input);
    row.appendChild(add);
    panel.appendChild(row);

    var dislikeChips = h('div', 'chips');
    panel.appendChild(dislikeChips);
    var summary = h('div', 'note');
    panel.appendChild(summary);
    panel.appendChild(h('div', 'note', 'This uses the ingredients the AI estimated from the menu text, so it can miss hidden ones. Ask the staff if it matters.'));

    function addDislike() {
        var w = input.value.trim().toLowerCase();
        input.value = '';
        if (w && dislikes.indexOf(w) === -1 && dislikes.length < 15) {
            dislikes.push(w);
            apply();
        }
    }
    add.onclick = addDislike;
    input.addEventListener('keydown', function (e) { if (e.key === 'Enter') { addDislike(); } });

    var firstPanel = document.querySelector('.helper');
    var results = document.getElementById('results');
    results.parentNode.insertBefore(panel, firstPanel || results);

    // ---------- Matching ----------
    function haystack(item) {
        return [item.translatedName, item.translatedDescription,
            (item.likelyIngredients || []).join(' '),
            (item.possibleAllergens || []).join(' ')].join(' ').toLowerCase();
    }

    function apply() {
        Array.prototype.forEach.call(dietChips.children, function (b) {
            b.className = b.dataset.id === diet ? 'chip on' : 'chip';
        });
        dislikeChips.innerHTML = '';
        dislikes.forEach(function (w) {
            var c = h('button', 'chip', w + ' \u00d7');
            c.type = 'button';
            c.onclick = function () { dislikes.splice(dislikes.indexOf(w), 1); apply(); };
            dislikeChips.appendChild(c);
        });

        var d = DIETS.filter(function (x) { return x.id === diet; })[0];
        var cards = document.querySelectorAll('#results .item');
        var fits = 0;

        menuItems.forEach(function (item, i) {
            var card = cards[i];
            if (!card) { return; }
            var old = card.querySelector('.pref-note');
            if (old) { old.remove(); }

            var text = haystack(item);
            var notes = [];
            var bad = d.words.filter(function (w) { return rx(w).test(text); });
            if (bad.length) { notes.push('Not ' + d.label.toLowerCase() + ': may contain ' + bad.slice(0, 3).join(', ')); }
            var dis = dislikes.filter(function (w) { return rx(w).test(text); });
            if (dis.length) { notes.push('Has something you dislike: ' + dis.join(', ')); }

            card.classList.toggle('pref-dim', notes.length > 0);
            if (notes.length) {
                card.insertBefore(h('div', 'pref-note', notes.join('. ')), card.querySelector('.qty'));
            } else {
                fits++;
            }
        });

        summary.textContent = (diet === 'any' && !dislikes.length) ? ''
            : fits + ' of ' + menuItems.length + ' dishes fit your diet and tastes.';
    }

    // Re-apply when the allergy panel changes (it redraws the cards)
    document.addEventListener('change', function () { setTimeout(apply, 0); });

    var baseShowMenu = window.showMenu;
    window.showMenu = function (data) {
        baseShowMenu(data);
        panel.style.display = 'block';
        apply();
    };
})();
