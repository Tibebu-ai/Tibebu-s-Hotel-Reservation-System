// Enhanced client-side validation and utilities
document.addEventListener('DOMContentLoaded', function() {
    initializeFormValidation();
    initializeDateValidation();
    initializeRoomSelection();
    initializePasswordToggle();
    initializePaymentMethodToggle();
    initializeRegistrationForm();
    initializeAboutPage();
    initializeLoginForm();
});

// ===== GENERAL FORM VALIDATION =====
function initializeFormValidation() {
    const forms = document.querySelectorAll('form');
    forms.forEach(form => {
        form.addEventListener('submit', function(e) {
            if (!validateForm(this)) {
                e.preventDefault();
            }
        });
    });
}

function validateForm(form) {
    const requiredFields = form.querySelectorAll('[required]');
    let valid = true;
    
    requiredFields.forEach(field => {
        if (!field.value.trim()) {
            valid = false;
            field.style.borderColor = 'red';
            // Add error message
            let errorMsg = field.parentNode.querySelector('.field-error');
            if (!errorMsg) {
                errorMsg = document.createElement('div');
                errorMsg.className = 'field-error';
                errorMsg.style.color = 'red';
                errorMsg.style.fontSize = '12px';
                errorMsg.style.marginTop = '5px';
                field.parentNode.appendChild(errorMsg);
            }
            errorMsg.textContent = 'This field is required';
        } else {
            field.style.borderColor = '';
            const errorMsg = field.parentNode.querySelector('.field-error');
            if (errorMsg) {
                errorMsg.remove();
            }
        }
    });
    
    if (!valid) {
        alert('Please fill in all required fields.');
        return false;
    }
    
    return true;
}

// ===== DATE VALIDATION =====
function initializeDateValidation() {
    const checkInInput = document.getElementById('checkInDate');
    const checkOutInput = document.getElementById('checkOutDate');
    
    if (checkInInput && checkOutInput) {
        // Set minimum dates to today
        const today = new Date().toISOString().split('T')[0];
        checkInInput.min = today;
        checkOutInput.min = today;
        
        checkInInput.addEventListener('change', function() {
            checkOutInput.min = this.value;
            if (checkOutInput.value && checkOutInput.value < this.value) {
                checkOutInput.value = '';
            }
            calculateTotal();
        });
        
        checkOutInput.addEventListener('change', calculateTotal);
    }
}

// ===== ROOM SELECTION (RADIO BUTTONS) =====
function initializeRoomSelection() {
    const roomRadios = document.querySelectorAll('.room-radio');
    const checkInDate = document.getElementById('checkInDate');
    const checkOutDate = document.getElementById('checkOutDate');
    
    // Set minimum dates to today
    const today = new Date().toISOString().split('T')[0];
    if (checkInDate) checkInDate.min = today;
    if (checkOutDate) checkOutDate.min = today;
    
    // Room selection handler for radio buttons
    roomRadios.forEach(radio => {
        radio.addEventListener('change', function() {
            if (this.checked) {
                updateSelectedRoomPrice(this);
                calculateTotal();
            }
        });
    });
    
    // Initialize with first room selected if available
    if (roomRadios.length > 0 && !document.querySelector('.room-radio:checked')) {
        roomRadios[0].checked = true;
        updateSelectedRoomPrice(roomRadios[0]);
        calculateTotal();
    }
}

function updateSelectedRoomPrice(roomRadio) {
    const roomLabel = document.querySelector(`label[for="${roomRadio.id}"]`);
    if (roomLabel) {
        const priceElement = roomLabel.querySelector('.room-price');
        if (priceElement) {
            const priceText = priceElement.textContent;
            const price = parseFloat(priceText.replace('$', '').replace('/night', ''));
            if (document.getElementById('roomPrice')) {
                document.getElementById('roomPrice').textContent = price.toFixed(2);
            }
        }
    }
}

