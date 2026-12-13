// garden.js
// The game screen: draws the plots, handles the tools and the menus.
//
// How it works in short:
//   1. load the player, the flower catalog and the garden from the backend
//   2. render() draws everything from those three variables
//   3. every click sends a request, then we load the data again and render

const $ = id => document.getElementById(id);

// Where each plot sits on the backyard picture, in percent (left, top).
// Slots 1-6 are the middle two columns. Expanding the garden opens the sides.
const PLOT_POSITIONS = {
    1: [44, 40], 2: [56, 40],
    3: [44, 56], 4: [56, 56],
    5: [44, 72], 6: [56, 72],
    7: [32, 56], 8: [68, 56],
    9: [32, 40], 10: [68, 40],
    11: [32, 72], 12: [68, 72]
};
const MAX_PLOTS = 12;

// ---------- game state ----------
let player = null;
let flowers = [];
let plants = [];
let loadedAt = 0;          // when the garden was last loaded (ms)
let tool = 'seeds';        // seeds, water or shovel
let selectedSeed = null;   // flower id of the chosen seed packet
let busy = false;

const flowerById = id => flowers.find(f => f.id === id);
const plantInSlot = slot => plants.find(p => p.slotIndex === slot);

// ---------- loading ----------

async function loadGame() {
    const [p, g] = await Promise.all([api('/api/player'), api('/api/garden')]);
    const oldLevel = player ? player.level : null;
    player = p;
    plants = g;
    loadedAt = Date.now();
    render();
    if (oldLevel !== null && player.level > oldLevel) {
        showBanner('Level ' + player.level + '!');
    }
}

// Seconds left for a plant, counting down since the last load
function secondsLeft(plant) {
    const passed = Math.floor((Date.now() - loadedAt) / 1000);
    return Math.max(0, plant.secondsLeft - passed);
}

function formatTime(seconds) {
    const m = Math.floor(seconds / 60);
    const s = seconds % 60;
    return m + ':' + String(s).padStart(2, '0');
}

// ---------- drawing ----------

function render() {
    renderHud();
    renderPlots();
    renderSeedTray();
}

function renderHud() {
    $('username').textContent = player.username;
    $('level').textContent = player.level;
    $('coins').textContent = player.coins;
    const xp = player.xp % 100;
    $('xpFill').style.width = xp + '%';
    $('xpText').textContent = xp + ' / 100 xp';

    const basketTotal = Object.values(player.harvestedFlowers).reduce((a, b) => a + b, 0);
    $('basketCount').hidden = basketTotal === 0;
    $('basketCount').textContent = basketTotal;
}

function renderPlots() {
    const box = $('plots');
    box.innerHTML = '';

    for (let slot = 1; slot <= MAX_PLOTS; slot++) {
        const [left, top] = PLOT_POSITIONS[slot];
        const plot = document.createElement('button');
        plot.className = 'plot';
        plot.style.left = left + '%';
        plot.style.top = top + '%';
        plot.style.zIndex = top; // lower rows are drawn in front
        plot.dataset.slot = slot;

        if (slot > player.gardenCapacity) {
            plot.classList.add('locked');
            // Only the next locked pair can be bought
            const isNext = slot <= player.gardenCapacity + 2;
            plot.innerHTML = isNext
                ? `<span class="sign">${iconImg('lock')}${player.gardenUpgradeCost}</span>`
                : '';
            plot.title = isNext ? 'Expand your garden' : 'Locked';
            plot.disabled = !isNext;
        } else {
            plot.innerHTML = '<span class="soil"></span>';
            const plant = plantInSlot(slot);
            if (plant) {
                plot.innerHTML += pixelPlant(plant.flower, plant.stage, plant.thirsty);
                plot.innerHTML += '<span class="status"></span>';
                plot.classList.toggle('ready', plant.readyToHarvest);
                plot.classList.toggle('thirsty', plant.thirsty);
            } else {
                plot.classList.add('empty');
            }
        }

        plot.onclick = () => clickPlot(slot);
        box.append(plot);
    }
    updateTimers();
}

