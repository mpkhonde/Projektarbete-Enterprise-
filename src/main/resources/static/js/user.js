// ----------------------------------------------------
// User-sida: profil + lösenord + todos
// ----------------------------------------------------
class UserPage {
    constructor() {
        // Läs in JWT-token från localStorage
        this.token = localStorage.getItem("jwt");

        // Om ingen token → skicka tillbaka till startsidan
        if (!this.token) {
            alert("Du är inte inloggad.");
            window.location.href = "/index.html";
            return;
        }

        this.cacheElements();
        this.addListeners();
        this.loadUserFromToken();
        this.loadProfile();
        this.loadTodos();
    }

    // ------------------------------------------------
    // Hämta viktiga element från DOM
    // ------------------------------------------------
    cacheElements() {
        // Övre del – användare + knappar
        this.usernameSpan = document.getElementById("token-username");
        this.logoutBtn    = document.getElementById("logout-btn");
        this.adminBtn     = document.getElementById("admin-button");

        // Profilsektion
        this.profileId        = document.getElementById("profile-id");
        this.profileUsername  = document.getElementById("profile-username");
        this.profileEmail     = document.getElementById("profile-email");
        this.profileRoles     = document.getElementById("profile-roles");
        this.profileEmailInput = document.getElementById("profile-email-input");
        this.updateEmailBtn   = document.getElementById("update-email-btn");

        // Lösenordsbyte
        this.currentPassword   = document.getElementById("current-password");
        this.newPassword       = document.getElementById("new-password");
        this.changePasswordBtn = document.getElementById("change-password-btn");

        // Todos
        this.todoTitle     = document.getElementById("todo-title");
        this.todoDesc      = document.getElementById("todo-desc");
        this.createTodoBtn = document.getElementById("create-todo-btn");
        this.todosList     = document.getElementById("todos");
    }

    // ------------------------------------------------
    // Koppla alla event-lyssnare
    // ------------------------------------------------
    addListeners() {
        if (this.logoutBtn) {
            this.logoutBtn.addEventListener("click", () => this.logout());
        }

        if (this.adminBtn) {
            this.adminBtn.addEventListener("click", () => this.goToAdmin());
        }

        if (this.updateEmailBtn) {
            this.updateEmailBtn.addEventListener("click", () => this.updateProfile());
        }

        if (this.changePasswordBtn) {
            this.changePasswordBtn.addEventListener("click", () => this.changePassword());
        }

        if (this.createTodoBtn) {
            this.createTodoBtn.addEventListener("click", () => this.createTodo());
        }
    }

    // ------------------------------------------------
    // Läs info från JWT-token (namn + roller)
    // ------------------------------------------------
    loadUserFromToken() {
        try {
            const payloadPart = this.token.split(".")[1];
            const payloadJson = atob(payloadPart);
            const payload     = JSON.parse(payloadJson);

            // Användarnamn från token
            if (this.usernameSpan) {
                this.usernameSpan.textContent = payload.sub || "(okänt)";
            }

            // Plocka roller från token
            let roles = payload.roles || payload.authorities || payload.role || [];
            if (!Array.isArray(roles)) {
                roles = [roles];
            }

            // Lägg till roller som ev. sparats separat
            const storedRoles = JSON.parse(localStorage.getItem("roles") || "[]");
            if (Array.isArray(storedRoles)) {
                roles = roles.concat(storedRoles);
            }

            const isAdmin = roles.includes("ROLE_ADMIN");

            // Visa admin-knappen bara om användaren är admin
            if (this.adminBtn) {
                this.adminBtn.style.display = isAdmin ? "inline-block" : "none";
            }
        } catch (err) {
            console.error("Kunde inte läsa token:", err);
        }
    }

    // ------------------------------------------------
    // Logga ut användaren
    // ------------------------------------------------
    logout() {
        localStorage.removeItem("jwt");
        localStorage.removeItem("roles");
        window.location.href = "/index.html";
    }

    // ------------------------------------------------
    // Gå till admin-sidan
    // ------------------------------------------------
    goToAdmin() {
        window.location.href = "/admin.html";
    }

    // ------------------------------------------------
    // Ladda profil från API
    // ------------------------------------------------
    async loadProfile() {
        try {
            const response = await fetch("/api/user/me", {
                headers: {
                    Authorization: "Bearer " + this.token
                }
            });

            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText || "Kunde inte ladda profil.");
            }

            const profile = await response.json();