function calculateTotal() {
    const roomPriceElement = document.getElementById('roomPrice');
    const checkInDate = document.getElementById('checkInDate');
    const checkOutDate = document.getElementById('checkOutDate');
    
    if (!roomPriceElement || !checkInDate || !checkOutDate) return;
    
    const roomPrice = parseFloat(roomPriceElement.textContent) || 0;
    const checkIn = checkInDate.value;
    const checkOut = checkOutDate.value;
    
    if (checkIn && checkOut) {
        const start = new Date(checkIn);
        const end = new Date(checkOut);
        const timeDiff = end.getTime() - start.getTime();
        const nights = Math.ceil(timeDiff / (1000 * 3600 * 24));
        
        if (nights > 0) {
            if (document.getElementById('nightsCount')) {
                document.getElementById('nightsCount').textContent = nights;
            }
            if (document.getElementById('totalAmount')) {
                const totalAmount = roomPrice * nights;
                document.getElementById('totalAmount').textContent = totalAmount.toFixed(2);
            }
        } else {
            if (document.getElementById('nightsCount')) {
                document.getElementById('nightsCount').textContent = '0';
            }
            if (document.getElementById('totalAmount')) {
                document.getElementById('totalAmount').textContent = '0.00';
            }
        }
    } else {
        if (document.getElementById('nightsCount')) {
            document.getElementById('nightsCount').textContent = '0';
        }
        if (document.getElementById('totalAmount')) {
            document.getElementById('totalAmount').textContent = '0.00';
        }
    }
}

// ===== RESERVATION FORM VALIDATION =====
function validateReservationForm() {
    const roomSelected = document.querySelector('.room-radio:checked');
    const checkInDate = document.getElementById('checkInDate');
    const checkOutDate = document.getElementById('checkOutDate');
    const numberOfGuests = document.getElementById('numberOfGuests');
    
    if (!roomSelected) {
        alert('Please select a room for your reservation.');
        return false;
    }
    
    if (!checkInDate || !checkInDate.value) {
        alert('Please select check-in date.');
        return false;
    }
    
    if (!checkOutDate || !checkOutDate.value) {
        alert('Please select check-out date.');
        return false;
    }
    
    if (checkInDate.value >= checkOutDate.value) {
        alert('Check-out date must be after check-in date.');
        return false;
    }
    
    const start = new Date(checkInDate.value);
    const end = new Date(checkOutDate.value);
    const nights = Math.ceil((end - start) / (1000 * 3600 * 24));
    
    if (nights < 1) {
        alert('Minimum stay is 1 night.');
        return false;
    }
    
    // Check guest capacity
    if (roomSelected && numberOfGuests) {
        const roomLabel = document.querySelector(`label[for="${roomSelected.id}"]`);
        const capacityText = roomLabel.querySelector('.room-details p:first-child').textContent;
        const capacity = parseInt(capacityText.match(/\d+/)[0]);
        
        if (parseInt(numberOfGuests.value) > capacity) {
            alert(`This room can only accommodate ${capacity} guest${capacity > 1 ? 's' : ''}. Please select a different room or reduce the number of guests.`);
            return false;
        }
    }
    
    // Add loading state
    const submitBtn = document.querySelector('button[type="submit"]');
    if (submitBtn) {
        submitBtn.innerHTML = 'Processing...';
        submitBtn.disabled = true;
    }
    
    return true;
}

// ===== PASSWORD TOGGLE =====
function initializePasswordToggle() {
    const showPasswordCheckbox = document.getElementById('showPassword');
    const passwordInput = document.getElementById('password');
    
    if (showPasswordCheckbox && passwordInput) {
        showPasswordCheckbox.addEventListener('change', function() {
            passwordInput.type = this.checked ? 'text' : 'password';
        });
    }
}

function togglePassword() {
    const passwordInput = document.getElementById('password');
    const showPasswordCheckbox = document.getElementById('showPassword');
    
    if (passwordInput && showPasswordCheckbox) {
        passwordInput.type = showPasswordCheckbox.checked ? 'text' : 'password';
    }
}

