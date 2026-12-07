//
// // =============================================
// // 1. HEART DISEASE PREDICTION
// // =============================================
//
// const predictionForm = document.getElementById("predictionForm");
// const resultBox = document.getElementById("predictionResult");
//
// if (predictionForm && resultBox) {
//
//     predictionForm.addEventListener("submit", async function (event) {
//
//         event.preventDefault();
//
//         const formData = new FormData(predictionForm);
//
//         // Keep the exact XGBoost training feature order.
//         const features = [
//             Number(formData.get("age")),
//             Number(formData.get("sex")),
//             Number(formData.get("cp")),
//             Number(formData.get("trestbps")),
//             Number(formData.get("chol")),
//             Number(formData.get("fbs")),
//             Number(formData.get("restecg")),
//             Number(formData.get("thalach")),
//             Number(formData.get("exang")),
//             Number(formData.get("oldpeak")),
//             Number(formData.get("slope")),
//             Number(formData.get("ca")),
//             Number(formData.get("thal"))
//         ];
//
//         if (!features.every(Number.isFinite)) {
//             resultBox.style.display = "block";
//             resultBox.textContent = "Please enter valid values.";
//             return;
//         }
//
//         const predictButton = predictionForm.querySelector(".predict-btn");
//
//         predictButton.disabled = true;
//         predictButton.textContent = "Predicting...";
//
//         resultBox.style.display = "block";
//         resultBox.textContent = "Processing prediction...";
//
//         try {
//
//             const response = await fetch("/api/prediction/heart-disease", {
//                 method: "POST",
//                 headers: {
//                     "Content-Type": "application/json"
//                 },
//                 body: JSON.stringify({
//                     features: features
//                 })
//             });
//
//             if (!response.ok) {
//                 throw new Error("Prediction API error: " + response.status);
//             }
//
//             const data = await response.json();
//
//             resultBox.replaceChildren();
//
//             const heading = document.createElement("h3");
//             heading.textContent = "Prediction Result";
//
//             const result = document.createElement("p");
//             result.textContent = data.result;
//
//             const probability = document.createElement("p");
//             probability.textContent =
//                 "Model probability for class 1: " +
//                 (Number(data.probability) * 100).toFixed(2) + "%";
//
//             resultBox.append(heading, result, probability);
//
//             resultBox.style.display = "block";
//             resultBox.style.background = "#e0f2fe";
//             resultBox.style.color = "#075985";
//
//         } catch (error) {
//
//             resultBox.textContent = "Error: " + error.message;
//             resultBox.style.background = "#fee2e2";
//             resultBox.style.color = "#991b1b";
//
//         } finally {
//
//             predictButton.disabled = false;
//             predictButton.textContent = "Run Prediction →";
//
//         }
//     });
// }
//
//
// // =============================================
// // 2. CKKS AGE EVALUATION
// // =============================================
//
// const ageForm = document.getElementById("ageForm");
// const ageResult = document.getElementById("ageResult");
//
// if (ageForm && ageResult) {
//
//     ageForm.addEventListener("submit", async function (event) {
//
//         event.preventDefault();
//
//         const age = Number(document.getElementById("ageInput").value);
//
//         ageResult.style.display = "block";
//
//         if (!Number.isFinite(age) || age < 0 || age > 120) {
//             ageResult.textContent = "Please enter an age between 0 and 120.";
//             return;
//         }
//
//         ageResult.textContent = "Running CKKS age evaluation...";
//
//         try {
//
//             const response = await fetch("/api/ckks/evaluate-age", {
//                 method: "POST",
//                 headers: {
//                     "Content-Type": "application/json"
//                 },
//                 body: JSON.stringify({ age: age })
//             });
//
//             if (!response.ok) {
//                 throw new Error("API error: " + response.status);
//             }
//
//             const data = await response.json();
//
//             ageResult.replaceChildren();
//
//             const heading = document.createElement("h3");
//             heading.textContent = "CKKS Age Evaluation Result";
//
//             const ageText = document.createElement("p");
//             ageText.textContent = "Input Age: " + data.age;
//
//             const scoreText = document.createElement("p");
//             scoreText.textContent = "Evaluation Score: " + data.score;
//
//             const message = document.createElement("p");
//             message.textContent = data.message;
//
//             ageResult.append(heading, ageText, scoreText, message);
//
//             ageResult.style.background = "#e0f2fe";
//             ageResult.style.color = "#075985";
//
//         } catch (error) {
//
//             ageResult.textContent = "Error: " + error.message;
//             ageResult.style.background = "#fee2e2";
//             ageResult.style.color = "#991b1b";
//
//         }
//     });
// }
//
//
// // =============================================
// // 3. CKKS THAL COMPARISON
// // =============================================
//
// const thalForm = document.getElementById("thalForm");
// const thalResult = document.getElementById("thalResult");
//
// if (thalForm && thalResult) {
//
//     thalForm.addEventListener("submit", async function (event) {
//
//         event.preventDefault();
//
//         const thal = Number(document.getElementById("thalInput").value);
//
//         thalResult.style.display = "block";
//         thalResult.textContent = "Running CKKS comparison...";
//
//         try {
//
//             const response = await fetch("/api/ckks/compare-thal", {
//                 method: "POST",
//                 headers: {
//                     "Content-Type": "application/json"
//                 },
//                 body: JSON.stringify({ thal: thal })
//             });
//
//             if (!response.ok) {
//                 throw new Error("API error: " + response.status);
//             }
//
//             const data = await response.json();
//
//             thalResult.replaceChildren();
//
//             const heading = document.createElement("h3");
//             heading.textContent = "CKKS Comparison Result";
//
//             const inputText = document.createElement("p");
//             inputText.textContent = "Input Thal: " + data.thal;
//
//             const scoreText = document.createElement("p");
//             scoreText.textContent =
//                 "Approximation Score: " + data.approximationScore;
//
//             const branchText = document.createElement("p");
//             branchText.textContent =
//                 "Selected Branch: " + data.selectedBranch;
//
//             thalResult.append(
//                 heading,
//                 inputText,
//                 scoreText,
//                 branchText
//             );
//
//             thalResult.style.background = "#e0f2fe";
//             thalResult.style.color = "#075985";
//
//         } catch (error) {
//
//             thalResult.textContent = "Error: " + error.message;
//             thalResult.style.background = "#fee2e2";
//             thalResult.style.color = "#991b1b";
//
//         }
//     });
// }
//
//
// // =============================================
// // 4. SIDEBAR NAVIGATION
// // =============================================
//
// const sectionTitles = {
//     dashboard: "Overview Dashboard",
//     prediction: "Heart Disease Prediction",
//     ckks: "CKKS Encryption Lab",
//     history: "Prediction History",
//     analysis: "Model Analysis",
//     about: "About Project"
// };
//
// const pageTitle = document.getElementById("pageTitle");
//
// function showSection(sectionId) {
//
//     const targetSection = document.getElementById(sectionId);
//
//     // Do nothing if the section does not exist.
//     if (!targetSection || !sectionTitles[sectionId]) {
//         return;
//     }
//
//     // Hide all sections.
//     document.querySelectorAll(".page-section").forEach(section => {
//         section.classList.remove("active");
//     });
//
//     // Display the selected section.
//     targetSection.classList.add("active");
//
//     // Update the active sidebar link.
//     document.querySelectorAll(".nav-link").forEach(link => {
//         link.classList.toggle(
//             "active",
//             link.dataset.section === sectionId
//         );
//     });
//
//     // Update the page heading.
//     if (pageTitle) {
//         pageTitle.textContent = sectionTitles[sectionId];
//     }
//
//     // Return the page to the top.
//     window.scrollTo({
//         top: 0,
//         behavior: "smooth"
//     });
// }
//
//
// // Handle sidebar and Start Prediction clicks.
// document.addEventListener("click", function (event) {
//
//     const link = event.target.closest(
//         ".nav-link[data-section], .primary-link[data-section]"
//     );
//
//     if (!link) {
//         return;
//     }
//
//     const sectionId = link.dataset.section;
//
//     if (!sectionTitles[sectionId]) {
//         return;
//     }
//
//     event.preventDefault();
//
//     showSection(sectionId);
//
//     // Update the browser URL and history.
//     if (window.location.hash !== "#" + sectionId) {
//         window.location.hash = sectionId;
//     }
// });
//
//
// // Open the correct section when the page loads.
// function loadInitialSection() {
//
//     const sectionId = window.location.hash.substring(1);
//
//     if (sectionTitles[sectionId]) {
//         showSection(sectionId);
//     } else {
//         showSection("dashboard");
//     }
// }
//
// loadInitialSection();
//
//
// // Handle browser Back and Forward buttons.
// window.addEventListener("hashchange", function () {
//
//     const sectionId = window.location.hash.substring(1);
//
//     if (sectionTitles[sectionId]) {
//         showSection(sectionId);
//     } else {
//         showSection("dashboard");
//     }
// });
//
//
// // =============================================
// // 5. PREDICTION HISTORY BUTTON
// // =============================================
//
// const refreshHistoryButton = document.getElementById("refreshHistory");
//
// if (refreshHistoryButton) {
//
//     refreshHistoryButton.addEventListener("click", function () {
//
//         const historyContent = document.getElementById("historyContent");
//
//         if (historyContent) {
//             historyContent.textContent =
//                 "The prediction history retrieval API has not been implemented yet.";
//         }
//
//     });
// }



