console.log("index.js laddades!");   // Ska synas i Console när sidan laddas

class IndexPage {
    constructor() {
        // Hämta knappar
        this.registerBtn = document.getElementById("register-btn");
        this.loginBtn = document.getElementById("login-btn");
        this.logoutBtn = document.getElementById("logout-btn");
        this.adminBtn = document.getElementById("admin-btn");

        this.addEventListeners();
        this.updateAdminButton();
    }

    // -------------------------
    // Event Listeners
    // -------------------------
    addEventListeners() {
        if (this.registerBtn) {
            this.registerBtn.addEventListener("click", () => this.registerUser());
        }
        if (this.loginBtn) {
            this.loginBtn.addEventListener("click", () => this.login());
        }
        if (this.logoutBtn) {
            this.logoutBtn.addEventListener("click", () => this.logout());
        }
        if (this.adminBtn) {
            this.adminBtn.addEventListener("click", () => this.goToAdmin());
        }
    }

    // -------------------------
    // Registrera användare
    // -------------------------
    registerUser() {
        const data = {
            username: document.getElementById("reg-username").value,
            email: document.getElementById("reg-email").value,
            password: document.getElementById("reg-password").value
        };

        fetch("/api/auth/register", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(data)
        })
            .then(res => res.ok ? res.text() : res.text().then(t => { throw new Error(t); }))
            .then(msg => alert(msg))
            .catch(err => alert(err.message));
    }

    // -------------------------
    // Logga in
    // -------------------------
    login() {
        const data = {
            username: document.getElementById("login-username").value,
            password: document.getElementById("login-password").value
        };

        fetch("/api/auth/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(data)
        })
            .then(res => res.ok ? res.json() : res.text().then(t => { throw new Error(t); }))
            .then(result => {
                localStorage.setItem("jwt", result.token);
                localStorage.setItem("roles", JSON.stringify(result.roles || []));

                this.updateAdminButton();

                window.location.href = "/user.html";
            })
            .catch(err => alert("Fel vid inloggning: " + err.message));
    }

    // -------------------------
    // Logga ut
    // -------------------------
    logout() {
        localStorage.removeItem("jwt");
        localStorage.removeItem("roles");
        if (this.adminBtn) this.adminBtn.style.display = "none";
        alert("Utloggad");
    }

    // -------------------------
    // Adminpanel
    // -------------------------
    goToAdmin() {
        window.location.href = "/admin.html";
    }

    // -------------------------
    // Visa admin-knappen om ROLE_ADMIN
    // -------------------------
    updateAdminButton() {
        const token = localStorage.getItem("jwt");
        const storedRoles = JSON.parse(localStorage.getItem("roles") || "[]");

        let roles = [];

        if (token) {
            try {
                const payload = JSON.parse(atob(token.split(".")[1]));
                let tokenRoles = payload.roles || payload.authorities || payload.role || [];
                if (!Array.isArray(tokenRoles)) tokenRoles = [tokenRoles];
                roles = roles.concat(tokenRoles);
            } catch (e) {
                console.warn("Kunde inte läsa token:", e);
            }
        }

        if (Array.isArray(storedRoles)) {
            roles = roles.concat(storedRoles);
        }

        const isAdmin = roles.includes("ROLE_ADMIN");
        if (this.adminBtn) {
            this.adminBtn.style.display = isAdmin ? "inline-block" : "none";
        }
    }
}

// Starta sidan när sidan är klar
window.addEventListener("load", () => {
    console.log("window load → skapar IndexPage");
    new IndexPage();
});