// ===== PAYMENT METHOD TOGGLE =====
function initializePaymentMethodToggle() {
    const paymentMethodSelect = document.getElementById('paymentMethod');
    const cardDetailsDiv = document.getElementById('cardDetails');
    
    if (paymentMethodSelect && cardDetailsDiv) {
        paymentMethodSelect.addEventListener('change', function() {
            if (this.value === 'card') {
                cardDetailsDiv.style.display = 'block';
                // Make card fields required
                const cardNumber = document.getElementById('cardNumber');
                const expiryDate = document.getElementById('expiryDate');
                const cvv = document.getElementById('cvv');
                if (cardNumber) cardNumber.setAttribute('required', 'required');
                if (expiryDate) expiryDate.setAttribute('required', 'required');
                if (cvv) cvv.setAttribute('required', 'required');
            } else {
                cardDetailsDiv.style.display = 'none';
                // Remove required attribute
                const cardNumber = document.getElementById('cardNumber');
                const expiryDate = document.getElementById('expiryDate');
                const cvv = document.getElementById('cvv');
                if (cardNumber) cardNumber.removeAttribute('required');
                if (expiryDate) expiryDate.removeAttribute('required');
                if (cvv) cvv.removeAttribute('required');
            }
        });
        
        // Initialize visibility
        if (paymentMethodSelect.value === 'card') {
            cardDetailsDiv.style.display = 'block';
        }
    }
    
    // Auto-format card number
    const cardNumberInput = document.getElementById('cardNumber');
    if (cardNumberInput) {
        cardNumberInput.addEventListener('input', function(e) {
            let value = e.target.value.replace(/\s+/g, '').replace(/[^0-9]/gi, '');
            let matches = value.match(/\d{4,16}/g);
            let match = matches && matches[0] || '';
            let parts = [];
            
            for (let i = 0, len = match.length; i < len; i += 4) {
                parts.push(match.substring(i, i + 4));
            }
            
            if (parts.length) {
                e.target.value = parts.join(' ');
            } else {
                e.target.value = value;
            }
        });
    }
}

// ===== PAYMENT FORM VALIDATION =====
function validatePaymentForm() {
    const paymentMethod = document.getElementById('paymentMethod').value;
    const cardNumber = document.getElementById('cardNumber');
    const expiryDate = document.getElementById('expiryDate');
    const cvv = document.getElementById('cvv');
    
    if (paymentMethod === 'card') {
        if (!cardNumber || !cardNumber.value) {
            alert('Please enter card number.');
            return false;
        }
        
        if (!expiryDate || !expiryDate.value) {
            alert('Please enter expiry date.');
            return false;
        }
        
        if (!cvv || !cvv.value) {
            alert('Please enter CVV.');
            return false;
        }
        
        // Basic card number validation
        if (cardNumber.value.replace(/\s/g, '').length !== 16) {
            alert('Please enter a valid 16-digit card number.');
            return false;
        }
        
        // Basic expiry date validation
        if (!expiryDate.value.match(/^\d{2}\/\d{2}$/)) {
            alert('Please enter expiry date in MM/YY format.');
            return false;
        }
    }
    
    // Add loading state
    const submitBtn = document.querySelector('button[type="submit"]');
    if (submitBtn) {
        submitBtn.innerHTML = 'Processing Payment...';
        submitBtn.disabled = true;
    }
    
    return true;
}

