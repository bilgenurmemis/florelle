// pixel.js
// Turns the SVG drawings from art.js into small pixel-art images.
//
// How: the SVG is drawn onto a tiny canvas (for example 28 x 40 pixels),
// half-transparent pixels are made either solid or empty, and a dark
// outline is added around the shape. The browser then shows the tiny
// image scaled up with "image-rendering: pixelated", so every pixel
// becomes a visible square.
//
// The images are made once when the game starts and kept in a cache.

const OUTLINE = [72, 48, 38];
const pixelCache = {};

function svgToImage(svg, width, height) {
    // Remove the thin vector outlines; pixel art gets its own outline below
    const source = svg
        .replace('<svg ', `<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}" shape-rendering="crispEdges" `)
        .replace(/stroke-width="1\.[46]"/g, 'stroke-width="0.01"')
        .replace(/stroke-width="4"/g, 'stroke-width="6"');

    return new Promise((resolve, reject) => {
        const img = new Image();
        img.onload = () => resolve(img);
        img.onerror = reject;
        img.src = 'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(source);
    });
}

async function pixelate(svg, width, height) {
    const img = await svgToImage(svg, width, height);
    const canvas = document.createElement('canvas');
    canvas.width = width;
    canvas.height = height;
    const ctx = canvas.getContext('2d');
    ctx.drawImage(img, 0, 0, width, height);

    const image = ctx.getImageData(0, 0, width, height);
    const px = image.data; // r, g, b, a, r, g, b, a, ...

    // 1. every pixel is either fully visible or fully empty
    for (let i = 0; i < px.length; i += 4) {
        px[i + 3] = px[i + 3] < 110 ? 0 : 255;
    }

    // 2. empty pixels next to a visible one become the outline
    const solid = (x, y) => x >= 0 && y >= 0 && x < width && y < height && px[(y * width + x) * 4 + 3] === 255;
    const result = new Uint8ClampedArray(px);
    for (let y = 0; y < height; y++) {
        for (let x = 0; x < width; x++) {
            const i = (y * width + x) * 4;
            if (px[i + 3] === 0 && (solid(x + 1, y) || solid(x - 1, y) || solid(x, y + 1) || solid(x, y - 1))) {
                result[i] = OUTLINE[0];
                result[i + 1] = OUTLINE[1];
                result[i + 2] = OUTLINE[2];
                result[i + 3] = 255;
            }
        }
    }

    ctx.putImageData(new ImageData(result, width, height), 0, 0);
    return canvas.toDataURL();
}

// A tilled soil patch, used as the background of every plot
const SOIL_SVG = `<svg viewBox="0 0 140 84">
    <ellipse cx="70" cy="46" rx="66" ry="34" fill="#6f4a30"/>
    <ellipse cx="70" cy="40" rx="64" ry="32" fill="#8a5f3e"/>
    <path d="M22 30 Q70 22 118 30 M14 42 Q70 34 126 42 M20 54 Q70 46 120 54" fill="none" stroke="#6f4a30" stroke-width="5"/>
    <path d="M28 25 Q70 18 112 25" fill="none" stroke="#a2714a" stroke-width="4"/>
</svg>`;

// Makes the pixel images for every flower, stage and thirsty state.
async function preparePixelArt(flowers) {
    const soil = await pixelate(SOIL_SVG, 35, 21);
    document.documentElement.style.setProperty('--soil-image', `url(${soil})`);

    const jobs = [];
    for (const flower of flowers) {
        for (const stage of ['SEED', 'SPROUT', 'BUD', 'BLOOM']) {
            for (const thirsty of [false, true]) {
                const key = flower.id + '-' + stage + '-' + thirsty;
                jobs.push(pixelate(drawPlant(flower, stage, thirsty, 1.6), 28, 40)
                    .then(url => pixelCache[key] = url));
            }
        }
        jobs.push(pixelate(drawFlowerIcon(flower), 24, 24)
            .then(url => pixelCache[flower.id + '-icon'] = url));
    }
    await Promise.all(jobs);
}

function pixelPlant(flower, stage, thirsty) {
    const src = pixelCache[flower.id + '-' + stage + '-' + thirsty];
    return `<img class="plant-art pixel ${thirsty ? 'is-thirsty' : ''}" src="${src}" alt="">`;
}

function pixelIcon(flower) {
    return `<img class="flower-icon pixel" src="${pixelCache[flower.id + '-icon']}" alt="">`;
}

// ---------- icons ----------
// The icons are drawn in garden.html as <g id="icon-..."> elements.
// They are turned into pixel images too, so the whole screen matches.

const iconCache = {};

async function prepareIcons() {
    const groups = document.querySelectorAll('defs g[id^="icon-"]');
    for (const group of groups) {
        const svg = `<svg viewBox="0 0 40 40">${group.outerHTML}</svg>`;
        iconCache[group.id.replace('icon-', '')] = await pixelate(svg, 28, 28);
    }
    // Swap every <svg><use href="#icon-x"></svg> on the page for the pixel version
    document.querySelectorAll('svg > use[href^="#icon-"]').forEach(use => {
        use.parentElement.outerHTML = iconImg(use.getAttribute('href').replace('#icon-', ''));
    });
}

function iconImg(name) {
    return `<img class="icon-img" src="${iconCache[name]}" alt="">`;
}
