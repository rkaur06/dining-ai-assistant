(function () {
    var ALLERGENS = [
        { id: 'gluten', label: 'Gluten / wheat', words: ['gluten', 'wheat', 'flour', 'bread', 'breadcrumb', 'pasta', 'spaghetti', 'noodle', 'barley', 'rye', 'semolina', 'couscous', 'breaded'] },
        { id: 'milk', label: 'Milk / dairy', words: ['milk', 'dairy', 'lactose', 'cheese', 'butter', 'cream', 'parmesan', 'pecorino', 'mozzarella', 'burrata', 'ricotta', 'mascarpone', 'yogurt', 'custard', 'gelato'] },
        { id: 'eggs', label: 'Eggs', words: ['egg', 'mayonnaise', 'custard', 'carbonara', 'tiramisu'] },
        { id: 'fish', label: 'Fish', words: ['fish', 'anchovy', 'anchovies', 'tuna', 'salmon', 'cod', 'sea bass', 'sea bream', 'sardine', 'trout', 'swordfish'] },
        { id: 'shellfish', label: 'Shellfish (crustaceans)', words: ['shellfish', 'crustacean', 'shrimp', 'prawn', 'crab', 'lobster', 'langoustine', 'scampi'] },
        { id: 'molluscs', label: 'Molluscs', words: ['mollusc', 'mollusk', 'octopus', 'squid', 'calamari', 'clam', 'mussel', 'oyster', 'scallop', 'cuttlefish'] },
        { id: 'treenuts', label: 'Tree nuts', words: ['tree nut', 'almond', 'hazelnut', 'walnut', 'pistachio', 'cashew', 'pecan', 'pine nut', 'pesto'] },
        { id: 'peanuts', label: 'Peanuts', words: ['peanut', 'groundnut'] },
        { id: 'soy', label: 'Soy', words: ['soy', 'soya', 'tofu', 'edamame'] },
        { id: 'sesame', label: 'Sesame', words: ['sesame', 'tahini'] },
        { id: 'celery', label: 'Celery', words: ['celery'] },
        { id: 'mustard', label: 'Mustard', words: ['mustard'] },
        { id: 'sulphites', label: 'Sulphites (wine, vinegar)', words: ['sulphite', 'sulfite', 'wine', 'vinegar', 'balsamic'] },
        { id: 'lupin', label: 'Lupin', words: ['lupin'] }
    ];

    ALLERGENS.forEach(function (a) {
        a.regexes = a.words.map(function (w) {
            var safe = w.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
            return new RegExp('\\b' + safe + '(es|s)?\\b', 'i');
        });
    });

    var selected = {};

    var style = document.createElement('style');
    style.textContent = [
        '.helper { margin: 20px 0; padding: 16px; border: 2px solid #0070ba; border-radius: 10px; background: #f6fbff; }',
        '.helper h2 { margin: 0 0 8px; font-size: 20px; }',
        '.note { font-size: 14px; color: #444; margin: 6px 0; }',
        '.chips { display: flex; flex-wrap: wrap; gap: 8px; margin: 10px 0; }',
        '.chip { border: 1px solid #0070ba; border-radius: 20px; padding: 6px 12px; cursor: pointer; font-size: 14px; font-family: inherit; background: white; color: #0070ba; user-select: none; }',
        '.chip.on { background: #0070ba; color: white; }',
        '.chip input { margin-right: 6px; }',
        '.allergy-warning { color: #c0392b; font-weight: bold; margin: 6px 0; }',
        '.chat-log { margin: 10px 0; }',
        '.msg { padding: 8px 12px; border-radius: 10px; margin: 6px 0; font-size: 15px; white-space: pre-wrap; }',
        '.msg.user { background: #dcecf9; text-align: right; }',
        '.msg.bot { background: #eeeeee; }',
        '.chat-row { display: flex; gap: 8px; }',
        '.chat-row input { flex: 1; padding: 10px; font-size: 16px; border: 1px solid #aaa; border-radius: 6px; }'
    ].join('\n');
    document.head.appendChild(style);

    function h(tag, className, text) {
        var node = document.createElement(tag);
        if (className) { node.className = className; }
        if (text) { node.textContent = text; }
        return node;
    }

    // ---------- Allergy panel ----------
    var allergyPanel = h('div', 'helper');
    allergyPanel.style.display = 'none';
    allergyPanel.appendChild(h('h2', null, 'Before you order: any food allergies?'));
    allergyPanel.appendChild(h('div', 'note', 'Tick what applies to you and I will flag the dishes that may contain it.'));

    var chips = h('div', 'chips');
    ALLERGENS.forEach(function (a) {
        var label = h('label', 'chip');
        var box = document.createElement('input');
        box.type = 'checkbox';
        box.onchange = function () {
            selected[a.id] = box.checked;
            label.className = box.checked ? 'chip on' : 'chip';
            applyFlags();
        };
        label.appendChild(box);
        label.appendChild(document.createTextNode(a.label));
        chips.appendChild(label);
    });
    allergyPanel.appendChild(chips);

    var hideLabel = h('label', 'note');
    var hideBox = document.createElement('input');
    hideBox.type = 'checkbox';
    hideBox.onchange = function () { applyFlags(); };
    hideLabel.appendChild(hideBox);
    hideLabel.appendChild(document.createTextNode(' Hide dishes that may contain my allergens'));
    allergyPanel.appendChild(hideLabel);

    var summary = h('div', 'note');
    allergyPanel.appendChild(summary);
    allergyPanel.appendChild(h('div', 'note', 'These flags are AI estimates from the menu text. Always confirm allergies with the restaurant staff.'));

    // ---------- Chat panel ----------
    var chatPanel = h('div', 'helper');
    chatPanel.style.display = 'none';
    chatPanel.appendChild(h('h2', null, 'Ask about the menu'));

    var suggestions = h('div', 'chips');
    ['What are the specialties?', 'What do you recommend?', 'What is good for a light meal?'].forEach(function (q) {
        var b = h('button', 'chip', q);
        b.type = 'button';
        b.onclick = function () { ask(q); };
        suggestions.appendChild(b);
    });
    chatPanel.appendChild(suggestions);

    var log = h('div', 'chat-log');
    chatPanel.appendChild(log);

    var row = h('div', 'chat-row');
    var input = document.createElement('input');
    input.type = 'text';
    input.placeholder = 'Ask anything about this menu...';
    input.maxLength = 300;
    var send = h('button', 'chip on', 'Ask');
    send.type = 'button';
    row.appendChild(input);
    row.appendChild(send);
    chatPanel.appendChild(row);

    send.onclick = function () { ask(input.value); };
    input.addEventListener('keydown', function (e) {
        if (e.key === 'Enter') { ask(input.value); }
    });

    var results = document.getElementById('results');
    results.parentNode.insertBefore(allergyPanel, results);
    results.parentNode.insertBefore(chatPanel, results);

    // ---------- Allergy flags ----------
    function haystack(item) {
        return [item.translatedName, item.translatedDescription,
            (item.likelyIngredients || []).join(' '),
            (item.possibleAllergens || []).join(' ')].join(' ').toLowerCase();
    }

    function mentions(item, allergen) {
        var text = haystack(item);
        return allergen.regexes.some(function (re) { return re.test(text); });
    }

    function applyFlags() {
        var chosen = ALLERGENS.filter(function (a) { return selected[a.id]; });
        var cards = document.querySelectorAll('#results .item');
        var flagged = 0;

        menuItems.forEach(function (item, i) {
            var card = cards[i];
            if (!card) { return; }
            var old = card.querySelector('.allergy-warning');
            if (old) { old.remove(); }
            card.style.borderColor = '';
            card.style.display = '';

            var hits = chosen.filter(function (a) { return mentions(item, a); })
                .map(function (a) { return a.label; });
            if (hits.length) {
                flagged++;
                card.style.borderColor = '#c0392b';
                var warn = h('div', 'allergy-warning', 'Warning: may contain ' + hits.join(', '));
                card.insertBefore(warn, card.querySelector('.qty'));
                if (hideBox.checked) { card.style.display = 'none'; }
            }
        });

        if (!chosen.length) {
            summary.textContent = '';
        } else {
            summary.textContent = flagged + ' of ' + menuItems.length
                + ' dishes may contain your allergens. The others show no match, which does not guarantee they are safe.';
        }
    }

    // ---------- Chat ----------
    function selectedLabels() {
        return ALLERGENS.filter(function (a) { return selected[a.id]; })
            .map(function (a) { return a.label; });
    }

    function compactMenu() {
        return JSON.stringify(menuItems.map(function (it) {
            return {
                name: it.translatedName,
                original: it.originalName,
                category: it.category,
                price: it.price,
                currency: currency,
                description: it.translatedDescription,
                ingredients: it.likelyIngredients,
                allergens: it.possibleAllergens
            };
        }));
    }

    function addMsg(kind, text) {
        var m = h('div', 'msg ' + kind, text);
        log.appendChild(m);
        return m;
    }

    var busy = false;
    async function ask(question) {
        question = (question || '').trim();
        if (!question || !menuItems.length || busy) { return; }
        busy = true;
        input.value = '';
        addMsg('user', question);
        var reply = addMsg('bot', 'Thinking...');
        try {
            var response = await fetch('/api/ask', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ question: question, menu: compactMenu(), allergies: selectedLabels() })
            });
            var data = await response.json();
            reply.textContent = data.error
                ? 'Sorry, I could not answer: ' + data.error
                : data.answer;
        } catch (e) {
            reply.textContent = 'Sorry, I could not answer: ' + e;
        }
        busy = false;
    }

    // ---------- Hook into the menu page ----------
    function onMenuLoaded() {
        allergyPanel.style.display = 'block';
        chatPanel.style.display = 'block';
        log.innerHTML = '';
        applyFlags();
    }

    var baseShowMenu = window.showMenu;
    window.showMenu = function (data) {
        baseShowMenu(data);
        onMenuLoaded();
    };
})();