// Runs every second: updates the small status bubbles over the plants
function updateTimers() {
    let needsReload = false;

    document.querySelectorAll('.plot').forEach(plot => {
        const plant = plantInSlot(Number(plot.dataset.slot));
        const status = plot.querySelector('.status');
        if (!plant || !status) return;

        if (plant.readyToHarvest) {
            status.className = 'status bubble ready-bubble';
            status.innerHTML = pixelIcon(plant.flower);
            plot.title = plant.flower.name + ' is ready! Click to harvest.';
        } else if (plant.thirsty) {
            status.className = 'status bubble';
            status.innerHTML = iconImg('drop');
            plot.title = plant.flower.name + ' is thirsty';
        } else {
            const left = secondsLeft(plant);
            status.className = 'status timer';
            status.textContent = formatTime(left);
            plot.title = plant.flower.name + ' is growing';
            if (left === 0) needsReload = true;
        }
    });

    if (needsReload && !busy) {
        loadGame().catch(e => note(e.message, true));
    }
}

function renderSeedTray() {
    const tray = $('seedTray');
    const owned = flowers.filter(f => (player.seeds[f.id] || 0) > 0);

    if (selectedSeed && !owned.some(f => f.id === selectedSeed)) {
        selectedSeed = null;
    }
    if (!selectedSeed && owned.length) {
        selectedSeed = owned[0].id;
    }

    tray.hidden = tool !== 'seeds';
    if (!owned.length) {
        tray.innerHTML = isStuck()
            ? '<p class="tray-empty">Out of coins and seeds?</p><button id="neighborSeeds">Ask the neighbor</button>'
            : '<p class="tray-empty">No seeds left. Visit the shop!</p>';
        return;
    }
    tray.innerHTML = owned.map(f => `
        <button class="packet ${f.id === selectedSeed ? 'selected' : ''}" data-seed="${f.id}" title="${f.name}">
            ${pixelIcon(f)}
            <span class="packet-count">${player.seeds[f.id]}</span>
        </button>`).join('');
}

// ---------- clicking in the garden ----------

function clickPlot(slot) {
    if (busy) return;

    if (slot > player.gardenCapacity) {
        expandGarden();
        return;
    }

    const plant = plantInSlot(slot);

    // Harvesting works with any tool
    if (plant && plant.readyToHarvest) {
        harvest(plant, slot);
        return;
    }

    if (tool === 'seeds') {
        if (plant) {
            note(plant.thirsty ? 'Thirsty! Grab the watering can (2).' : 'Something is already growing here.');
        } else if (!selectedSeed) {
            note('You have no seeds. Open the shop to buy some.', true);
        } else {
            send(`/api/garden/plant/${selectedSeed}?slotIndex=${slot}`, slot, 'dirt', 'Planted ' + flowerById(selectedSeed).name + '.');
        }
    } else if (tool === 'water') {
        if (!plant) {
            note('Nothing to water here yet.');
        } else if (!plant.thirsty) {
            note('It is not thirsty yet. Come back in ' + formatTime(secondsLeft(plant)) + '.');
        } else {
            send(`/api/garden/water/${plant.id}`, slot, 'water', 'Glug glug...');
        }
    } else if (tool === 'shovel') {
        if (!plant) {
            note('The soil is already empty.');
        } else if (confirmDig(slot)) {
            send(`/api/garden/dig/${plant.id}`, slot, 'dirt', 'Dug up the ' + plant.flower.name + '.');
        }
    }
}

// Asking twice instead of a browser popup: first click warns, second click digs
let digWarnedSlot = null;
function confirmDig(slot) {
    if (digWarnedSlot === slot) {
        digWarnedSlot = null;
        return true;
    }
    digWarnedSlot = slot;
    note('Click again to dig it up. The seed will be lost.', true);
    return false;
}

async function harvest(plant, slot) {
    const ok = await send(`/api/garden/harvest/${plant.id}`, slot, null,
        'Picked a ' + plant.flower.name + '! It is in your basket.');
    if (ok) {
        floatText(slot, '+' + plant.flower.xpReward + ' xp');
        popFlower(slot, plant.flower);
    }
}

