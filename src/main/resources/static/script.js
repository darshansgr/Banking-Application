const { createApp } = Vue;

createApp({
    data() {
        return {
            currentLanguage: localStorage.getItem("language") || "en",
            translations: {},

            currentSection: "login",
            activePanel: "",

            accountNumber: "",
            balance: 0,
            transactions: [],

            loginForm: {
                email: "",
                password: ""
            },

            registerForm: {
                name: "",
                phone: "",
                email: "",
                address: "",
                password: ""
            },

            depositAmount: "",
            withdrawAmount: "",

            loading: false,

            modal: {
                visible: false,
                title: "",
                message: ""
            }
        };
    },

    computed: {
        formattedBalance() {
            return Number(this.balance).toFixed(2);
        }
    },

    methods: {
        // Translation helper
        t(key) {
            return this.translations[key] || key;
        },

        // Load translations from Spring Boot
        async loadTranslations(language) {
            const response = await fetch(
                "/account/translations?lang=" +
                encodeURIComponent(language)
            );

            if (!response.ok) {
                throw new Error("Failed to load translations");
            }

            this.translations = await response.json();
        },

        // Change language
        async changeLanguage(language) {
            try {
                await this.loadTranslations(language);

                this.currentLanguage = language;

                localStorage.setItem("language", language);

                if (this.activePanel === "transactions") {
                    await this.showTransactions();
                }
            } catch (error) {
                console.error("Language change error:", error);

                this.showModal(
                    this.t("errorTitle"),
                    this.t("errorTitle")
                );
            }
        },

        // Display registration section
        showRegister() {
            this.currentSection = "register";
        },

        // Display login section
        showLogin() {
            this.currentSection = "login";
        },

        // Display modal
        showModal(title, message) {
            this.modal.title = title;
            this.modal.message = message;
            this.modal.visible = true;
        },

        // Close modal
        closeMessageModal() {
            this.modal.visible = false;
        },

        // Register account
        async register() {
            const data = {
                name: this.registerForm.name,
                phone: this.registerForm.phone,
                email: this.registerForm.email,
                address: this.registerForm.address,
                password: this.registerForm.password
            };

            if (
                !data.name ||
                !data.phone ||
                !data.email ||
                !data.address ||
                !data.password
            ) {
                this.showModal(
                    this.t("invalidRegistrationTitle"),
                    this.t("allFieldsRequired")
                );
                return;
            }

            if (!/^\d{10}$/.test(data.phone)) {
                this.showModal(
                    this.t("invalidPhoneTitle"),
                    this.t("invalidPhoneMessage")
                );
                return;
            }

            this.loading = true;

            try {
                const response = await fetch("/account/register", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify(data)
                });

                const message = await response.text();

                if (!response.ok) {
                    this.showModal(
                        this.t("registrationFailedTitle"),
                        message
                    );
                    return;
                }

                if (
                    message === "Account created successfully" ||
                    message === "ಖಾತೆ ಯಶಸ್ವಿಯಾಗಿ ರಚಿಸಲಾಗಿದೆ"
                ) {
                    this.showModal(
                        this.t("accountCreatedTitle"),
                        this.t("accountCreatedMessage")
                    );

                    this.registerForm = {
                        name: "",
                        phone: "",
                        email: "",
                        address: "",
                        password: ""
                    };
                } else {
                    this.showModal(
                        this.t("registrationFailedTitle"),
                        message
                    );
                }
            } catch (error) {
                console.error("Registration error:", error);

                this.showModal(
                    this.t("errorTitle"),
                    this.t("registrationFailedTitle")
                );
            } finally {
                this.loading = false;
            }
        },

        // Login
        async login() {
            const email = this.loginForm.email;
            const password = this.loginForm.password;

            if (!email && !password) {
                this.showModal(
                    this.t("loginRequiredTitle"),
                    this.t("emailPasswordRequired")
                );
                return;
            }

            if (!email) {
                this.showModal(
                    this.t("loginRequiredTitle"),
                    this.t("emailRequired")
                );
                return;
            }

            if (!password) {
                this.showModal(
                    this.t("loginRequiredTitle"),
                    this.t("passwordRequired")
                );
                return;
            }

            this.loading = true;

            try {
                const response = await fetch("/account/login", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        email: email,
                        password: password
                    })
                });

                const message = await response.text();

                if (
                    response.ok &&
                    (
                        message.startsWith("Login successful") ||
                        message.startsWith("ಲಾಗಿನ್ ಯಶಸ್ವಿಯಾಗಿದೆ")
                    )
                ) {
                    this.accountNumber = message.split(":")[1]?.trim() || "";

                    this.currentSection = "banking";
                    this.activePanel = "";

                    this.loginForm.password = "";
                } else {
                    this.showModal(
                        this.t("loginFailedTitle"),
                        message
                    );
                }
            } catch (error) {
                console.error("Login error:", error);

                this.showModal(
                    this.t("errorTitle"),
                    this.t("loginFailedTitle")
                );
            } finally {
                this.loading = false;
            }
        },

        // Show deposit panel
        showDeposit() {
            this.activePanel = "deposit";
        },

        // Deposit money
        async deposit() {
            const amount = Number(this.depositAmount);

            if (
                this.depositAmount === "" ||
                !Number.isFinite(amount) ||
                amount <= 0
            ) {
                this.showModal(
                    this.t("invalidAmountTitle"),
                    this.t("amountGreaterThanZero")
                );
                return;
            }

            this.loading = true;

            try {
                const response = await fetch("/account/deposit", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        amount: amount
                    })
                });

                const message = await response.text();

                if (
                    response.ok &&
                    (
                        message === "Money deposited successfully" ||
                        message === "ಹಣವನ್ನು ಯಶಸ್ವಿಯಾಗಿ ಠೇವಣಿ ಮಾಡಲಾಗಿದೆ"
                    )
                ) {
                    this.showModal(
                        this.t("depositTitleModal"),
                        this.t("depositSuccess")
                    );

                    this.depositAmount = "";

                    await this.checkBalance();
                    this.activePanel = "deposit";
                } else {
                    this.showModal(
                        this.t("depositTitleModal"),
                        message
                    );
                }
            } catch (error) {
                console.error("Deposit error:", error);

                this.showModal(
                    this.t("errorTitle"),
                    this.t("invalidAmountTitle")
                );
            } finally {
                this.loading = false;
            }
        },

        // Check balance
        async checkBalance() {
            try {
                const response = await fetch("/account/balance");

                if (!response.ok) {
                    throw new Error(
                        "Failed to fetch balance: " + response.status
                    );
                }

                const result = (await response.text()).trim();

                if (result === "Please login first") {
                    this.showModal(
                        this.t("loginRequiredTitle"),
                        this.t("loginRequiredTitle")
                    );
                    return;
                }

                const value = Number(result);

                if (!Number.isFinite(value)) {
                    throw new Error("Invalid balance response");
                }

                this.balance = value;
                this.activePanel = "balance";
            } catch (error) {
                console.error("Balance error:", error);

                this.showModal(
                    this.t("errorTitle"),
                    this.t("errorTitle")
                );
            }
        },

        // Show withdrawal panel
        showWithdraw() {
            this.activePanel = "withdraw";
        },

        // Withdraw money
        async withdraw() {
            const amount = Number(this.withdrawAmount);

            if (
                this.withdrawAmount === "" ||
                !Number.isFinite(amount) ||
                amount <= 0
            ) {
                this.showModal(
                    this.t("invalidAmountTitle"),
                    this.t("amountGreaterThanZero")
                );
                return;
            }

            this.loading = true;

            try {
                const response = await fetch("/account/withdraw", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        amount: amount
                    })
                });

                const message = await response.text();

                if (
                    response.ok &&
                    (
                        message === "Money withdrawn successfully" ||
                        message === "ಹಣವನ್ನು ಯಶಸ್ವಿಯಾಗಿ ಹಿಂಪಡೆಯಲಾಗಿದೆ"
                    )
                ) {
                    this.showModal(
                        this.t("withdrawTitleModal"),
                        this.t("withdrawSuccess")
                    );

                    this.withdrawAmount = "";

                    await this.checkBalance();
                    this.activePanel = "withdraw";
                } else if (
                    message === "Insufficient balance" ||
                    message === "ಸಾಕಷ್ಟು ಬ್ಯಾಲೆನ್ಸ್ ಇಲ್ಲ"
                ) {
                    this.showModal(
                        this.t("withdrawTitleModal"),
                        this.t("insufficientBalance")
                    );
                } else {
                    this.showModal(
                        this.t("withdrawTitleModal"),
                        message
                    );
                }
            } catch (error) {
                console.error("Withdrawal error:", error);

                this.showModal(
                    this.t("errorTitle"),
                    this.t("withdrawTitleModal")
                );
            } finally {
                this.loading = false;
            }
        },

        // Show transaction history
        async showTransactions() {
            this.activePanel = "transactions";

            try {
                const response = await fetch("/account/transactions");

                if (!response.ok) {
                    throw new Error(
                        "Failed to load transaction history"
                    );
                }

                const result = await response.json();

                if (!Array.isArray(result)) {
                    throw new Error("Invalid transaction response");
                }

                this.transactions = result;
            } catch (error) {
                console.error("Transaction history error:", error);

                this.showModal(
                    this.t("errorTitle"),
                    this.t("unableTransactionHistory")
                );
            }
        },

        // Translate transaction type
        translateTransactionType(type) {
            if (type === "DEPOSIT") {
                return this.t("depositType");
            }

            if (type === "WITHDRAW") {
                return this.t("withdrawType");
            }

            return type;
        },

        // Format amount
        formatAmount(amount) {
            const value = Number(amount);

            return Number.isFinite(value)
                ? value.toFixed(2)
                : "0.00";
        },

        // Format date
        formatDate(date) {
            return date
                ? date.replace("T", " ")
                : "N/A";
        },

        // Download Excel statement
        downloadExcel() {
            window.location.href =
                "/account/statement/excel?lang=" +
                encodeURIComponent(this.currentLanguage);
        },

        // Download PDF statement
        downloadPdf() {
            window.location.href =
                "/account/statement/pdf?lang=" +
                encodeURIComponent(this.currentLanguage);
        },

        // Logout
        async logout() {
            try {
                const response = await fetch("/account/logout", {
                    method: "POST"
                });

                if (!response.ok) {
                    throw new Error("Logout failed");
                }

                this.currentSection = "login";
                this.activePanel = "";

                this.accountNumber = "";
                this.balance = 0;
                this.transactions = [];

                this.loginForm = {
                    email: "",
                    password: ""
                };

                this.depositAmount = "";
                this.withdrawAmount = "";
            } catch (error) {
                console.error("Logout error:", error);

                this.showModal(
                    this.t("errorTitle"),
                    this.t("errorTitle")
                );
            }
        }
    },

    async mounted() {
        try {
            await this.loadTranslations(this.currentLanguage);
        } catch (error) {
            console.error("Failed to load translations:", error);
        }
    }
}).mount("#app");