// ===== REGISTRATION FORM =====
function initializeRegistrationForm() {
    const userTypeSelect = document.getElementById('userType');
    const hotelSelection = document.getElementById('hotelSelection');
    
    if (userTypeSelect && hotelSelection) {
        userTypeSelect.addEventListener('change', function() {
            if (this.value === 'hotel_manager' || this.value === 'receptionist') {
                hotelSelection.style.display = 'block';
                document.getElementById('hotelId').setAttribute('required', 'required');
            } else {
                hotelSelection.style.display = 'none';
                document.getElementById('hotelId').removeAttribute('required');
            }
        });
        
        // Initialize hotel selection visibility
        if (userTypeSelect.value === 'hotel_manager' || userTypeSelect.value === 'receptionist') {
            hotelSelection.style.display = 'block';
        }
    }
    
    // Real-time password strength indicator
    const passwordInput = document.getElementById('password');
    if (passwordInput) {
        const strengthIndicator = document.createElement('div');
        strengthIndicator.className = 'password-strength';
        passwordInput.parentNode.appendChild(strengthIndicator);
        
        passwordInput.addEventListener('input', function() {
            const strength = checkPasswordStrength(this.value);
            strengthIndicator.textContent = 'Strength: ' + strength;
            strengthIndicator.className = 'password-strength strength-' + strength;
        });
    }
}

function validateRegistrationForm() {
    const password = document.getElementById('password').value;
    const confirmPassword = document.getElementById('confirmPassword').value;
    const userType = document.getElementById('userType').value;
    const hotelId = document.getElementById('hotelId');
    
    // Password validation
    if (password.length < 6) {
        alert('Password must be at least 6 characters long.');
        return false;
    }
    
    if (password !== confirmPassword) {
        alert('Passwords do not match!');
        return false;
    }
    
    // Hotel selection validation for staff
    if ((userType === 'hotel_manager' || userType === 'receptionist') && 
        (!hotelId || !hotelId.value || hotelId.value === '')) {
        alert('Please select a hotel for' + userType + 'accounts.');
        return false;
    }
    
    return true;
}

function checkPasswordStrength(password) {
    const strongRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#\$%\^&\*])(?=.{8,})/;
    const mediumRegex = /^(((?=.*[a-z])(?=.*[A-Z]))|((?=.*[a-z])(?=.*[0-9]))|((?=.*[A-Z])(?=.*[0-9])))(?=.{6,})/;
    
    if (strongRegex.test(password)) {
        return 'strong';
    } else if (mediumRegex.test(password)) {
        return 'medium';
    } else {
        return 'weak';
    }
}

// ===== LOGIN FORM =====
function initializeLoginForm() {
    // Auto-focus username field on page load
    const usernameField = document.getElementById('username');
    if (usernameField && !usernameField.value) {
        usernameField.focus();
    }
    
    // Add input validation styling
    const inputs = document.querySelectorAll('input[required]');
    inputs.forEach(input => {
        input.addEventListener('blur', function() {
            if (this.value.trim() === '') {
                this.style.borderColor = '#e74c3c';
            } else {
                this.style.borderColor = '#27ae60';
            }
        });
        
        input.addEventListener('input', function() {
            this.style.borderColor = '#3498db';
        });
    });
}

function validateLoginForm() {
    const username = document.getElementById('username').value.trim();
    const password = document.getElementById('password').value.trim();
    
    if (!username) {
        alert('Please enter your username.');
        document.getElementById('username').focus();
        return false;
    }
    
    if (!password) {
        alert('Please enter your password.');
        document.getElementById('password').focus();
        return false;
    }
    
    if (password.length < 6) {
        alert('Password must be at least 6 characters long.');
        document.getElementById('password').focus();
        return false;
    }
    
    // Show loading state
    const submitBtn = document.querySelector('.login-btn');
    if (submitBtn) {
        const btnText = submitBtn.querySelector('.btn-text');
        const btnLoading = submitBtn.querySelector('.btn-loading');
        
        if (btnText && btnLoading) {
            btnText.style.display = 'none';
            btnLoading.style.display = 'inline';
        }
        submitBtn.disabled = true;
    }
    
    return true;
}