async function expandGarden() {
    if (player.coins < player.gardenUpgradeCost) {
        note('You need ' + player.gardenUpgradeCost + ' coins to expand the garden.', true);
        return;
    }
    await send('/api/player/upgrade-garden', null, null, 'Two new plots are ready!');
}

// Sends a POST, plays an effect on the plot and reloads the game.
async function send(url, slot, effect, successText) {
    busy = true;
    try {
        await api(url, 'POST');
        if (effect && slot) playEffect(effect, slot);
        await loadGame();
        note(successText);
        return true;
    } catch (e) {
        note(e.message, true);
        return false;
    } finally {
        busy = false;
    }
}

// ---------- little animations ----------

function plotCenter(slot) {
    const [left, top] = PLOT_POSITIONS[slot];
    return { left: left + '%', top: top + '%' };
}

function addEffect(className, slot, html = '') {
    const el = document.createElement('div');
    el.className = 'effect ' + className;
    Object.assign(el.style, plotCenter(slot));
    el.innerHTML = html;
    $('effects').append(el);
    setTimeout(() => el.remove(), 1400);
}

function playEffect(type, slot) {
    if (type === 'water') {
        addEffect('drops', slot, '<i></i><i></i><i></i><i></i><i></i>');
    } else {
        addEffect('dirt', slot, '<i></i><i></i><i></i><i></i>');
    }
}

function floatText(slot, text) {
    addEffect('float-text', slot, text);
}

function popFlower(slot, flower) {
    addEffect('pop', slot, pixelIcon(flower));
}

let noteTimer;
function note(text, warning = false) {
    const el = $('note');
    el.textContent = text;
    el.classList.toggle('warning', warning);
    el.classList.add('show');
    clearTimeout(noteTimer);
    noteTimer = setTimeout(() => el.classList.remove('show'), 3000);
}

function showBanner(text) {
    const el = $('banner');
    el.textContent = text;
    el.hidden = false;
    setTimeout(() => el.hidden = true, 2200);
}

// ---------- tools ----------

function selectTool(name) {
    tool = name;
    document.querySelectorAll('[data-tool]').forEach(b =>
        b.classList.toggle('active', b.dataset.tool === name));
    $('scene').className = 'scene tool-' + name;
    digWarnedSlot = null;
    renderSeedTray();
}

document.querySelectorAll('[data-tool]').forEach(button => {
    button.onclick = () => selectTool(button.dataset.tool);
});

document.addEventListener('keydown', e => {
    if (e.key === '1') selectTool('seeds');
    if (e.key === '2') selectTool('water');
    if (e.key === '3') selectTool('shovel');
    if (e.key === 'Escape') closeModal();
});

// True when the player cannot do anything anymore: no coins for a seed,
// no seeds, nothing growing and nothing to sell. The server checks this too.
function isStuck() {
    const unlocked = flowers.filter(f => f.requiredLevel <= player.level);
    const cheapest = Math.min(...unlocked.map(f => f.seedPrice));
    const hasFlowers = Object.values(player.harvestedFlowers).some(n => n > 0);
    return player.coins < cheapest && plants.length === 0 && !hasFlowers;
}

$('seedTray').onclick = e => {
    if (e.target.id === 'neighborSeeds') {
        send('/api/garden/neighbor-seeds', null, null, 'Your neighbor gave you 3 seeds. Good luck!');
        return;
    }
    const packet = e.target.closest('[data-seed]');
    if (packet) {
        selectedSeed = Number(packet.dataset.seed);
        renderSeedTray();
    }
};

// ---------- shop, basket and album ----------

let openWindow = null;

function openModal(name) {
    openWindow = name;
    $('modal').hidden = false;
    renderModal();
}

function closeModal() {
    openWindow = null;
    $('modal').hidden = true;
}