            if (this.profileId)       this.profileId.textContent = profile.id;
            if (this.profileUsername) this.profileUsername.textContent = profile.username;
            if (this.profileEmail)    this.profileEmail.textContent = profile.email;
            if (this.profileRoles)    this.profileRoles.textContent = (profile.roles || []).join(", ");
            if (this.profileEmailInput) this.profileEmailInput.value = profile.email;
        } catch (err) {
            console.error("Fel vid laddning av profil:", err);
            alert("Kunde inte ladda profil");
        }
    }

    // ------------------------------------------------
    // Uppdatera e-postadress
    // ------------------------------------------------
    async updateProfile() {
        const newEmail = this.profileEmailInput?.value;

        try {
            const response = await fetch("/api/user/me", {
                method: "PUT",
                headers: {
                    Authorization: "Bearer " + this.token,
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ email: newEmail })
            });

            const text = await response.text();
            if (!response.ok) {
                throw new Error(text || "Kunde inte uppdatera e-post.");
            }

            alert("E-post uppdaterad!");
            this.loadProfile();
        } catch (err) {
            console.error("Fel vid uppdatering av profil:", err);
            alert(err.message);
        }
    }

    // ------------------------------------------------
    // Byt lösenord
    // ------------------------------------------------
    async changePassword() {
        const currentPassword = this.currentPassword?.value;
        const newPassword     = this.newPassword?.value;

        try {
            const response = await fetch("/api/user/me/password", {
                method: "PUT",
                headers: {
                    Authorization: "Bearer " + this.token,
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    currentPassword,
                    newPassword
                })
            });

            const text = await response.text();
            if (!response.ok) {
                throw new Error(text || "Kunde inte ändra lösenord.");
            }

            alert("Lösenordet är ändrat!");

            if (this.currentPassword) this.currentPassword.value = "";
            if (this.newPassword)     this.newPassword.value = "";
        } catch (err) {
            console.error("Fel vid lösenordsbyte:", err);
            alert(err.message);
        }
    }

    // ------------------------------------------------
    // Ladda todos från API
    // ------------------------------------------------
    async loadTodos() {
        try {
            const response = await fetch("/api/todos", {
                headers: {
                    Authorization: "Bearer " + this.token
                }
            });

            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText || "Kunde inte ladda todos.");
            }

            const list = await response.json();

            if (!this.todosList) return;
            this.todosList.innerHTML = "";

            list.forEach(todo => this.renderTodo(todo));
        } catch (err) {
            console.error("Fel vid laddning av todos:", err);
            alert("Kunde inte ladda todos");
        }
    }

    // ------------------------------------------------
    // Bygg upp en todo-rad i listan
    // ------------------------------------------------
    renderTodo(todo) {
        if (!this.todosList) return;

        const li = document.createElement("li");
        li.className = "todo-item";

        const checkbox = document.createElement("input");
        checkbox.type = "checkbox";
        checkbox.checked = todo.done;
        checkbox.addEventListener("change", () => this.toggleTodo(todo.id));

        const text = document.createElement("span");
        text.textContent = `${todo.title} - ${todo.description}`;

        const delBtn = document.createElement("button");
        delBtn.textContent = "Ta bort";
        delBtn.className = "danger";
        delBtn.addEventListener("click", () => this.deleteTodo(todo.id));

        li.appendChild(checkbox);
        li.appendChild(text);
        li.appendChild(delBtn);

        this.todosList.appendChild(li);
    }

    // ------------------------------------------------
    // Skapa ny todo
    // ------------------------------------------------
    async createTodo() {
        const title = this.todoTitle?.value;
        const description = this.todoDesc?.value;

        try {
            const response = await fetch("/api/todos", {
                method: "POST",
                headers: {
                    Authorization: "Bearer " + this.token,
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ title, description })
            });

            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText || "Kunde inte skapa todo.");
            }

            if (this.todoTitle) this.todoTitle.value = "";
            if (this.todoDesc)  this.todoDesc.value = "";

            this.loadTodos();
        } catch (err) {
            console.error("Fel vid skapande av todo:", err);
            alert(err.message);
        }
    }

    // ------------------------------------------------
    // Växla todo (klar / inte klar)
    // ------------------------------------------------
    async toggleTodo(id) {
        try {
            const response = await fetch(`/api/todos/${id}/toggle`, {
                method: "PUT",
                headers: {
                    Authorization: "Bearer " + this.token
                }
            });

            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText || "Kunde inte uppdatera todo.");
            }

            this.loadTodos();
        } catch (err) {
            console.error("Fel vid toggle av todo:", err);
            alert(err.message);
        }
    }

    // ------------------------------------------------
    // Ta bort todo
    // ------------------------------------------------
    async deleteTodo(id) {
        try {
            const response = await fetch(`/api/todos/${id}`, {
                method: "DELETE",
                headers: {
                    Authorization: "Bearer " + this.token
                }
            });

            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText || "Kunde inte radera todo.");
            }

            this.loadTodos();
        } catch (err) {
            console.error("Fel vid radering av todo:", err);
            alert(err.message);
        }
    }
}

// ----------------------------------------------------
// Starta sidan när allt är laddat
// ----------------------------------------------------
window.onload = () => {
    new UserPage();
};
