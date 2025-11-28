        let allQuestions = [];
        let editingId = null;

        async function loadQuestions() {
            try {
                const response = await fetch('/api/questions');
                const data = await response.json();
                allQuestions = data.data;
                displayQuestions(allQuestions);
            } catch (error) {
                alert('Error loading questions: ' + error.message);
            }
        }

        function displayQuestions(questions) {
            const tbody = document.getElementById('questionsTableBody');
            let html = '';
            
            questions.forEach(q => {
                html += `
                    <tr>
                        <td>${q.questionId}</td>
                        <td>${q.content.substring(0, 50)}...</td>
                        <td><span class="badge bg-info">${q.skillType}</span></td>
                        <td><strong>${q.correctOption}</strong></td>
                        <td>${new Date().toLocaleDateString()}</td>
                        <td>
                            <button class="btn btn-sm btn-primary" onclick="editQuestion(${q.questionId})">Edit</button>
                            <button class="btn btn-sm btn-danger" onclick="deleteQuestion(${q.questionId})">Delete</button>
                        </td>
                    </tr>
                `;
            });
            
            tbody.innerHTML = html;
        }

        function editQuestion(id) {
            const q = allQuestions.find(x => x.questionId === id);
            if (!q) return;
            
            editingId = id;
            document.getElementById('content').value = q.content;
            document.getElementById('skillType').value = q.skillType;
            document.getElementById('optionA').value = q.optionA;
            document.getElementById('optionB').value = q.optionB;
            document.getElementById('optionC').value = q.optionC;
            document.getElementById('optionD').value = q.optionD;
            document.getElementById('correctOption').value = q.correctOption;
            document.getElementById('explanation').value = q.explanation || '';
            document.getElementById('modalTitle').textContent = 'Edit Question';
            
            new bootstrap.Modal(document.getElementById('questionModal')).show();
        }

        async function saveQuestion() {
            const dto = {
                content: document.getElementById('content').value,
                skillType: document.getElementById('skillType').value,
                optionA: document.getElementById('optionA').value,
                optionB: document.getElementById('optionB').value,
                optionC: document.getElementById('optionC').value,
                optionD: document.getElementById('optionD').value,
                correctOption: document.getElementById('correctOption').value,
                explanation: document.getElementById('explanation').value
            };
            
            const method = editingId ? 'PUT' : 'POST';
            const url = editingId ? `/api/questions/${editingId}` : '/api/questions';
            
            try {
                const response = await fetch(url, {
                    method: method,
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(dto)
                });
                
                const data = await response.json();
                if (data.success) {
                    bootstrap.Modal.getInstance(document.getElementById('questionModal')).hide();
                    loadQuestions();
                    editingId = null;
                    alert(data.message);
                }
            } catch (error) {
                alert('Error saving question: ' + error.message);
            }
        }

        async function deleteQuestion(id) {
            if (confirm('Delete this question?')) {
                try {
                    const response = await fetch(`/api/questions/${id}`, { method: 'DELETE' });
                    const data = await response.json();
                    if (data.success) {
                        loadQuestions();
                    }
                } catch (error) {
                    alert('Error deleting question: ' + error.message);
                }
            }
        }

        function filterQuestions() {
            const keyword = document.getElementById('searchInput').value.toLowerCase();
            const skill = document.getElementById('skillFilter').value;
            
            let filtered = allQuestions;
            
            if (keyword) {
                filtered = filtered.filter(q => q.content.toLowerCase().includes(keyword));
            }
            
            if (skill) {
                filtered = filtered.filter(q => q.skillType === skill);
            }
            
            displayQuestions(filtered);
        }

        // Reset modal for new question
        document.getElementById('questionModal').addEventListener('hidden.bs.modal', function () {
            if (!editingId) {
                document.getElementById('questionForm').reset();
                document.getElementById('modalTitle').textContent = 'Add Question';
            }
        });

        loadQuestions();