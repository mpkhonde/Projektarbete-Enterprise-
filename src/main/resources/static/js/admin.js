// ----------------------------------------------------
// Admin-sida för att hantera användare
// ----------------------------------------------------
class AdminPage {
    constructor() {
        // Plockar ut JWT från localStorage
        this.token = localStorage.getItem("jwt");
        // Tbody där alla rader ska hamna
        this.tbody = document.getElementById("user-table");

        // Om ingen token → skicka tillbaka till startsidan
        if (!this.token) {
            alert("Du är inte inloggad.");
            window.location.href = "/index.html";
            return;
        }

        // Startpunkt för sidan
        this.init();
    }

    // ------------------------------------------------
    // Init – körs när sidan laddas
    // ------------------------------------------------
    init() {
        this.setupHeaderButtons();  // <--- NYTT: logga ut + ladda användare
        this.verifyAdmin();
        this.addGlobalListeners();
        this.loadUsers();
    }

    // ------------------------------------------------
    // Knapparna ovanför tabellen (Logga ut, Ladda användare)
    // ------------------------------------------------
    setupHeaderButtons() {
        const logoutBtn = document.getElementById("logout-btn");
        const reloadBtn = document.getElementById("reload-btn");

        if (logoutBtn) {
            logoutBtn.addEventListener("click", () => {
                localStorage.removeItem("jwt");
                window.location.href = "/index.html";
            });
        }

        if (reloadBtn) {
            reloadBtn.addEventListener("click", () => {
                this.loadUsers();
            });
        }
    }

    // ------------------------------------------------
    // Kollar om JWT innehåller admin-roll
    // ------------------------------------------------
    verifyAdmin() {
        try {
            // JWT = header.payload.signature → vi vill åt payload
            const payloadPart = this.token.split(".")[1];
            const payloadJson = atob(payloadPart);
            const payload = JSON.parse(payloadJson);

            console.log("JWT payload:", payload);

            // Samlar ihop alla möjliga fält för roller
            let roles = [];

            if (payload.roles) roles = roles.concat(payload.roles);
            if (payload.role) roles = roles.concat(payload.role);
            if (payload.authorities) roles = roles.concat(payload.authorities);

            // Gör om till platt array med strängar
            roles = roles.flat().map(r => r.toString());
            console.log("Roller hittade:", roles);

            // Om användaren inte är admin → kasta ut
            if (!roles.includes("ROLE_ADMIN")) {
                alert("Du är inte admin.");
                window.location.href = "/index.html";
            }
        } catch (err) {
            console.error("Fel vid tolkning av token:", err);
            alert("Ogiltig token.");
            localStorage.removeItem("jwt");
            window.location.href = "/index.html";
        }
    }

    // ------------------------------------------------
    // Lyssnar på alla klick i dokumentet
    // (event delegation för knapparna i tabellen)
    // ------------------------------------------------
    addGlobalListeners() {
        document.addEventListener("click", (e) => {
            const deleteBtn = e.target.closest(".delete-btn");
            const enableBtn = e.target.closest(".enable-btn");
            const makeAdminBtn = e.target.closest(".make-admin-btn");
            const removeAdminBtn = e.target.closest(".remove-admin-btn");

            if (deleteBtn) {
                const id = deleteBtn.dataset.id;
                this.deleteUser(id);
                return;
            }

            if (enableBtn) {
                const id = enableBtn.dataset.id;
                this.enableUser(id);
                return;
            }

            if (makeAdminBtn) {
                const id = makeAdminBtn.dataset.id;
                this.makeAdmin(id);
                return;
            }

            if (removeAdminBtn) {
                const id = removeAdminBtn.dataset.id;
                this.removeAdmin(id);
                return;
            }
        });
    }

