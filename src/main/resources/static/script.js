console.log("SCRIPT.JS LOADED");
// Show Create Account page
function showRegister() {

    document.getElementById("loginSection").style.display = "none";
    document.getElementById("registerSection").style.display = "block";
}


// Show Login page
function showLogin() {

    document.getElementById("registerSection").style.display = "none";
    document.getElementById("loginSection").style.display = "block";
}


// Logout
function logout() {

    fetch("/logout", {
        method: "POST"
    })
    .then(response => response.text())
    .then(message => {

        document.getElementById("bankingSection").style.display = "none";
        document.getElementById("loginSection").style.display = "block";

        document.getElementById("loginForm").reset();

        document.getElementById("depositSection").style.display = "none";
        document.getElementById("balanceSection").style.display = "none";
        document.getElementById("withdrawSection").style.display = "none";
        document.getElementById("transactionSection").style.display = "none";

        document.getElementById("accountNumber").textContent = "";
        document.getElementById("transactionBody").innerHTML = "";
    });

}


// Show Modal
function showModal(title, message) {

    document.getElementById("modalTitle").textContent = title;
    document.getElementById("modalMessage").textContent = message;
    document.getElementById("messageModal").style.display = "flex";
}


// Close Modal
function closeMessageModal() {

    document.getElementById("messageModal").style.display = "none";
}


// Create Account
document.getElementById("registerForm").addEventListener("submit", function(event) {

    event.preventDefault();

    const accountName = document.getElementById("name").value.trim();
    const phone = document.getElementById("phone").value.trim();
    const email = document.getElementById("email").value.trim();
    const address = document.getElementById("address").value.trim();
    const password = document.getElementById("password").value.trim();


    // Validate required fields
    if (
        accountName === "" ||
        phone === "" ||
        email === "" ||
        address === "" ||
        password === ""
    ) {

        showModal(
            "Invalid Registration",
            "All fields are required."
        );

        return;
    }


    // Validate phone number
    if (!/^\d{10}$/.test(phone)) {

        showModal(
            "Invalid Phone Number",
            "Phone number must contain exactly 10 digits."
        );

        return;
    }


    const data = {
        name: accountName,
        phone: phone,
        email: email,
        address: address,
        password: password
    };


    fetch("/register", {

        method: "POST",

        headers: {
            "Content-Type": "application/json"
        },

        body: JSON.stringify(data)

    })
    .then(response => response.text())
    .then(message => {

        if (message === "Account created successfully") {

            showModal(
                "Account Created!",
                "Account created successfully. Please login."
            );

            document.getElementById("registerForm").reset();

        } else {

            showModal(
                "Registration Failed",
                message
            );
        }
    });

});


// Login
document.getElementById("loginForm").addEventListener("submit", function(event) {

    event.preventDefault();

    const email = document.getElementById("loginEmail").value.trim();
    const password = document.getElementById("loginPassword").value.trim();


    // Validate login fields
    if (email === "" && password === "") {

        showModal(
            "Login Required",
            "Email and Password are required."
        );

        return;
    }


    if (email === "") {

        showModal(
            "Login Required",
            "Email is required."
        );

        return;
    }


    if (password === "") {

        showModal(
            "Login Required",
            "Password is required."
        );

        return;
    }


    const data = {
        email: email,
        password: password
    };


    fetch("/login", {

        method: "POST",

        headers: {
            "Content-Type": "application/json"
        },

        body: JSON.stringify(data)

    })
    .then(response => response.text())
    .then(message => {

        if (message.startsWith("Login successful")) {

            const accountNumber = message.split(":")[1];

            document.getElementById("accountNumber").textContent =
                accountNumber;

            document.getElementById("loginSection").style.display = "none";
            document.getElementById("bankingSection").style.display = "block";

        } else {

            showModal(
                "Login Failed",
                message
            );
        }
    });

});


// Show Deposit section
function showDeposit() {

    document.getElementById("depositSection").style.display = "block";
    document.getElementById("balanceSection").style.display = "none";
    document.getElementById("withdrawSection").style.display = "none";
    document.getElementById("transactionSection").style.display = "none";
}