document.addEventListener("DOMContentLoaded", function () {

    // ---------------- NAVIGATION ----------------

    const navLinks = document.querySelectorAll("[data-section]");
    const sections = document.querySelectorAll(".page-section");
    const pageTitle = document.getElementById("pageTitle");

    function showSection(sectionId) {
        const target = document.getElementById(sectionId);
        if (!target || !target.classList.contains("page-section")) return;

        sections.forEach(section => section.classList.remove("active"));

        navLinks.forEach(link => {
            link.classList.toggle(
                "active",
                link.dataset.section === sectionId
            );
        });

        target.classList.add("active");
        if (sectionId === "history") {
            loadPredictionHistory();
        }

        if (sectionId === "overview") {
            loadDashboardStatistics();
        }

        const activeLink = document.querySelector(
            `.nav-link[data-section="${sectionId}"]`
        );

        if (pageTitle && activeLink) {
            pageTitle.textContent = activeLink.textContent.trim();
        }

        history.replaceState(null, "", "#" + sectionId);
    }

    navLinks.forEach(link => {
        link.addEventListener("click", function (event) {
            event.preventDefault();
            showSection(this.dataset.section);
        });
    });

    const initialSection = location.hash.replace("#", "");
    if (initialSection && document.getElementById(initialSection)) {
        showSection(initialSection);
    } else {
        showSection("overview");
    }


// ---------------- DASHBOARD STATISTICS ----------------

    async function loadDashboardStatistics() {
        try {
            const response = await fetch("/api/prediction/statistics");

            if (!response.ok) {
                throw new Error("Unable to load dashboard statistics");
            }

            const data = await response.json();

            document.getElementById("totalPredictions").textContent =
                data.totalPredictions ?? 0;

            document.getElementById("diseasePredicted").textContent =
                data.diseasePredicted ?? 0;

            document.getElementById("noDiseasePredicted").textContent =
                data.noDiseasePredicted ?? 0;

            const probability = data.latestPrediction
                ? (Number(data.latestPrediction.probability) * 100).toFixed(2) + "%"
                : "—";

            document.getElementById("latestProbability").textContent =
                probability;

        } catch (error) {
            console.error("Dashboard statistics error:", error);

            [
                "totalPredictions",
                "diseasePredicted",
                "noDiseasePredicted",
                "latestProbability"
            ].forEach(id => {
                const element = document.getElementById(id);
                if (element) {
                    element.textContent = "Unavailable";
                }
            });
        }
    }

    // ---------------- COMMON RESULT DISPLAY ----------------

    function showResult(element, message, type = "success") {
        element.className = "result-box " + type;
        element.innerHTML = message;
        element.classList.remove("hidden");
    }

    function showError(element, error) {
        showResult(
            element,
            "Request failed: " + escapeHTML(error.message || "Please check that the backend is running."),
            "error"
        );
    }

    function escapeHTML(value) {
        return String(value).replace(/[&<>"']/g, character => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#039;"
        })[character]);
    }

    async function postJSON(url, data) {
        const response = await fetch(url, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(data)
        });

        const responseText = await response.text();

        let result;
        try {
            result = responseText ? JSON.parse(responseText) : {};
        } catch {
            throw new Error("The server returned an invalid response.");
        }

        if (!response.ok) {
            throw new Error(result.message || result.error || "Server error: " + response.status);
        }

        return result;
    }

    // ---------------- HEART DISEASE PREDICTION ----------------

    const predictionForm = document.getElementById("predictionForm");
    const predictionResult = document.getElementById("predictionResult");

    predictionForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const button = predictionForm.querySelector("button[type='submit']");
        button.disabled = true;
        button.textContent = "Processing...";

        const features = [
            Number(document.getElementById("age").value),
            Number(document.getElementById("sex").value),
            Number(document.getElementById("cp").value),
            Number(document.getElementById("trestbps").value),
            Number(document.getElementById("chol").value),
            Number(document.getElementById("fbs").value),
            Number(document.getElementById("restecg").value),
            Number(document.getElementById("thalach").value),
            Number(document.getElementById("exang").value),
            Number(document.getElementById("oldpeak").value),
            Number(document.getElementById("slope").value),
            Number(document.getElementById("ca").value),
            Number(document.getElementById("thal").value)
        ];

        try {
            const result = await postJSON(
                "/api/prediction/heart-disease",
                { features: features }
            );

            const prediction = escapeHTML(result.prediction);
            const probability = Number(result.probability);
            const probabilityText = Number.isFinite(probability)
                ? (probability * 100).toFixed(2) + "%"
                : "Not provided";

            const resultText = escapeHTML(
                result.result || "Prediction completed"
            );

            showResult(
                predictionResult,
                `<h3>Prediction Completed</h3>
                 <p><strong>Prediction:</strong> ${prediction}</p>
                 <p><strong>Model probability (class 1):</strong> ${probabilityText}</p>
                 <p><strong>Result:</strong> ${resultText}</p>
                 <p>Prediction request completed successfully.</p>`,
                "success"
            );

        } catch (error) {
            showError(predictionResult, error);
        } finally {
            button.disabled = false;
            button.textContent = "Generate Prediction →";
        }
    });

    // ---------------- CKKS AGE EVALUATION ----------------

    const ageForm = document.getElementById("ageForm");
    const ageResult = document.getElementById("ageResult");

    ageForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const button = ageForm.querySelector("button[type='submit']");
        const age = Number(document.getElementById("ageInput").value);

        if (!Number.isFinite(age) || age < 1 || age > 120) {
            showResult(ageResult, "Please enter an age between 1 and 120.", "error");
            return;
        }

        button.disabled = true;
        button.textContent = "Evaluating...";

        try {
            const result = await postJSON(
                "/api/ckks/evaluate-age",
                { age: age }
            );

            showResult(
                ageResult,
                `<h3>CKKS Evaluation Completed</h3>
                 <p><strong>Input age:</strong> ${escapeHTML(result.age)}</p>
                 <p><strong>Evaluation output:</strong> ${escapeHTML(result.score)}</p>
                 <p>${escapeHTML(result.message || "Encrypted computation completed successfully.")}</p>
                 <p class="muted">Demonstration output from the CKKS polynomial evaluation.</p>`,
                "success"
            );

        } catch (error) {
            showError(ageResult, error);
        } finally {
            button.disabled = false;
            button.textContent = "Evaluate with CKKS";
        }
    });

    // ---------------- CKKS THAL COMPARISON ----------------

    const thalForm = document.getElementById("thalForm");
    const thalResult = document.getElementById("thalResult");

    thalForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const button = thalForm.querySelector("button[type='submit']");
        const thal = Number(document.getElementById("thalInput").value);

        button.disabled = true;
        button.textContent = "Comparing...";

        try {
            const result = await postJSON(
                "/api/ckks/compare-thal",
                { thal: thal }
            );

            showResult(
                thalResult,
                `<h3>CKKS Comparison Completed</h3>
                 <p><strong>Input thal:</strong> ${escapeHTML(result.thal ?? thal)}</p>
                 <p><strong>Approximation score:</strong> ${escapeHTML(result.approximationScore)}</p>
                 <p><strong>Selected branch:</strong> ${escapeHTML(result.selectedBranch)}</p>
                 <p class="muted">This is an approximate comparison demonstration.</p>`,
                "success"
            );

        } catch (error) {
            showError(thalResult, error);
        } finally {
            button.disabled = false;
            button.textContent = "Run CKKS Comparison";
        }
    });

    // ---------------- HISTORY PLACEHOLDER ----------------


    // ---------------- PREDICTION HISTORY ----------------

    const refreshHistory = document.getElementById("refreshHistory");
    const historyContent = document.getElementById("historyContent");

    async function loadPredictionHistory() {

        refreshHistory.disabled = true;
        refreshHistory.textContent = "Loading...";

        historyContent.innerHTML = `
            <p class="muted">Loading prediction records...</p>
        `;

        try {
            const response = await fetch("/api/prediction/history");

            if (!response.ok) {
                throw new Error("Unable to load history. Status: " + response.status);
            }

            const records = await response.json();

            if (!Array.isArray(records) || records.length === 0) {
                historyContent.innerHTML = `
                    <div class="history-empty">
                        <div class="large-icon">🗂️</div>
                        <h3>No Prediction Records</h3>
                        <p>Generate a heart disease prediction to create your first history record.</p>
                    </div>
                `;
                return;
            }

            const rows = records.map(record => {

                const probability = Number(record.probability);
                const probabilityText = Number.isFinite(probability)
                    ? (probability * 100).toFixed(2) + "%"
                    : "N/A";

                const predictionText =
                    Number(record.prediction) === 1
                        ? "Disease predicted"
                        : "No disease predicted";

                const dateText = record.createdAt
                    ? new Date(record.createdAt).toLocaleString()
                    : "N/A";

                return `
                    <tr>
                        <td>${escapeHTML(record.id)}</td>
                        <td>${escapeHTML(predictionText)}</td>
                        <td>${escapeHTML(probabilityText)}</td>
                        <td>${escapeHTML(record.result || predictionText)}</td>
                        <td>${escapeHTML(dateText)}</td>
                    </tr>
                `;
            }).join("");

            historyContent.innerHTML = `
                <div class="history-table-wrapper">
                    <table class="data-table history-table">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Prediction</th>
                                <th>Probability</th>
                                <th>Result</th>
                                <th>Date & Time</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${rows}
                        </tbody>
                    </table>
                </div>
                <p class="muted history-count">
                    Total saved records: ${records.length}
                </p>
            `;

        } catch (error) {
            historyContent.innerHTML = `
                <div class="history-empty">
                    <div class="large-icon">⚠️</div>
                    <h3>Unable to Load History</h3>
                    <p>${escapeHTML(error.message)}</p>
                </div>
            `;
        } finally {
            refreshHistory.disabled = false;
            refreshHistory.textContent = "↻ Refresh";
        }
    }

    refreshHistory.addEventListener("click", loadPredictionHistory);

// Load dashboard statistics on startup
    loadDashboardStatistics();


});