    // ------------------------------------------------
    // Hämtar alla användare och ritar ut tabellen
    // ------------------------------------------------
    async loadUsers() {
        try {
            const response = await fetch("/api/admin/users", {
                headers: {
                    Authorization: "Bearer " + this.token,
                },
            });

            if (!response.ok) {
                const errorText = await response.text();
                alert(errorText);
                return;
            }

            const users = await response.json();
            if (!users) return;

            // Töm tabellen innan vi lägger till nya rader
            this.tbody.innerHTML = "";

            users.forEach((user, index) => {
                const tr = document.createElement("tr");

                // Roller → badges
                const rolesHtml = (user.roles || [])
                    .map((role) => `<span class="badge">${role}</span>`)
                    .join(" ");

                // Enabled → badge med färg
                const enabledHtml = `
                    <span class="badge ${user.enabled ? "badge-enabled" : "badge-disabled"}">
                        ${user.enabled ? "Ja" : "Nej"}
                    </span>
                `;

                // Bestäm vilken admin-knapp som ska visas
                const adminButtonHtml = user.roles && user.roles.includes("ROLE_ADMIN")
                    ? `<button class="remove-admin-btn" data-id="${user.id}">Ta bort admin</button>`
                    : `<button class="make-admin-btn" data-id="${user.id}">Gör admin</button>`;

                // Bygger hela raden
                tr.innerHTML = `
                    <td>${index + 1}</td>
                    <td>${user.username}</td>
                    <td>${user.email}</td>
                    <td>${rolesHtml}</td>
                    <td>${enabledHtml}</td>
                    <td>
                        <button class="enable-btn" data-id="${user.id}">Aktivera</button>
                        <button class="delete-btn danger" data-id="${user.id}">Ta bort</button>
                        ${adminButtonHtml}
                    </td>
                `;

                this.tbody.appendChild(tr);
            });
        } catch (err) {
            console.error("Fel vid hämtning av användare:", err);
            alert("Ett fel uppstod när användarna skulle hämtas.");
        }
    }

    // ------------------------------------------------
    // Ta bort användare
    // ------------------------------------------------
    async deleteUser(id) {
        if (!confirm("Vill du verkligen ta bort användaren?")) return;

        try {
            const response = await fetch(`/api/admin/users/${id}`, {
                method: "DELETE",
                headers: {
                    Authorization: "Bearer " + this.token,
                },
            });

            if (response.ok) {
                this.loadUsers();
            } else {
                const errorText = await response.text();
                alert(errorText);
            }
        } catch (err) {
            console.error("Fel vid borttagning av användare:", err);
            alert("Ett fel uppstod när användaren skulle tas bort.");
        }
    }

    // ------------------------------------------------
    // Aktivera användare
    // ------------------------------------------------
    async enableUser(id) {
        try {
            const response = await fetch(`/api/admin/users/${id}/enable`, {
                method: "POST",
                headers: {
                    Authorization: "Bearer " + this.token,
                },
            });

            if (response.ok) {
                this.loadUsers();
            } else {
                const errorText = await response.text();
                alert(errorText);
            }
        } catch (err) {
            console.error("Fel vid aktivering av användare:", err);
            alert("Ett fel uppstod när användaren skulle aktiveras.");
        }
    }

    // ------------------------------------------------
    // Ge admin-roll
    // ------------------------------------------------
    async makeAdmin(id) {
        try {
            const response = await fetch(`/api/admin/users/${id}/make-admin`, {
                method: "POST",
                headers: {
                    Authorization: "Bearer " + this.token,
                },
            });

            if (response.ok) {
                this.loadUsers();
            } else {
                const errorText = await response.text();
                alert(errorText);
            }
        } catch (err) {
            console.error("Fel vid uppgradering till admin:", err);
            alert("Ett fel uppstod när rollen skulle ändras.");
        }
    }

    // ------------------------------------------------
    // Ta bort admin-roll
    // ------------------------------------------------
    async removeAdmin(id) {
        try {
            const response = await fetch(`/api/admin/users/${id}/remove-admin`, {
                method: "POST",
                headers: {
                    Authorization: "Bearer " + this.token,
                },
            });

            if (response.ok) {
                this.loadUsers();
            } else {
                const errorText = await response.text();
                alert(errorText);
            }
        } catch (err) {
            console.error("Fel vid borttagning av admin-roll:", err);
            alert("Ett fel uppstod när rollen skulle ändras.");
        }
    }
}

// ----------------------------------------------------
// När sidan laddats klart → skapa AdminPage
// ----------------------------------------------------
window.onload = () => {
    new AdminPage();
};