// Deposit Money
document.getElementById("depositForm").addEventListener("submit", function(event) {

    event.preventDefault();

    const amount = document.getElementById("depositAmount").value;


    // Validate amount
    if (amount === "" || parseFloat(amount) <= 0) {

        showModal(
            "Invalid Amount",
            "Amount must be greater than zero."
        );

        return;
    }


    const data = {
        amount: parseFloat(amount)
    };


    fetch("/deposit", {

        method: "POST",

        headers: {
            "Content-Type": "application/json"
        },

        body: JSON.stringify(data)

    })
    .then(response => response.text())
    .then(message => {

        showModal(
            "Deposit",
            message
        );


        if (message === "Money deposited successfully") {

            document.getElementById("depositForm").reset();
        }
    });

});


// Check Balance
function checkBalance() {

    document.getElementById("depositSection").style.display = "none";
    document.getElementById("withdrawSection").style.display = "none";
    document.getElementById("transactionSection").style.display = "none";


    fetch("/balance")

        .then(response => response.text())

        .then(balance => {

            if (balance === "Please login first") {

                showModal(
                    "Login Required",
                    balance
                );

                return;
            }


            document.getElementById("balanceAmount").textContent =
                parseFloat(balance).toFixed(2);

            document.getElementById("balanceSection").style.display = "block";
        });

}


// Show Withdraw section
function showWithdraw() {

    document.getElementById("withdrawSection").style.display = "block";
    document.getElementById("depositSection").style.display = "none";
    document.getElementById("balanceSection").style.display = "none";
    document.getElementById("transactionSection").style.display = "none";
}


// Withdraw Money
document.getElementById("withdrawForm").addEventListener("submit", function(event) {

    event.preventDefault();

    const amount = document.getElementById("withdrawAmount").value;


    // Validate amount
    if (amount === "" || parseFloat(amount) <= 0) {

        showModal(
            "Invalid Amount",
            "Amount must be greater than zero."
        );

        return;
    }


    const data = {
        amount: parseFloat(amount)
    };


    fetch("/withdraw", {

        method: "POST",

        headers: {
            "Content-Type": "application/json"
        },

        body: JSON.stringify(data)

    })
    .then(response => response.text())
    .then(message => {

        showModal(
            "Withdraw",
            message
        );


        if (message === "Money withdrawn successfully") {

            document.getElementById("withdrawForm").reset();
        }
    });

});


// Show Transaction History
function showTransactions() {
	console.log("showTransactions CALLED");
    document.getElementById("depositSection").style.display = "none";
    document.getElementById("balanceSection").style.display = "none";
    document.getElementById("withdrawSection").style.display = "none";


    fetch("/transactions")

        .then(response => {

            if (!response.ok) {
                throw new Error("Failed to load transaction history");
            }

            return response.json();
        })

        .then(transactions => {

            const transactionBody =
                document.getElementById("transactionBody");

            transactionBody.innerHTML = "";


            if (transactions.length === 0) {

                const row = document.createElement("tr");

                row.innerHTML = `
                    <td colspan="4">No transactions found</td>
                `;

                transactionBody.appendChild(row);

            } else {

                transactions.forEach(transaction => {

                    const row = document.createElement("tr");

					row.innerHTML = `
					    <td>${transaction.type}</td>
					    <td>₹ ${parseFloat(transaction.amount).toFixed(2)}</td>
					    <td>₹ ${parseFloat(transaction.balance).toFixed(2)}</td>
					    <td>${transaction.createdAt
					        ? transaction.createdAt.replace("T", " ")
					        : "N/A"}</td>
					`;
                    transactionBody.appendChild(row);
                });
            }


            document.getElementById("transactionSection").style.display =
                "block";
        })

        .catch(error => {

            console.error("Transaction history error:", error);

            showModal(
                "Error",
                "Unable to load transaction history."
            );
        });
}
document.getElementById("transactionButton").addEventListener("click", function () {

    console.log("TRANSACTION BUTTON CLICKED");

    showTransactions();

});


// Keyboard shortcut for closing modal
document.addEventListener("keydown", function(event) {

    const modal = document.getElementById("messageModal");


    if (
        modal.style.display === "flex" &&
        (event.key === "Enter" || event.key === "Escape")
    ) {

        closeMessageModal();
    }

});