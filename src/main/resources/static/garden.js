const $ = id => document.getElementById(id);
const icons = ['', '🌷', '⚜️', '🌼', '🌺', '🌼', '🪻', '🌸', '🤍'];
// The first six plots form a central 2 x 3 block; upgrades open the sides.
const positions = [[44, 37], [56, 37], [44, 52], [56, 52], [44, 67], [56, 67], [32, 52], [68, 52], [32, 37], [68, 37], [32, 67], [68, 67]];
let player, flowers = [], plants = [], csrf, busy = false, tab = 'shop';
const escapeText = value => String(value ?? '').replace(/[&<>"']/g, c => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
}[c]));
const flowerById = id => flowers.find(f => f.id === Number(id));
const icon = id => icons[id] || '🌱';

function message(text, error = false) {
    $('message').textContent = text;
    $('message').classList.toggle('error', error);
}

async function api(url, method = 'GET') {
    const options = {method, headers: {Accept: 'application/json'}, cache: 'no-store'};
    if (method === 'POST') options.headers[csrf.headerName] = csrf.token;
    const response = await fetch(url, options);
    if (response.redirected && new URL(response.url).pathname === '/login') {
        location.href = '/login';
        throw Error('Please log in again.');
    }
    if (!response.ok) {
        let data;
        try {
            data = await response.json();
        } catch {
        }
        throw Error(data?.message && data.message !== 'No message available' ? data.message : `Request failed (${response.status}). Check your coins, seeds, or plot status.`);
    }
    return response.json();
}

async function refresh() {
    [player, plants] = await Promise.all([api('/api/player'), api('/api/garden')]);
    render();
}

function render() {
    $('username').textContent = player.username;
    $('coins').textContent = player.coins;
    $('level').textContent = player.level;
    $('xp').value = player.xp % 100;
    $('xpText').textContent = `${player.xp % 100}/100 XP`;
    $('capacity').textContent = `${plants.length} planted · ${player.gardenCapacity} plots open`;
    $('upgrade').disabled = busy || player.gardenCapacity >= 12 || player.coins < player.gardenUpgradeCost;
    $('upgrade').textContent = player.gardenCapacity >= 12 ? 'Garden fully expanded' : `Expand · ${player.gardenUpgradeCost} coins`;
    const selected = $('seed').value;
    const available = flowers.filter(f => (player.seeds[f.id] || 0) > 0 && player.level >= f.requiredLevel);
    $('seed').replaceChildren();
    if (!available.length) $('seed').append(new Option('No seeds — visit the shop', ''));
    available.forEach(f => $('seed').append(new Option(`${f.name} (${player.seeds[f.id]})`, f.id)));
    if (available.some(f => String(f.id) === selected)) $('seed').value = selected;
    $('seed').disabled = busy || !available.length;
    renderPlots();
    renderItems();
}

function remaining(plant) {
    if (!plant.watered || !plant.wateredAt) return null;
    if (plant.readyToHarvest) return 0;
    const time = typeof plant.wateredAt === 'number' ? plant.wateredAt * 1000 : Date.parse(plant.wateredAt);
    return Math.max(0, Math.ceil((time + (plant.flower || flowerById(plant.flowerId)).growthTime * 1000 - Date.now()) / 1000));
}

function stateFor(slot) {
    const plant = plants.find(p => p.slotIndex === slot);
    if (slot > player.gardenCapacity) return ['Locked', '🔒', false];
    if (!plant) return ['Plant', '+', false];
    if (!plant.watered) return ['Water', '🌱', false];
    const time = remaining(plant);
    if (time === 0) return ['Harvest', icon(plant.flowerId), true];
    return [`${Number.isFinite(time) ? time : '…'}s`, '🌿', false];
}

function renderPlots() {
    $('plots').replaceChildren();
    positions.forEach(([x, y], i) => {
        const slot = i + 1, button = document.createElement('button');
        button.className = 'plot';
        button.style.left = x + '%';
        button.style.top = y + '%';
        button.style.zIndex = String(Math.round(y));
        button.dataset.slot = slot;
        button.innerHTML = '<span class="soil"></span><span class="plant-icon"></span><span class="plot-label"></span>';
        button.disabled = busy || slot > player.gardenCapacity;
        button.classList.toggle('locked', slot > player.gardenCapacity);
        button.onclick = () => plotClick(slot);
        $('plots').append(button);
    });
    updatePlots();
    // Older saves above the new 12-plot limit can still harvest their extra plants.
    document.querySelector('.extra')?.remove();
    const extra = plants.filter(p => p.slotIndex > 12);
    if (extra.length) {
        const box = document.createElement('div');
        box.className = 'extra';
        box.textContent = 'Extra plants from your earlier garden: ';
        extra.forEach(p => {
            const b = document.createElement('button');
            b.textContent = `${flowerById(p.flowerId)?.name || 'Flower'} · ${p.watered ? 'Harvest when ready' : 'Water'}`;
            b.onclick = () => plotClick(p.slotIndex);
            b.disabled = busy;
            box.append(b);
        });
        document.querySelector('.garden-frame').after(box);
    }
}

