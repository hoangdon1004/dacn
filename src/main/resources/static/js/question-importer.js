window.parsedQuestionsData = [];

function escapeHtml(str) {
    return String(str || '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}

function initQuestionFileInput(inputId) {
    const input = document.getElementById(inputId);
    if (!input) return;
    input.addEventListener('change', async function (e) {
        const file = e.target.files[0];
        if (!file) return;

        const fileName = file.name.toLowerCase();
        try {
            let questions = [];
            if (fileName.endsWith('.json')) {
                questions = parseQuestionsFromJson(await file.text());
            } else if (fileName.endsWith('.txt')) {
                questions = parseQuestionsFromText(await file.text());
            } else if (fileName.endsWith('.docx')) {
                const arrayBuffer = await file.arrayBuffer();
                const result = await mammoth.extractRawText({ arrayBuffer });
                questions = parseQuestionsFromText(result.value);
            } else {
                throw new Error('Định dạng file không được hỗ trợ. Vui lòng chọn file .docx, .txt hoặc .json.');
            }
            window.parsedQuestionsData = questions;
            renderPreviewList();
        } catch (error) {
            console.error('Lỗi khi xử lý file:', error);
            window.parsedQuestionsData = [];
            document.getElementById('previewCount').textContent = '0 câu hỏi';
            document.getElementById('uploadConfirmBtn').disabled = true;
            const preview = document.getElementById('previewList');
            if (preview) {
                preview.innerHTML = '<div class="alert alert-danger m-3">Lỗi đọc file: ' + escapeHtml(error.message) + '</div>';
            }
        }
    });
}

function renderPreviewList() {
    const listContainer = document.getElementById('previewList');
    const countBadge = document.getElementById('previewCount');
    const uploadBtn = document.getElementById('uploadConfirmBtn');
    if (!listContainer) return;

    const questions = window.parsedQuestionsData || [];
    countBadge.textContent = `${questions.length} câu hỏi`;
    uploadBtn.disabled = questions.length === 0;

    if (questions.length === 0) {
        listContainer.innerHTML = '<div class="text-center py-4 text-muted">Không tìm thấy câu hỏi hợp lệ trong file</div>';
        return;
    }

    let html = '<div class="list-group list-group-flush">';
    questions.forEach((q, idx) => {
        const previewText = q.text.length > 80 ? q.text.substring(0, 80) + '...' : q.text;
        html += `
            <div class="list-group-item p-3 d-flex justify-content-between align-items-start">
                <div class="flex-grow-1">
                    <h6 class="mb-2"><strong>Câu ${q.number}: </strong>${escapeHtml(previewText)}</h6>
                    <small class="text-muted">
                        Loại: <span class="badge bg-light text-dark border">${escapeHtml(q.skillType || 'READING')}</span>
                        | Đáp án: <span class="badge bg-success-subtle text-success border border-success-subtle">${escapeHtml(q.correctAnswer || 'A')}</span>
                    </small>
                </div>
                <button class="btn btn-sm btn-outline-danger ms-3" onclick="removeQuestionFromPreview(${idx})">
                    <i class="fas fa-trash"></i> Xóa
                </button>
            </div>`;
    });
    html += '</div>';
    listContainer.innerHTML = html;
}

function removeQuestionFromPreview(index) {
    if (!window.parsedQuestionsData) return;
    window.parsedQuestionsData.splice(index, 1);
    renderPreviewList();
}

function parseQuestionsFromJson(jsonText) {
    const raw = JSON.parse(jsonText);
    const items = Array.isArray(raw)
        ? raw
        : (Array.isArray(raw.questions) ? raw.questions : (Array.isArray(raw.data) ? raw.data : null));

    if (!items) throw new Error('File JSON phải là danh sách câu hỏi (mảng JSON).');

    return items.map((item, idx) => {
        const options = Array.isArray(item.options)
            ? item.options.map(o => ({ label: String(o.label || '').trim().toUpperCase(), text: String(o.text || '').trim() }))
            : ['A', 'B', 'C', 'D']
                .filter(k => item['option' + k] != null)
                .map(k => ({ label: k, text: String(item['option' + k]).trim() }));

        let skill = String(item.skillType || 'READING').trim().toUpperCase();
        if (skill === 'LISTENING') skill = 'READING';

        return {
            number: item.number || (idx + 1),
            text: String(item.text || item.content || '').trim(),
            type: item.type || 'MULTIPLE_CHOICE',
            options,
            passage: String(item.passage || '').trim(),
            correctAnswer: String(item.correctAnswer || item.correctOption || 'A').trim().toUpperCase(),
            explanation: String(item.explanation || '').trim(),
            skillType: skill
        };
    }).filter(q => q.text.length > 0 && q.options.length >= 2);
}

function parseQuestionsFromText(text) {
    const questions = [];
    const normalized = '\n' + text.replace(/\r\n/g, '\n').replace(/\r/g, '\n');

    let rawBlocks = [];
    if (/\n[ \t]*Question\s+\d+\b/i.test(normalized)) {
        const parts = normalized.split(/\n[ \t]*Question\s+(\d+)\b[^\n]*\n/i);
        for (let i = 1; i < parts.length; i += 2) {
            rawBlocks.push({ number: parseInt(parts[i], 10), prefix: parts[i - 1] || '', content: parts[i + 1] || '' });
        }
    } else {
        const blocks = normalized.split(/\n(?=\d+\.\s)/).filter(s => s.trim());
        for (const block of blocks) {
            const match = block.trim().match(/^(\d+)\.\s+([\s\S]*)$/);
            if (match) rawBlocks.push({ number: parseInt(match[1], 10), prefix: '', content: match[2] });
        }
    }

    let inheritedSkill = null;
    let currentPassage = '';
    let pendingPassageFromPrev = '';

    for (const qBlock of rawBlocks) {
        if (/={4,}/.test(qBlock.prefix)) {
            inheritedSkill = null;
            currentPassage = '';
        }
        const afterDivider = qBlock.prefix.split(/={4,}/).pop();
        const prefixSkills = [...afterDivider.matchAll(/(?:^|\n)[ \t]*Skill(?:\s*Type)?:\s*(VOCABULARY|GRAMMAR|READING|LISTENING)\b/gi)];
        if (prefixSkills.length > 0) {
            inheritedSkill = prefixSkills[prefixSkills.length - 1][1].toUpperCase();
        }

        let block = qBlock.content.split(/\n[ \t]*(?:---+|_{3,}|={3,})[ \t]*(?:\n|$)/)[0].trim();
        if (!block) continue;

        let passageForThis = pendingPassageFromPrev;
        pendingPassageFromPrev = '';

        let explicitSkill = null;
        const inlineSkillMatch = block.match(/(?:^|\n)[ \t]*Skill(?:\s*Type)?:\s*(VOCABULARY|GRAMMAR|READING|LISTENING)\b/i);
        if (inlineSkillMatch) {
            explicitSkill = inlineSkillMatch[1].toUpperCase();
            block = block.replace(/(?:^|\n)[ \t]*Skill(?:\s*Type)?:\s*(?:VOCABULARY|GRAMMAR|READING|LISTENING)\b[^\n]*/gi, '').trim();
        }

        const normCheck = block.replace(/(^|\n)[ \t]*(?:\[\*\]|\[CORRECT\]|\*)[ \t]*([A-D]\.)[ \t]+/gi, '$1$2 [*] ');
        const firstOptIdx = normCheck.search(/(?:^|\n|\s)A\.\s/);
        const doanVanIdx = normCheck.search(/Doan_van:\s*/i);
        if (doanVanIdx !== -1 && firstOptIdx !== -1 && doanVanIdx > firstOptIdx) {
            const splitAfter = block.split(/Doan_van:\s*/i);
            block = splitAfter[0].trim();
            pendingPassageFromPrev = (splitAfter[1] || '').trim();
        }

        let explanation = '';
        const expMatch = block.match(/\n[ \t]*(?:Explanation|Note|Giải thích):\s*([\s\S]+)$/i);
        if (expMatch) {
            explanation = expMatch[1].trim();
            block = block.slice(0, expMatch.index).trim();
        }

        block = block.replace(/(^|\n)[ \t]*(?:\[\*\]|\[CORRECT\]|\*)[ \t]*([A-D]\.)[ \t]+/gi, '$1$2 [*] ');
        const parts = block.split(/(?:\n|\s)([A-D]\.)\s+/);
        let questionHeader = (parts[0] || '').trim();

        const headerLineMatch = questionHeader.match(/^(READING(?:\s+COMPREHENSION)?|VOCABULARY|GRAMMAR|LISTENING(?:\s+COMPREHENSION)?)\s*\n+/i);
        if (headerLineMatch) {
            if (!explicitSkill) explicitSkill = headerLineMatch[1].split(/\s+/)[0].toUpperCase();
            questionHeader = questionHeader.slice(headerLineMatch[0].length).trim();
        }

        let hasInlinePassage = false;
        if (/^Doan_van:\s*/i.test(questionHeader) || /\nDoan_van:\s*/i.test(questionHeader)) {
            hasInlinePassage = true;
            const afterTag = questionHeader.replace(/^[\s\S]*?Doan_van:\s*/i, '').trim();
            const paragraphs = afterTag.split(/\n[ \t]*\n/).map(p => p.trim()).filter(Boolean);
            if (paragraphs.length >= 2) {
                questionHeader = paragraphs[paragraphs.length - 1];
                passageForThis = paragraphs.slice(0, -1).join('\n\n');
            } else {
                const lines = afterTag.split('\n').map(l => l.trim()).filter(Boolean);
                if (lines.length >= 2) {
                    questionHeader = lines[lines.length - 1];
                    passageForThis = lines.slice(0, -1).join(' ');
                } else {
                    passageForThis = afterTag;
                }
            }
            currentPassage = passageForThis;
        }

        const options = [];
        let correctAnswer = null;
        for (let i = 1; i < parts.length; i += 2) {
            if (i + 1 < parts.length) {
                const label = parts[i].replace('.', '').trim().toUpperCase();
                let optText = parts[i + 1].trim();
                if (/^(?:\[\*\]|\[CORRECT\])/i.test(optText)) {
                    correctAnswer = label;
                    optText = optText.replace(/^(?:\[\*\]|\[CORRECT\])\s*/i, '').trim();
                }
                options.push({ label, text: optText });
            }
        }

        const uniqueLabels = new Set(options.map(o => o.label));
        if (!questionHeader || !uniqueLabels.has('A') || uniqueLabels.size < 2) continue;

        let detectedSkillType;
        if (hasInlinePassage || passageForThis) detectedSkillType = 'READING';
        else if (explicitSkill) detectedSkillType = explicitSkill;
        else if (questionHeader.includes('___') || questionHeader.includes('---')) detectedSkillType = 'GRAMMAR';
        else if (inheritedSkill) detectedSkillType = inheritedSkill;
        else detectedSkillType = 'VOCABULARY';

        let finalPassage = detectedSkillType === 'READING' ? (passageForThis || currentPassage || '') : '';

        // shortcut: Backend enum SkillType chưa có LISTENING nên gộp vào READING, tách riêng khi thêm SkillType.LISTENING
        if (detectedSkillType === 'LISTENING') detectedSkillType = 'READING';

        questions.push({
            number: qBlock.number,
            text: questionHeader,
            options,
            type: 'MULTIPLE_CHOICE',
            passage: finalPassage,
            correctAnswer: correctAnswer || 'A',
            explanation,
            skillType: detectedSkillType
        });
    }

    return questions;
}
