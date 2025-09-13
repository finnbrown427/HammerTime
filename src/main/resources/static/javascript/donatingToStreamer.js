function validateDonationInput(amount, message, currentUserBalance, amountInput, amountErrorMessage, messageInput, messageInputMessage, profileLink) {
    let isErrored = false;

    amount = parseFloat(amount);
    if (isNaN(amount) || amount < 5 || amount > 1000 || !Number.isInteger(amount)) {
        isErrored = true;
        amountInput.classList.add('is-invalid');
        amountErrorMessage.textContent = "Please enter a whole number between $5 and $1000.";
    } else if (amount > currentUserBalance) {
        isErrored = true;
        amountInput.classList.add('is-invalid');
        amountErrorMessage.innerHTML = `Insufficient funds. Please top up your account. <a href="${profileLink}">Click here to top up</a>.`;
    } else {
        amountInput.classList.remove('is-invalid');
        amountErrorMessage.textContent = "";
    }

    if (countAdjustedLength(message) > 512) {
        isErrored = true;
        messageInput.classList.add('is-invalid');
        messageInputMessage.textContent = "Please enter a message up to 512 characters long.";
    } else {
        messageInput.classList.remove('is-invalid');
        messageInputMessage.textContent = "";
    }

    return isErrored
}

function countAdjustedLength(text) {
    // Replace each newline with two characters (e.g., two spaces or just 'xx')
    // to simulate counting each newline as two characters.
    let adjustedText = text.replace(/\r\n/g, 'xx').replace(/\n/g, 'xx');
    return adjustedText.length;
}

// Only export the function if being used by Jest.
if (typeof module !== 'undefined') {
    module.exports = { validateDonationInput };
}
