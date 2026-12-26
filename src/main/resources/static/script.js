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

        t(key) {
            return this.translations[key] || key;
        },

        async loadTranslations(language) {

            const response = await fetch(
                "/account/translations?lang=" +
                encodeURIComponent(language)
            );

            if (!response.ok) {
                throw new Error(String(response.status));
            }

            this.translations = await response.json();
        },

        async changeLanguage(language) {

            try {
                await this.loadTranslations(language);

                this.currentLanguage = language;

                localStorage.setItem("language", language);

                if (this.activePanel === "transactions") {
                    await this.showTransactions();
                }

            } catch (error) {
                console.error(error);

                this.showModal(
                    this.t("errorTitle"),
                    this.t("errorTitle")
                );
            }
        },

        showRegister() {
            this.currentSection = "register";
        },

        showLogin() {
            this.currentSection = "login";
        },

        showModal(title, message) {
            this.modal.title = title;
            this.modal.message = message;
            this.modal.visible = true;
        },

        closeMessageModal() {
            this.modal.visible = false;
        },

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

                if (response.ok) {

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

                console.error(error);

                this.showModal(
                    this.t("errorTitle"),
                    this.t("registrationFailedTitle")
                );

            } finally {
                this.loading = false;
            }
        },

        async login() {

            const email = this.loginForm.email;
            const password = this.loginForm.password;

            if (!email || !password) {
                this.showModal(
                    this.t("loginRequiredTitle"),
                    this.t("emailPasswordRequired")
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

                if (response.ok) {

                    this.accountNumber =
                        message.split(":").pop()?.trim() || "";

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

                console.error(error);

                this.showModal(
                    this.t("errorTitle"),
                    this.t("loginFailedTitle")
                );

            } finally {
                this.loading = false;
            }
        },

        showDeposit() {
            this.activePanel = "deposit";
        },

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

                if (response.ok) {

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

                console.error(error);

                this.showModal(
                    this.t("errorTitle"),
                    this.t("invalidAmountTitle")
                );

            } finally {
                this.loading = false;
            }
        },

        async checkBalance() {

            try {

                const response = await fetch("/account/balance");

                if (response.status === 401) {

                    this.showModal(
                        this.t("loginRequiredTitle"),
                        this.t("loginRequiredTitle")
                    );

                    return;
                }

                if (!response.ok) {
                    throw new Error(String(response.status));
                }

                const result = (await response.text()).trim();

                const value = Number(result);

                if (!Number.isFinite(value)) {
                    throw new Error();
                }

                this.balance = value;
                this.activePanel = "balance";

            } catch (error) {

                console.error(error);

                this.showModal(
                    this.t("errorTitle"),
                    this.t("errorTitle")
                );
            }
        },

        showWithdraw() {
            this.activePanel = "withdraw";
        },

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

                if (response.status === 409) {

                    this.showModal(
                        this.t("withdrawTitleModal"),
                        this.t("insufficientBalance")
                    );

                } else if (response.ok) {

                    this.showModal(
                        this.t("withdrawTitleModal"),
                        this.t("withdrawSuccess")
                    );

                    this.withdrawAmount = "";

                    await this.checkBalance();

                    this.activePanel = "withdraw";

                } else {

                    this.showModal(
                        this.t("withdrawTitleModal"),
                        message
                    );
                }

            } catch (error) {

                console.error(error);

                this.showModal(
                    this.t("errorTitle"),
                    this.t("withdrawTitleModal")
                );

            } finally {
                this.loading = false;
            }
        },

        async showTransactions() {

            this.activePanel = "transactions";

            try {

                const response = await fetch("/account/transactions");

                if (!response.ok) {
                    throw new Error(String(response.status));
                }

                const result = await response.json();

                if (!Array.isArray(result)) {
                    throw new Error();
                }

                this.transactions = result;

            } catch (error) {

                console.error(error);

                this.showModal(
                    this.t("errorTitle"),
                    this.t("unableTransactionHistory")
                );
            }
        },

        translateTransactionType(type) {

            if (type === "DEPOSIT") {
                return this.t("depositType");
            }

            if (type === "WITHDRAW") {
                return this.t("withdrawType");
            }

            return type;
        },

        formatAmount(amount) {

            const value = Number(amount);

            return Number.isFinite(value)
                ? value.toFixed(2)
                : "";
        },

        formatDate(date) {

            return date
                ? date.replace("T", " ")
                : "";
        },

        downloadExcel() {

            window.location.href =
                "/account/statement/excel?lang=" +
                encodeURIComponent(this.currentLanguage);
        },

        downloadPdf() {

            window.location.href =
                "/account/statement/pdf?lang=" +
                encodeURIComponent(this.currentLanguage);
        },

        async logout() {

            try {

                const response = await fetch("/account/logout", {
                    method: "POST"
                });

                if (!response.ok) {
                    throw new Error(String(response.status));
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

                console.error(error);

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
            console.error(error);
        }
    }

}).mount("#app");