function renderModal() {
    if (!openWindow) return;
    const discovered = player.flowerCollection.discoveredFlowerIds;
    let cards = '';

    if (openWindow === 'shop') {
        $('modalTitle').textContent = 'Seed Shop';
        $('modalHint').textContent = 'New seeds unlock as you level up.';
        cards = flowers.map(f => {
            const locked = player.level < f.requiredLevel;
            const tooExpensive = player.coins < f.seedPrice;
            return `
            <article class="card packet-card rarity-${f.rarity.toLowerCase()} ${locked ? 'is-locked' : ''}">
                ${pixelIcon(f)}
                <h3>${f.name}</h3>
                <small>${formatTime(f.growthTime)} to grow · sells for ${f.sellPrice}</small>
                <button data-buy="${f.id}" ${locked || tooExpensive ? 'disabled' : ''}>
                    ${locked ? 'Level ' + f.requiredLevel : f.seedPrice + ' coins'}
                </button>
                <span class="owned">${player.seeds[f.id] || 0} owned</span>
            </article>`;
        }).join('');
    }

    if (openWindow === 'basket') {
        $('modalTitle').textContent = 'Harvest Basket';
        $('modalHint').textContent = 'Sell your flowers at the market for coins.';
        cards = flowers.filter(f => player.harvestedFlowers[f.id] > 0).map(f => `
            <article class="card">
                ${pixelIcon(f)}
                <h3>${f.name} × ${player.harvestedFlowers[f.id]}</h3>
                <button data-sell="${f.id}">Sell for ${f.sellPrice}</button>
            </article>`).join('')
            || '<p class="empty">The basket is empty. Grow something first!</p>';
    }

    if (openWindow === 'album') {
        $('modalTitle').textContent = 'Flower Album';
        $('modalHint').textContent = discovered.length + ' of ' + flowers.length + ' flowers found.';
        cards = flowers.map(f => {
            const found = discovered.includes(f.id);
            return `
            <article class="card album-card ${found ? '' : 'unknown'} rarity-${f.rarity.toLowerCase()}">
                ${pixelIcon(f)}
                <h3>${found ? f.name : '???'}</h3>
                <small>${found ? f.description : 'Harvest it to learn more.'}</small>
                <span class="rarity">${f.rarity.toLowerCase()}</span>
            </article>`;
        }).join('');
    }

    $('modalBody').innerHTML = cards;
}

document.querySelectorAll('[data-open]').forEach(button => {
    button.onclick = () => openModal(button.dataset.open);
});
$('modalClose').onclick = closeModal;
$('modal').onclick = e => {
    if (e.target === $('modal')) closeModal();
};

$('modalBody').onclick = async e => {
    const buy = e.target.closest('[data-buy]');
    const sell = e.target.closest('[data-sell]');
    if (buy && !busy) {
        const flower = flowerById(Number(buy.dataset.buy));
        if (await send('/api/player/buy/' + flower.id, null, null, 'Bought a ' + flower.name + ' seed.')) {
            selectedSeed = flower.id;
            bumpCoins();
        }
    }
    if (sell && !busy) {
        const flower = flowerById(Number(sell.dataset.sell));
        if (await send('/api/player/sell/' + flower.id, null, null, 'Sold a ' + flower.name + ' for ' + flower.sellPrice + ' coins.')) {
            bumpCoins();
        }
    }
    renderModal();
};

function bumpCoins() {
    const box = $('coinBox');
    box.classList.remove('bump');
    void box.offsetWidth; // restart the CSS animation
    box.classList.add('bump');
}

// ---------- leaving ----------

$('logout').onclick = async () => {
    await loadCsrfToken();
    const form = document.createElement('form');
    form.method = 'POST';
    form.action = '/logout';
    form.innerHTML = `<input type="hidden" name="${csrfToken.parameterName}" value="${csrfToken.token}">`;
    document.body.append(form);
    form.submit();
};

// ---------- start ----------

(async () => {
    try {
        flowers = await api('/api/flowers');
        await Promise.all([preparePixelArt(flowers), prepareIcons()]);
        await loadGame();
        note('Welcome back, ' + player.username + '!');
        setInterval(updateTimers, 1000);
    } catch (e) {
        note(e.message, true);
    }
})();
