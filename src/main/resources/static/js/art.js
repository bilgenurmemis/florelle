// art.js
// Draws the flowers as small SVG pictures.
// Every function returns an SVG string, so it can be put into innerHTML.
//
// A plant picture uses a 100 x 140 box. The plant grows out of the
// ground at point (50, 125).

const INK = '#5a4636';
const LEAF = '#7aa652';
const LEAF_DARK = '#5d8a42';

const BASE_X = 50;
const BASE_Y = 125;

// ---------- small building blocks ----------

function stem(height, bend = 6) {
    const topY = BASE_Y - height;
    return `<path d="M${BASE_X} ${BASE_Y} Q${BASE_X + bend} ${BASE_Y - height / 2} ${BASE_X} ${topY}"
                  fill="none" stroke="${LEAF_DARK}" stroke-width="4"/>`;
}

function leaf(x, y, angle, size = 1) {
    return `<path d="M0 0 Q${10 * size} ${-12 * size} ${24 * size} 0 Q${10 * size} ${10 * size} 0 0 Z"
                  transform="translate(${x} ${y}) rotate(${angle})" fill="${LEAF}"/>
            <path d="M${3 * size} 0 Q${12 * size} ${-3 * size} ${20 * size} 0" transform="translate(${x} ${y}) rotate(${angle})"
                  fill="none" stroke="#a3cb73" stroke-width="1.5"/>`;
}

// One petal pointing up, then rotated around the flower center.
function petal(cx, cy, angle, length, width, color, pointy = false) {
    const tip = pointy
        ? `Q${width} ${-length * 0.55} 0 ${-length} Q${-width} ${-length * 0.55} 0 0`
        : `C${width * 1.2} ${-length * 0.3} ${width} ${-length} 0 ${-length} C${-width} ${-length} ${-width * 1.2} ${-length * 0.3} 0 0`;
    // A lighter stripe in the middle of the petal gives it some volume
    const shine = `<path d="M0 ${-length * 0.25} Q${width * 0.35} ${-length * 0.55} 0 ${-length * 0.8} Q${-width * 0.35} ${-length * 0.55} 0 ${-length * 0.25} Z"
                         fill="#ffffff" opacity=".35" stroke="none"/>`;
    return `<g transform="translate(${cx} ${cy}) rotate(${angle})"><path d="M0 0 ${tip} Z" fill="${color}"/>${shine}</g>`;
}

// A ring of petals around (cx, cy).
function petalRing(cx, cy, count, length, width, color, pointy = false, startAngle = 0) {
    let svg = '';
    for (let i = 0; i < count; i++) {
        svg += petal(cx, cy, startAngle + (360 / count) * i, length, width, color, pointy);
    }
    return svg;
}

function dot(cx, cy, r, color, outline = true) {
    const shine = r > 5
        ? `<circle cx="${cx - r * 0.3}" cy="${cy - r * 0.35}" r="${r * 0.35}" fill="#ffffff" opacity=".35" stroke="none"/>`
        : '';
    return `<circle cx="${cx}" cy="${cy}" r="${r}" fill="${color}" ${outline ? '' : 'stroke="none"'}/>${shine}`;
}

// ---------- soft outlines ----------
// Instead of one dark ink color, every shape gets an outline that is
// a darker version of its own fill color. This looks softer.

function darker(hex, amount = 0.6) {
    const r = parseInt(hex.slice(1, 3), 16);
    const g = parseInt(hex.slice(3, 5), 16);
    const b = parseInt(hex.slice(5, 7), 16);
    // mix toward a warm brown so white petals still get a visible outline
    const mix = (c, warm) => Math.round(c * amount + warm * (1 - amount));
    return `rgb(${mix(r, 90)}, ${mix(g, 60)}, ${mix(b, 45)})`;
}

