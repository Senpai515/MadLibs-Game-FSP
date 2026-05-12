const API_URL = "http://localhost:8080/api";

const elements = {
    screen1: document.getElementById('screen-1'),
    screen2: document.getElementById('screen-2'),
    screen3: document.getElementById('screen-3'),
    inputText: document.getElementById('input-text'),
    btnParse: document.getElementById('btn-parse'),
    btnSample: document.getElementById('btn-sample'),
    btnSubmit: document.getElementById('btn-submit'),
    btnRestart: document.getElementById('btn-restart'),
    blanksContainer: document.getElementById('blanks-container'),
    blankCount: document.getElementById('blank-count'),
    loading: document.getElementById('loading'),
    resultUser: document.getElementById('result-user'),
    resultOriginal: document.getElementById('result-original'),
    score: document.getElementById('score'),
    maxScore: document.getElementById('max-score')
};

let currentParsedData = [];

const SAMPLE_TEXT = "The eccentric detective slowly walked into the dark room. He noticed a shiny object on the wooden table. 'This is absolutely incredible!' he shouted, picking up the mysterious artifact.";

// --- Screen Management ---
function showScreen(screenEl) {
    document.querySelectorAll('.screen').forEach(s => s.classList.remove('active'));
    screenEl.classList.add('active');
}

// --- Event Listeners ---
elements.btnSample.addEventListener('click', () => {
    elements.inputText.value = SAMPLE_TEXT;
});

elements.btnRestart.addEventListener('click', () => {
    elements.inputText.value = '';
    showScreen(elements.screen1);
});

elements.btnParse.addEventListener('click', async () => {
    const text = elements.inputText.value.trim();
    if (!text) return alert("Please enter some text!");

    elements.loading.classList.remove('hidden');
    
    try {
        const response = await fetch(`${API_URL}/parse`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ text })
        });
        
        if (!response.ok) throw new Error("Backend unavailable");
        currentParsedData = await response.json();
        
    } catch (e) {
        console.warn("Backend failed, using offline fallback parser.", e);
        currentParsedData = fallbackParse(text);
    }

    elements.loading.classList.add('hidden');
    renderBlanksScreen();
});

elements.btnSubmit.addEventListener('click', async () => {
    // Collect inputs
    const inputs = elements.blanksContainer.querySelectorAll('.blank-input');
    inputs.forEach(input => {
        const idx = parseInt(input.getAttribute('data-index'), 10);
        const originalObj = currentParsedData.find(w => w.index === idx);
        if (originalObj) {
            originalObj.userWord = input.value.trim() || "______";
        }
    });

    try {
        const response = await fetch(`${API_URL}/result`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(currentParsedData)
        });
        
        if (!response.ok) throw new Error("Backend unavailable");
        const resultData = await response.json();
        renderResultsScreen(resultData);
        
    } catch (e) {
        console.warn("Backend failed, using offline fallback result compiler.", e);
        renderResultsScreen(fallbackResult(currentParsedData));
    }
});

// --- Rendering Logic ---
function renderBlanksScreen() {
    elements.blanksContainer.innerHTML = '';
    let blankCount = 0;

    currentParsedData.forEach(word => {
        const spacing = word.original.match(/^[.,!?;:]/) ? "" : " ";
        
        if (word.isBlank) {
            blankCount++;
            const wrapper = document.createElement('div');
            wrapper.className = 'blank-wrapper';
            
            const label = document.createElement('span');
            label.className = `blank-label cat-${word.category.toLowerCase()}`;
            label.innerText = `[${word.category}]`;
            
            const input = document.createElement('input');
            input.type = 'text';
            input.className = 'blank-input';
            input.dataset.index = word.index;
            input.style.color = `var(--cat-${word.category.toLowerCase()})`;
            
            wrapper.appendChild(label);
            wrapper.appendChild(input);
            
            elements.blanksContainer.appendChild(document.createTextNode(spacing));
            elements.blanksContainer.appendChild(wrapper);
        } else {
            elements.blanksContainer.appendChild(document.createTextNode(spacing + word.original));
        }
    });

    elements.blankCount.innerText = blankCount;
    showScreen(elements.screen2);
}

function renderResultsScreen(data) {
    elements.resultUser.innerHTML = data.completedTextHTML;
    elements.resultOriginal.innerHTML = data.originalTextHTML;
    elements.score.innerText = data.score;
    elements.maxScore.innerText = data.maxScore;
    
    showScreen(elements.screen3);
    triggerConfetti();
}

// --- Visual Effects ---
function triggerConfetti() {
    const colors = ['#C0392B', '#D4A017', '#2980B9', '#27AE60'];
    for (let i = 0; i < 70; i++) {
        const conf = document.createElement('div');
        conf.style.position = 'fixed';
        conf.style.top = '-10px';
        conf.style.width = '10px';
        conf.style.height = '10px';
        conf.style.zIndex = '9999';
        conf.style.left = Math.random() * 100 + 'vw';
        conf.style.backgroundColor = colors[Math.floor(Math.random() * colors.length)];
        conf.style.transition = 'transform 3s ease-in, top 3s ease-in';
        document.body.appendChild(conf);
        
        setTimeout(() => {
            conf.style.top = '100vh';
            conf.style.transform = `rotate(${Math.random() * 720}deg)`;
        }, 50);
        setTimeout(() => conf.remove(), 3000);
    }
}

// --- Offline Fallback Logic ---
function fallbackParse(text) {
    const tokens = text.match(/[\w'-]+|[.,!?;:]/g) || [];
    const categories = ["NOUN", "VERB", "ADJECTIVE", "ADVERB"];
    return tokens.map((token, index) => {
        const isWord = /^[a-zA-Z]/.test(token);
        const isBlank = isWord && Math.random() < 0.3;
        const category = isBlank ? categories[Math.floor(Math.random() * categories.length)] : null;
        return { index, original: token, category, isBlank };
    });
}

function fallbackResult(words) {
    let completedTextHTML = "";
    let originalTextHTML = "";
    let maxScore = 0;
    words.forEach(word => {
        const sp = word.original.match(/^[.,!?;:]/) ? "" : " ";
        const uVal = word.userWord ? word.userWord.replace(/</g, "&lt;") : "[blank]";
        const cClass = word.category ? word.category.toLowerCase() : "noun";
        completedTextHTML += word.isBlank ? `${sp}<span class="highlight-${cClass}">${uVal}</span>` : `${sp}${word.original}`;
        originalTextHTML += word.isBlank ? `${sp}<span class="highlight-${cClass}">${word.original}</span>` : `${sp}${word.original}`;
        if (word.isBlank) maxScore++;
    });
    return { completedTextHTML: completedTextHTML.trim(), originalTextHTML: originalTextHTML.trim(), score: 0, maxScore };
}