// ===== ABOUT PAGE =====
function initializeAboutPage() {
    // Only run on about page
    if (!window.location.pathname.includes('about')) return;
    
    // Smooth scrolling for anchor links
    const anchorLinks = document.querySelectorAll('a[href^="#"]');
    anchorLinks.forEach(link => {
        link.addEventListener('click', function(e) {
            e.preventDefault();
            const targetId = this.getAttribute('href').substring(1);
            const targetElement = document.getElementById(targetId);
            if (targetElement) {
                targetElement.scrollIntoView({
                    behavior: 'smooth',
                    block: 'start'
                });
            }
        });
    });
    
    // Add intersection observer for fade-in animations
    const observerOptions = {
        threshold: 0.1,
        rootMargin: '0px 0px -50px 0px'
    };
    
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.style.opacity = '1';
                entry.target.style.transform = 'translateY(0)';
            }
        });
    }, observerOptions);
    
    // Observe all feature cards and sections
    const animatedElements = document.querySelectorAll('.feature-card, .about-section, .team-card, .contact-item');
    animatedElements.forEach(el => {
        el.style.opacity = '0';
        el.style.transform = 'translateY(20px)';
        el.style.transition = 'opacity 0.6s ease, transform 0.6s ease';
        observer.observe(el);
    });
    
    // Add click animation to buttons
    const buttons = document.querySelectorAll('.btn');
    buttons.forEach(button => {
        button.addEventListener('click', function(e) {
            this.style.transform = 'scale(0.95)';
            setTimeout(() => {
                this.style.transform = 'scale(1)';
            }, 150);
        });
    });
}

// Handle browser back button after login
window.addEventListener('pageshow', function(event) {
    if (event.persisted) {
        window.location.reload();
    }
});

// Food order calculations (if needed)
function initializeFoodOrderCalculations() {
    const checkboxes = document.querySelectorAll('input[type="checkbox"][name="items"]');
    const quantityInputs = document.querySelectorAll('input[type="number"][name^="quantity_"]');
    
    function calculateTotal() {
        let total = 0;
        
        checkboxes.forEach(checkbox => {
            if (checkbox.checked) {
                const itemValue = checkbox.value;
                const parts = itemValue.split(':');
                if (parts.length === 2) {
                    const itemName = parts[0];
                    const itemPrice = parseFloat(parts[1]);
                    const quantityInput = document.querySelector(`input[name="quantity_${itemName.toLowerCase().replace(' ', '')}"]`);
                    
                    if (quantityInput && quantityInput.value > 0) {
                        total += itemPrice * parseInt(quantityInput.value);
                    }
                }
            }
        });
        
        const orderTotal = document.getElementById('orderTotal');
        if (orderTotal) {
            orderTotal.textContent = total.toFixed(2);
        }
    }
    
    // Add event listeners
    checkboxes.forEach(checkbox => {
        checkbox.addEventListener('change', calculateTotal);
    });
    
    quantityInputs.forEach(input => {
        input.addEventListener('input', calculateTotal);
        input.addEventListener('change', calculateTotal);
    });
    
    // Initialize calculation
    calculateTotal();
}
// Hotel Form Validation
function validateHotelForm() {
    const hotelName = document.getElementById('hotelName').value.trim();
    const location = document.getElementById('location').value.trim();
    const contactPhone = document.getElementById('contactPhone').value.trim();
    const contactEmail = document.getElementById('contactEmail').value.trim();
    
    if (!hotelName) {
        alert('Please enter hotel name.');
        document.getElementById('hotelName').focus();
        return false;
    }
    
    if (!location) {
        alert('Please enter hotel location.');
        document.getElementById('location').focus();
        return false;
    }
    
    if (!contactPhone) {
        alert('Please enter contact phone.');
        document.getElementById('contactPhone').focus();
        return false;
    }
    
    if (!contactEmail) {
        alert('Please enter contact email.');
        document.getElementById('contactEmail').focus();
        return false;
    }
    
    // Email validation
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(contactEmail)) {
        alert('Please enter a valid email address.');
        document.getElementById('contactEmail').focus();
        return false;
    }
    
    return true;
}