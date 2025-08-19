function initializeTopUpForm(stripePublishableKey, contextPath, csrfToken, csrfHeader) {
    const stripe = Stripe(stripePublishableKey);
    const elements = stripe.elements();
    const style = { base: { fontSize: '16px', color: '#32325d' }, invalid: { color: '#dc3545' } };

    // Create Stripe elements
    const cardNumber = elements.create('cardNumber', { style });
    const cardExpiry = elements.create('cardExpiry', { style });
    const cardCvc = elements.create('cardCvc', { style });

    cardNumber.mount('#card-number');
    cardExpiry.mount('#card-expiry-date');
    cardCvc.mount('#card-cvc');

    const form = document.getElementById('payment-form');
    const nameEl = document.getElementById('card-holder-name');
    const amountEl = document.getElementById('top-up-amount');
    const submitBtn = document.getElementById('submit-button');
    const confirmBtn = document.getElementById('confirm-pay-btn');

    const errName = document.getElementById('card-name-error');
    const errNum = document.getElementById('card-number-error');
    const errExp = document.getElementById('card-expiry-error');
    const errCvc = document.getElementById('card-cvc-error');

    const cardNumberDiv = document.getElementById('card-number');
    const cardExpiryDiv = document.getElementById('card-expiry-date');
    const cardholderNameDiv = document.getElementById('card-holder-name');
    const cardCvcDiv = document.getElementById('card-cvc');

    const NAME_REGEX = /^[\p{L}\p{So}\s'-]*$/u;

    amountEl.addEventListener('input', validateAmount);
    amountEl.addEventListener('blur', validateAmount);
    nameEl.addEventListener('input', validateName);
    cardNumber.on('change', mapCardNumberError);
    cardExpiry.on('change', mapExpiryError);
    cardCvc.on('change', mapCvcError);
    form.addEventListener('submit', handleFormSubmit);
    confirmBtn.addEventListener('click', handlePaymentConfirmation);

    function setError(el, msg) {
        el.textContent = msg || '';
    }

    function clearAllErrors() {
        setError(errName, '');
        setError(errNum, '');
        setError(errExp, '');
        setError(errCvc, '');
    }

    function getAmountErrorEl() {
        let err = amountEl.nextElementSibling;
        if (!err || !err.classList.contains('invalid-feedback')) {
            err = document.createElement('div');
            err.className = 'invalid-feedback';
            amountEl.parentElement.appendChild(err);
        }
        return err;
    }

    function validateAmount() {
        const val = amountEl.value.trim();
        const num = Number(val);
        const err = getAmountErrorEl();

        const valid = Number.isInteger(num) && num >= 5 && num <= 1000;

        if (!valid) {
            amountEl.classList.add('is-invalid');
            err.textContent = 'Please enter a whole number between $5 and $1000.';
            return false;
        }

        amountEl.classList.remove('is-invalid');
        err.textContent = '';
        return true;
    }

    function validateName() {
        const v = nameEl.value.trim();
        if (v.length > 128) {
            setError(errName, 'Name must be 128 characters or less');
            cardholderNameDiv.classList.add('is-invalid');
            return false;
        }
        if (v.length === 0 || !NAME_REGEX.test(v)) {
            setError(errName, 'Please enter a valid name using letters, spaces, hyphens, or apostrophes');
            cardholderNameDiv.classList.add('is-invalid');
            return false;
        }
        cardholderNameDiv.classList.remove('is-invalid');
        setError(errName, '');
        return true;
    }

    function mapCardNumberError(evt) {
        if (evt.error || evt.empty || evt.complete === false) {
            setError(errNum, 'Please enter a valid card number between 13 and 19 digits');
            cardNumberDiv.classList.add('is-invalid');
            return false;
        }
        cardNumberDiv.classList.remove('is-invalid');
        setError(errNum, '');
        return true;
    }

    function mapExpiryError(evt) {
        if (evt.error || evt.empty || evt.complete === false) {
            setError(errExp, 'Please enter a valid expiry date in MM/YY format and ensure it is not expired');
            cardExpiryDiv.classList.add('is-invalid');
            return false;
        }
        cardExpiryDiv.classList.remove('is-invalid');
        setError(errExp, '');
        return true;
    }

    function mapCvcError(evt) {
        if (evt.error || evt.empty || evt.complete === false) {
            setError(errCvc, 'Please enter a valid CVC/CVV (3 or 4 digits).');
            cardCvcDiv.classList.add('is-invalid');
            return false;
        }
        cardCvcDiv.classList.remove('is-invalid');
        setError(errCvc, '');
        return true;
    }

    function handleFormSubmit(e) {
        e.preventDefault();

        const nameOK = validateName();
        const amountOK = validateAmount();

        let numOK = errNum.textContent === '' && (cardNumber._complete === true);
        if (!numOK) {
            setError(errNum, 'Please enter a valid card number between 13 and 19 digits');
            cardNumberDiv.classList.add('is-invalid');
        } else {
            cardNumberDiv.classList.remove('is-invalid');
        }

        let expOK = errExp.textContent === '' && (cardExpiry._complete === true);
        if (!expOK) {
            setError(errExp, 'Please enter a valid expiry date in MM/YY format and ensure it is not expired');
            cardExpiryDiv.classList.add('is-invalid');
        } else {
            cardExpiryDiv.classList.remove('is-invalid');
        }

        let cvcOK = errCvc.textContent === '' && (cardCvc._complete === true);
        if (!cvcOK) {
            setError(errCvc, 'Please enter a valid CVC/CVV (3 or 4 digits).');
            cardCvcDiv.classList.add('is-invalid');
        } else {
            cardCvcDiv.classList.remove('is-invalid');
        }

        if (!(nameOK && amountOK && numOK && expOK && cvcOK)) {
            return;
        }

        const amount = amountEl.value.trim();
        document.getElementById('confirm-amount').textContent = `$${amount}`;

        const masked = (cardNumber && cardNumber._value)
            ? ('**** **** **** ' + String(cardNumber._value).slice(-4))
            : '**** **** **** ****';
        document.getElementById('confirm-card-number').textContent = masked;
        document.getElementById('confirm-card-name').textContent = nameEl.value || '—';

        const span = document.getElementById("confirm-card-name");
        if (span.textContent.length > 32) {
            span.textContent = span.textContent.substring(0, 32) + "…";
        }

        const confirmationModal = new bootstrap.Modal(document.getElementById('top-up-confirmation-modal'));
        confirmationModal.show();
    }

    async function handlePaymentConfirmation() {
        confirmBtn.disabled = true;
        const overlay = document.getElementById('loading-overlay');

        try {
            if (!(validateName() && cardNumber._complete && cardExpiry._complete && cardCvc._complete)) {
                return;
            }

            // Close modal
            const modalEl = document.getElementById('top-up-confirmation-modal');
            const modalInstance = bootstrap.Modal.getInstance(modalEl);
            if (modalInstance) {
                modalInstance.hide();
            }

            // Show loading overlay
            overlay.classList.remove('d-none');

            const amount = parseFloat(amountEl.value) * 100;
            const response = await fetch(`${contextPath}api/payment/create-payment-intent?amount=${amount}`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', [csrfHeader]: csrfToken }
            });
            const { clientSecret } = await response.json();

            const { error: pmError, paymentMethod } = await stripe.createPaymentMethod({
                type: 'card',
                card: cardNumber,
                billing_details: { name: nameEl.value }
            });
            if (pmError) {
                return;
            }

            const { error: confirmError, paymentIntent } = await stripe.confirmCardPayment(clientSecret, {
                payment_method: paymentMethod.id
            });

            if (confirmError) {
                const code = confirmError.code || '';
                if (code.includes('cvc')) {
                    cardCvcDiv.classList.add('is-invalid');
                    setError(errCvc, 'Please enter a valid CVC/CVV (3 or 4 digits).');
                } else if (code.includes('expiry')) {
                    cardExpiryDiv.classList.add('is-invalid');
                    setError(errExp, 'Please enter a valid expiry date in MM/YY format and ensure it is not expired');
                } else {
                    cardNumberDiv.classList.add('is-invalid');
                    setError(errNum, 'Please enter a valid card number between 13 and 19 digits');
                }
                return;
            }

            if (paymentIntent && paymentIntent.status === 'succeeded') {
                form.classList.add('d-none');
                bootstrap.Modal.getInstance(document.getElementById('top-up-confirmation-modal')).hide();
                alert('Payment succeeded!');
                try {
                    const res = await fetch(`${contextPath}updateWalletBalance?amount=${amount}`, {
                        method: 'POST',
                        headers: {[csrfHeader]: csrfToken}
                    });
                    if (!res.ok) {
                        console.error('Wallet update failed', res.status);
                    }
                } finally {
                    window.location.href = contextPath + 'profile';
                }
            }
        } finally {
            overlay.classList.add('d-none');
            confirmBtn.disabled = false;
        }
    }

    return {
        validateAmount,
        validateName,
        mapCardNumberError,
        mapExpiryError,
        mapCvcError
    };
}

if (typeof module !== 'undefined') {
    module.exports = {
        initializeTopUpForm
    };
}