function updatePlots() {
    if (!player) return;
    document.querySelectorAll('.plot').forEach(button => {
        const slot = Number(button.dataset.slot), [label, art, ready] = stateFor(slot);
        button.querySelector('.plant-icon').textContent = art;
        button.querySelector('.plot-label').textContent = label;
        button.classList.toggle('ready', ready);
        button.setAttribute('aria-label', `Plot ${slot}: ${label}`);
    });
}

function renderItems() {
    document.querySelectorAll('[data-tab]').forEach(b => {
        b.classList.toggle('active', b.dataset.tab === tab);
        b.setAttribute('aria-pressed', String(b.dataset.tab === tab));
    });
    const discovered = player.flowerCollection?.discoveredFlowerIds || [];
    const list = tab === 'inventory' ? flowers.filter(f => (player.harvestedFlowers[f.id] || 0) > 0) : flowers;
    $('items').innerHTML = list.map(f => {
        const known = discovered.includes(f.id), locked = player.level < f.requiredLevel;
        let body, action = '';
        if (tab === 'shop') {
            body = `${f.seedPrice} coins · Level ${f.requiredLevel}<br>Owned: ${player.seeds[f.id] || 0}`;
            action = `<button data-action="buy" data-id="${f.id}" ${busy || locked || player.coins < f.seedPrice ? 'disabled' : ''}>${locked ? 'Locked' : 'Buy seed'}</button>`;
        } else if (tab === 'inventory') {
            body = `${player.harvestedFlowers[f.id]} in basket · ${f.sellPrice} coins each`;
            action = `<button data-action="sell" data-id="${f.id}" ${busy ? 'disabled' : ''}>Sell one</button>`;
        } else body = known ? `Discovered · ${escapeText(f.rarity)}` : 'Not discovered yet';
        return `<article class="item"><span class="flower-icon">${tab === 'collection' && !known ? '❔' : icon(f.id)}</span><strong>${escapeText(tab === 'collection' && !known ? 'Unknown flower' : f.name)}</strong><small>${body}</small>${action}</article>`;
    }).join('') || '<p class="empty">Your basket is empty. Harvest a flower first.</p>';
}

async function action(url, success) {
    if (busy) return;
    busy = true;
    render();
    try {
        await api(url, 'POST');
        await refresh();
        message(success);
    } catch (e) {
        message(e.message, true);
    } finally {
        busy = false;
        render();
    }
}

function plotClick(slot) {
    if (busy || slot > player.gardenCapacity) return;
    const p = plants.find(p => p.slotIndex === slot);
    if (!p) {
        const seed = $('seed').value;
        if (!seed) {
            message('Choose or buy a seed first.', true);
            return;
        }
        if (slot > 12) {
            return;
        }
        action(`/api/garden/plant/${seed}?slotIndex=${slot}`, 'Seed planted!');
    } else if (!p.watered) action(`/api/garden/water/${p.id}`, 'Flower watered. Growing now!');
    else if (remaining(p) === 0) action(`/api/garden/harvest/${p.id}`, 'Flower harvested! Check your basket.');
    else message(`Still growing — ${remaining(p)} seconds left.`);
}

$('upgrade').onclick = () => action('/api/player/upgrade-garden', 'Your garden has grown!');
document.querySelector('.tabs').onclick = e => {
    const t = e.target.closest('[data-tab]');
    if (t) {
        tab = t.dataset.tab;
        if (player) renderItems();
    }
};
$('items').onclick = e => {
    const b = e.target.closest('[data-action]');
    if (b && !b.disabled) action(`/api/player/${b.dataset.action}/${b.dataset.id}`, b.dataset.action === 'buy' ? 'Seed purchased!' : 'Flower sold!');
};
$('logout').onclick = () => {
    if (!csrf) return;
    const form = document.createElement('form');
    form.method = 'POST';
    form.action = '/logout';
    const field = document.createElement('input');
    field.type = 'hidden';
    field.name = '_csrf';
    field.value = csrf.token;
    form.append(field);
    document.body.append(form);
    form.submit();
};
(async () => {
    try {
        csrf = await api('/api/auth/csrf');
        flowers = await api('/api/flowers');
        await refresh();
        message('Welcome to your garden!');
        setInterval(updatePlots, 1000);
    } catch (e) {
        message(e.message, true);
    }
})();