function softOutlines(svg) {
    return svg.replace(/<(path|circle|ellipse|rect)\b([^>]*?)fill="(#[0-9a-fA-F]{6})"([^>]*)>/g,
        (tag, name, before, color, after) => {
            if (/\sstroke="/.test(before + after)) return tag;
            return `<${name}${before}fill="${color}" stroke="${darker(color)}"${after}>`;
        });
}

// ---------- flower heads, one function per shape ----------
// Each one draws a blooming flower centered on (x, y).

const heads = {
    tulip(x, y, f) {
        return `<path d="M${x - 15} ${y - 14} Q${x - 18} ${y + 14} ${x} ${y + 14} Q${x + 18} ${y + 14} ${x + 15} ${y - 14}
                         L${x + 8} ${y - 4} L${x} ${y - 18} L${x - 8} ${y - 4} Z" fill="${f.petalColor}"/>
                <path d="M${x - 6} ${y + 10} Q${x} ${y - 6} ${x + 6} ${y + 10}" fill="none" stroke-width="1.5" opacity=".5"/>`;
    },
    daisy(x, y, f) {
        return petalRing(x, y, 14, 18, 4, f.petalColor) + dot(x, y, 7, f.centerColor);
    },
    lily(x, y, f) {
        let svg = petalRing(x, y, 6, 22, 7, f.petalColor, true, 30);
        for (let i = 0; i < 6; i++) {
            const a = (i * 60 + 30) * Math.PI / 180;
            svg += dot(x + Math.sin(a) * 9, y - Math.cos(a) * 9, 1.3, f.centerColor, false);
        }
        return svg + dot(x, y, 4, '#f3c14b');
    },
    pompom(x, y, f) {
        let svg = '';
        [[-10, 2], [9, 4], [0, -9], [-3, 11], [12, -7]].forEach(([dx, dy]) => {
            svg += dot(x + dx, y + dy, 8, f.petalColor);
            svg += dot(x + dx - 2, y + dy - 2, 2, f.centerColor, false);
        });
        return svg;
    },
    spider(x, y, f) {
        // Red spider lily: thin curled petals and long whiskers
        let svg = '';
        for (let i = 0; i < 6; i++) {
            const a = (i * 60 - 90) * Math.PI / 180;
            const ex = x + Math.cos(a) * 26;
            const ey = y + Math.sin(a) * 22 - 6;
            svg += `<path d="M${x} ${y} Q${x + Math.cos(a + 0.6) * 18} ${y + Math.sin(a + 0.6) * 18 - 8} ${ex} ${ey}"
                     fill="none" stroke="${f.centerColor}" stroke-width="1.3"/>`;
        }
        svg += petalRing(x, y, 6, 17, 4, f.petalColor, true, 30);
        return svg + dot(x, y, 3.5, f.centerColor);
    },
    spike(x, y, f) {
        // Lavender: little buds stacked along the top of the stem
        let svg = '';
        for (let i = 0; i < 7; i++) {
            const by = y + 16 - i * 7;
            svg += `<ellipse cx="${x - 5}" cy="${by}" rx="4" ry="5" fill="${f.petalColor}"/>`;
            svg += `<ellipse cx="${x + 5}" cy="${by - 3}" rx="4" ry="5" fill="${i % 2 ? f.centerColor : f.petalColor}"/>`;
        }
        return svg;
    },
    orchid(x, y, f) {
        return petalRing(x, y, 3, 20, 9, f.petalColor, false, 0)
            + petalRing(x, y, 2, 18, 10, f.petalColor, false, 120)
            + `<path d="M${x - 7} ${y + 2} Q${x} ${y + 20} ${x + 7} ${y + 2} Z" fill="${f.centerColor}"/>`
            + dot(x, y - 1, 3, '#fffaf0');
    },
    star(x, y, f) {
        return petalRing(x, y, 10, 24, 5, f.petalColor, true)
            + petalRing(x, y, 8, 15, 5, f.centerColor, true, 22)
            + dot(x, y, 5, '#f3e3a1');
    },
    sunflower(x, y, f) {
        return petalRing(x, y, 16, 22, 5, f.petalColor, true)
            + dot(x, y, 12, f.centerColor)
            + dot(x - 4, y - 3, 1.6, '#3b2418', false) + dot(x + 4, y + 2, 1.6, '#3b2418', false)
            + dot(x + 1, y - 6, 1.6, '#3b2418', false) + dot(x - 3, y + 5, 1.6, '#3b2418', false);
    },
    poppy(x, y, f) {
        return petalRing(x, y, 4, 17, 13, f.petalColor, false, 45)
            + dot(x, y, 6, f.centerColor)
            + `<path d="M${x - 9} ${y} h18 M${x} ${y - 9} v18" stroke="${f.centerColor}" stroke-width="1.5"/>`;
    },
    cluster(x, y, f) {
        let svg = '';
        [[-11, 4], [9, 6], [0, -8], [12, -8], [-10, -10]].forEach(([dx, dy]) => {
            svg += petalRing(x + dx, y + dy, 5, 8, 5, f.petalColor) + dot(x + dx, y + dy, 2.5, f.centerColor);
        });
        return svg;
    },
    bell(x, y, f) {
        // An arching tip with bells hanging down
        let svg = `<path d="M${x} ${y + 10} Q${x + 4} ${y - 14} ${x + 26} ${y - 6}" fill="none" stroke="${LEAF_DARK}" stroke-width="3"/>`;
        [[x + 4, y + 2], [x + 13, y - 6], [x + 24, y - 3]].forEach(([bx, by]) => {
            svg += `<path d="M${bx - 6} ${by + 14} Q${bx - 6} ${by} ${bx} ${by} Q${bx + 6} ${by} ${bx + 6} ${by + 14}
                     l-3 -3 l-3 3 l-3 -3 Z" fill="${f.petalColor}"/>`;
        });
        return svg;
    },
    cosmos(x, y, f) {
        return petalRing(x, y, 8, 20, 8, f.petalColor, false, 10) + dot(x, y, 6, f.centerColor);
    },
    rose(x, y, f) {
        return dot(x, y, 16, f.petalColor)
            + `<path d="M${x - 8} ${y + 2} Q${x - 6} ${y - 10} ${x + 4} ${y - 9} Q${x + 12} ${y - 2} ${x + 6} ${y + 6}
                       Q${x - 2} ${y + 10} ${x - 4} ${y + 1} Q${x - 2} ${y - 4} ${x + 3} ${y - 2}"
                     fill="none" stroke="${f.centerColor}" stroke-width="2.5"/>`;
    },
    peony(x, y, f) {
        return petalRing(x, y, 9, 20, 9, f.petalColor)
            + petalRing(x, y, 7, 13, 7, f.centerColor, false, 20)
            + dot(x, y, 5, f.petalColor);
    },
    dahlia(x, y, f) {
        return petalRing(x, y, 14, 22, 5, f.petalColor, true)
            + petalRing(x, y, 10, 14, 4, f.centerColor, true, 18)
            + dot(x, y, 4, f.centerColor);
    },
    lotus(x, y, f) {
        // Petals fan out upwards like a cup
        let svg = `<ellipse cx="${x}" cy="${y}" rx="30" ry="22" fill="${f.centerColor}" opacity=".3" stroke="none"/>`;
        [-60, -30, 30, 60].forEach(a => svg += petal(x, y + 8, a, 22, 8, f.centerColor, true));
        [-25, 0, 25].forEach(a => svg += petal(x, y + 8, a, 24, 9, f.petalColor, true));
        return svg;
    }
};

// ---------- stages ----------

function drawSeed(flower) {
    // A little mound of dirt and a marker stick that shows what was planted
    return `<path d="M30 ${BASE_Y} Q50 ${BASE_Y - 16} 70 ${BASE_Y} Z" fill="#8a5a3a"/>
            <path d="M40 ${BASE_Y - 6} Q50 ${BASE_Y - 12} 58 ${BASE_Y - 7}" fill="none" stroke="#a87650" stroke-width="2"/>
            <ellipse cx="50" cy="${BASE_Y - 7}" rx="4" ry="3" fill="#e5c98f"/>
            <path d="M74 ${BASE_Y} V${BASE_Y - 34}" stroke="#c4874f" stroke-width="4"/>
            <rect x="64" y="${BASE_Y - 52}" width="22" height="18" rx="3" fill="#fff6e0"/>
            ${dot(75, BASE_Y - 43, 4, flower.petalColor)}`;
}

function drawSprout() {
    return stem(26, 2)
        + leaf(BASE_X, BASE_Y - 22, -150, 0.9)
        + leaf(BASE_X, BASE_Y - 24, -30, 0.9);
}

function drawBud(flower) {
    const top = BASE_Y - 58;
    return stem(58)
        + leaf(BASE_X + 2, BASE_Y - 20, -20, 1.1)
        + leaf(BASE_X + 1, BASE_Y - 34, 200, 1)
        + `<path d="M${BASE_X} ${top - 18} Q${BASE_X + 10} ${top - 6} ${BASE_X} ${top + 2} Q${BASE_X - 10} ${top - 6} ${BASE_X} ${top - 18} Z"
                 fill="${flower.petalColor}"/>
           <path d="M${BASE_X - 7} ${top - 3} L${BASE_X} ${top + 4} L${BASE_X + 7} ${top - 3}" fill="${LEAF}"/>`;
}

function drawBloom(flower, headScale) {
    const tall = flower.shape === 'spike' || flower.shape === 'bell';
    const height = tall ? 72 : 66;
    const headY = BASE_Y - height - (flower.shape === 'spike' ? 14 : 4);
    const drawHead = heads[flower.shape] || heads.daisy;
    return stem(height)
        + leaf(BASE_X + 2, BASE_Y - 20, -20, 1.2)
        + leaf(BASE_X + 1, BASE_Y - 38, 200, 1.1)
        + `<g transform="translate(${BASE_X} ${headY}) scale(${headScale}) translate(${-BASE_X} ${-headY})">`
        + drawHead(BASE_X, headY, flower)
        + '</g>';
}

// Returns a complete <svg> element for a plant.
// stage is one of SEED, SPROUT, BUD, BLOOM (same names as the Java enum).
function drawPlant(flower, stage, thirsty = false, headScale = 1.3) {
    let body;
    if (stage === 'SEED') body = drawSeed(flower);
    else if (stage === 'SPROUT') body = drawSprout();
    else if (stage === 'BUD') body = drawBud(flower);
    else body = drawBloom(flower, headScale);

    // A thirsty plant leans over a little
    const droop = thirsty && stage !== 'SEED' ? `transform="rotate(10 ${BASE_X} ${BASE_Y})"` : '';

    return `<svg class="plant-art ${thirsty ? 'is-thirsty' : ''}" viewBox="0 0 100 140" aria-hidden="true">
              <g stroke="${INK}" stroke-width="1.6" stroke-linejoin="round" stroke-linecap="round" ${droop}>${softOutlines(body)}</g>
            </svg>`;
}

// Just the flower head, used on seed packets and in the album.
function drawFlowerIcon(flower) {
    const drawHead = heads[flower.shape] || heads.daisy;
    const tall = flower.shape === 'spike' || flower.shape === 'bell';
    return `<svg class="flower-icon" viewBox="0 0 80 80" aria-hidden="true">
              <g stroke="${INK}" stroke-width="1.4" stroke-linejoin="round" stroke-linecap="round"
                 transform="translate(40 40) scale(${tall ? 1.1 : 1.55}) translate(-40 -40)">
                ${softOutlines((tall
                    ? `<path d="M40 78 V50" stroke="${LEAF_DARK}" stroke-width="3"/>` : '')
                    + drawHead(flower.shape === 'bell' ? 28 : 40, flower.shape === 'spike' ? 34 : 42, flower))}
              </g>
            </svg>`;
}
