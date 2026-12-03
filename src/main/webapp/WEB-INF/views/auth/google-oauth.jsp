<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign in — Google Accounts</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
    <style>
        * { box-sizing: border-box; }
        body {
            margin: 0;
            min-height: 100vh;
            background: #f0f4f9;
            font-family: 'Inter', -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Arial, sans-serif;
            color: #1f1f1f;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            padding: 24px 16px;
        }

        .g-card {
            width: 100%;
            max-width: 920px;
            background: #ffffff;
            border-radius: 28px;
            padding: 36px 40px 32px;
            box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08), 0 12px 32px rgba(15, 23, 42, 0.06);
        }

        .g-top-bar {
            display: flex;
            align-items: center;
            gap: 10px;
            font-size: 13.5px;
            color: #444746;
            padding-bottom: 18px;
            border-bottom: 1px solid #e3e3e3;
            margin-bottom: 32px;
        }

        .g-top-bar svg {
            width: 18px;
            height: 18px;
            flex-shrink: 0;
        }

        .g-body-grid {
            display: grid;
            grid-template-columns: 1fr 1.15fr;
            gap: 44px;
            align-items: start;
        }

        .g-brand-badge {
            width: 44px;
            height: 44px;
            border-radius: 12px;
            background: linear-gradient(135deg, #c45f68 0%, #9b3e47 100%);
            color: #ffffff;
            font-family: Georgia, serif;
            font-weight: 700;
            font-size: 20px;
            display: flex;
            align-items: center;
            justify-content: center;
            margin-bottom: 20px;
            box-shadow: 0 4px 12px rgba(196, 95, 104, 0.28);
        }

        .g-heading {
            font-size: 30px;
            font-weight: 400;
            letter-spacing: -0.4px;
            margin: 0 0 12px;
            color: #1f1f1f;
        }

        .g-subtext {
            font-size: 15px;
            line-height: 1.5;
            color: #444746;
            margin: 0;
        }

        .g-app-name {
            color: #0b57d0;
            font-weight: 500;
        }

        .g-error {
            background: #fce8e6;
            color: #b3261e;
            border-radius: 10px;
            padding: 11px 14px;
            font-size: 13px;
            font-weight: 500;
            margin-bottom: 16px;
        }

        .g-account-list {
            display: flex;
            flex-direction: column;
        }

        .g-account-item {
            width: 100%;
            display: flex;
            align-items: center;
            gap: 14px;
            padding: 14px 12px;
            background: transparent;
            border: none;
            border-bottom: 1px solid #e3e3e3;
            cursor: pointer;
            text-align: left;
            font-family: inherit;
            border-radius: 8px;
            transition: background 0.15s ease;
        }

        .g-account-item:hover {
            background: #f5f8fd;
        }

        .g-avatar {
            width: 36px;
            height: 36px;
            border-radius: 50%;
            background: #1a73e8;
            color: #ffffff;
            font-weight: 600;
            font-size: 14px;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-shrink: 0;
        }

        .g-account-meta {
            flex: 1;
            min-width: 0;
        }

        .g-account-name {
            font-size: 14px;
            font-weight: 500;
            color: #1f1f1f;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
        }

        .g-account-email {
            font-size: 12.5px;
            color: #5f6368;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
        }

        .g-use-another-icon {
            width: 36px;
            height: 36px;
            border-radius: 50%;
            background: #f1f3f4;
            color: #444746;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-shrink: 0;
        }

        .g-field {
            margin-bottom: 18px;
        }

        .g-label {
            display: block;
            font-size: 12.5px;
            font-weight: 500;
            color: #444746;
            margin-bottom: 6px;
        }

        .g-input {
            width: 100%;
            height: 50px;
            padding: 0 16px;
            border: 1px solid #747775;
            border-radius: 8px;
            font-family: inherit;
            font-size: 15px;
            color: #1f1f1f;
            outline: none;
            transition: border-color 0.2s, box-shadow 0.2s;
        }

        .g-input:focus {
            border-color: #0b57d0;
            box-shadow: inset 0 0 0 1px #0b57d0;
        }

        .g-consent-box {
            background: #f8fafd;
            border: 1px solid #e1e3e1;
            border-radius: 14px;
            padding: 16px 18px;
            margin-bottom: 22px;
        }

        .g-selected-chip {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            padding: 5px 12px 5px 6px;
            border: 1px solid #dadce0;
            border-radius: 999px;
            background: #ffffff;
            font-size: 13px;
            font-weight: 500;
            color: #1f1f1f;
            margin-bottom: 14px;
        }

        .g-selected-chip .g-chip-dot {
            width: 24px;
            height: 24px;
            border-radius: 50%;
            background: #0b57d0;
            color: #ffffff;
            font-size: 11px;
            font-weight: 600;
            display: flex;
            align-items: center;
            justify-content: center;
        }

        .g-privacy-note {
            font-size: 12.5px;
            line-height: 1.55;
            color: #444746;
            margin: 0 0 18px;
        }

        .g-actions {
            display: flex;
            justify-content: flex-end;
            align-items: center;
            gap: 12px;
            flex-wrap: wrap;
        }

        .g-btn-text {
            background: transparent;
            border: none;
            color: #0b57d0;
            font-family: inherit;
            font-size: 14px;
            font-weight: 600;
            padding: 10px 18px;
            border-radius: 999px;
            cursor: pointer;
            text-decoration: none;
        }

        .g-btn-text:hover {
            background: #edf2fa;
        }

        .g-btn-primary {
            background: #0b57d0;
            color: #ffffff;
            border: none;
            font-family: inherit;
            font-size: 14px;
            font-weight: 600;
            padding: 10px 24px;
            border-radius: 999px;
            cursor: pointer;
            transition: background 0.2s, box-shadow 0.2s;
        }

        .g-btn-primary:hover {
            background: #0842a0;
            box-shadow: 0 2px 6px rgba(11, 87, 208, 0.35);
        }

        .g-footer {
            width: 100%;
            max-width: 920px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 16px 12px 0;
            font-size: 12px;
            color: #444746;
            gap: 12px;
            flex-wrap: wrap;
        }

        .g-footer-links {
            display: flex;
            gap: 20px;
        }

        .g-footer-links a {
            color: #444746;
            text-decoration: none;
        }

        .g-hidden { display: none; }

        @media (max-width: 820px) {
            .g-card {
                padding: 26px 24px;
                border-radius: 22px;
            }
            .g-body-grid {
                grid-template-columns: 1fr;
                gap: 24px;
            }
            .g-heading {
                font-size: 25px;
            }
        }

        @media (max-width: 480px) {
            body {
                background: #ffffff;
                padding: 0;
                justify-content: flex-start;
            }
            .g-card {
                border-radius: 0;
                box-shadow: none;
                padding: 20px 18px 28px;
                min-height: calc(100vh - 52px);
            }
            .g-footer {
                padding: 12px 18px 20px;
            }
        }
    </style>
</head>
<body>

<div class="g-card">
    <div class="g-top-bar">
        <svg viewBox="0 0 24 24">
            <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
            <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
            <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.06H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.94l2.85-2.22.81-.63z"/>
            <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.06l3.66 2.84c.87-2.6 3.3-4.52 6.16-4.52z"/>
        </svg>
        <span>Sign in with Google</span>
    </div>

    <div class="g-body-grid">
        <div>
            <div class="g-brand-badge">SF</div>
            <h1 class="g-heading" id="gStepTitle">Choose an account</h1>
            <p class="g-subtext" id="gStepSubtitle">
                to continue to <span class="g-app-name">ShopFusion</span>
            </p>
        </div>

        <div>
            <c:if test="${not empty errorMessage}">
                <div class="g-error" role="alert"><c:out value="${errorMessage}"/></div>
            </c:if>

            <!-- STEP 1A: SAVED GOOGLE ACCOUNTS LIST -->
            <div id="gChooserStep">
                <div id="gSavedAccounts" class="g-account-list"></div>

                <button type="button" class="g-account-item" id="gUseAnotherBtn">
                    <span class="g-use-another-icon">
                        <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                            <circle cx="12" cy="8" r="4"/>
                            <path d="M5 20c1.2-3.5 3.6-5 7-5s5.8 1.5 7 5"/>
                        </svg>
                    </span>
                    <span class="g-account-meta">
                        <span class="g-account-name">Use another account</span>
                    </span>
                </button>

                <p class="g-privacy-note" style="margin-top: 20px;">
                    To continue, Google will share your name, email address, and profile preference with
                    <span class="g-app-name">ShopFusion</span>.
                </p>

                <div class="g-actions">
                    <a href="${pageContext.request.contextPath}/auth/login" class="g-btn-text">Cancel</a>
                </div>
            </div>

            <!-- STEP 1B: ENTER GOOGLE ACCOUNT DETAILS -->
            <div id="gManualStep" class="g-hidden">
                <div class="g-field">
                    <label for="gEmailInput" class="g-label">Google Email</label>
                    <input type="email" id="gEmailInput" class="g-input" placeholder="yourname@gmail.com"
                           value="<c:out value='${email}'/>" autocomplete="email" />
                </div>
                <div class="g-field">
                    <label for="gNameInput" class="g-label">Full Name</label>
                    <input type="text" id="gNameInput" class="g-input" placeholder="Your full name"
                           value="<c:out value='${name}'/>" autocomplete="name" />
                </div>
                <div id="gClientError" class="g-error g-hidden"></div>
                <div class="g-actions">
                    <button type="button" class="g-btn-text" id="gBackToChooserBtn">Back</button>
                    <button type="button" class="g-btn-primary" id="gNextBtn">Next</button>
                </div>
            </div>

            <!-- STEP 2: OAUTH CONSENT & SUBMIT -->
            <form id="gConsentForm" action="${pageContext.request.contextPath}/auth/google/callback" method="post" class="g-hidden">
                <input type="hidden" name="state" value="<c:out value='${oauthState}'/>" />
                <input type="hidden" name="redirect" value="<c:out value='${redirect}'/>" />
                <input type="hidden" name="email" id="gSubmitEmail" />
                <input type="hidden" name="name" id="gSubmitName" />

                <div class="g-selected-chip">
                    <span class="g-chip-dot" id="gChipInitial">U</span>
                    <span id="gChipEmail">user@gmail.com</span>
                </div>

                <div class="g-consent-box">
                    <p class="g-privacy-note" style="margin-bottom: 0;">
                        By continuing, you allow <strong class="g-app-name">ShopFusion</strong> to access your
                        Google name and email address to sign in or create your ShopFusion customer account.
                    </p>
                </div>

                <div class="g-actions">
                    <button type="button" class="g-btn-text" id="gSwitchAccountBtn">Switch account</button>
                    <button type="submit" class="g-btn-primary" id="gContinueBtn">Continue</button>
                </div>
            </form>
        </div>
    </div>
</div>

<div class="g-footer">
    <span>English (India)</span>
    <div class="g-footer-links">
        <a href="${pageContext.request.contextPath}/help">Help</a>
        <a href="${pageContext.request.contextPath}/privacy">Privacy</a>
        <a href="${pageContext.request.contextPath}/terms">Terms</a>
    </div>
</div>

<script>
    (function () {
        const STORAGE_KEY = "sf_google_recent_accounts";
        const chooserStep = document.getElementById("gChooserStep");
        const manualStep = document.getElementById("gManualStep");
        const consentForm = document.getElementById("gConsentForm");
        const savedWrap = document.getElementById("gSavedAccounts");

        const stepTitle = document.getElementById("gStepTitle");
        const stepSubtitle = document.getElementById("gStepSubtitle");

        const emailInput = document.getElementById("gEmailInput");
        const nameInput = document.getElementById("gNameInput");
        const clientError = document.getElementById("gClientError");

        const submitEmail = document.getElementById("gSubmitEmail");
        const submitName = document.getElementById("gSubmitName");
        const chipInitial = document.getElementById("gChipInitial");
        const chipEmail = document.getElementById("gChipEmail");

        function loadRecentAccounts() {
            try {
                const raw = localStorage.getItem(STORAGE_KEY);
                const parsed = raw ? JSON.parse(raw) : [];
                return Array.isArray(parsed) ? parsed : [];
            } catch (e) {
                return [];
            }
        }

        function saveRecentAccount(email, name) {
            try {
                const list = loadRecentAccounts().filter(a => a && a.email && a.email.toLowerCase() !== email.toLowerCase());
                list.unshift({ email: email, name: name });
                localStorage.setItem(STORAGE_KEY, JSON.stringify(list.slice(0, 4)));
            } catch (e) {
            }
        }

        function showChooser() {
            stepTitle.textContent = "Choose an account";
            stepSubtitle.innerHTML = 'to continue to <span class="g-app-name">ShopFusion</span>';
            chooserStep.classList.remove("g-hidden");
            manualStep.classList.add("g-hidden");
            consentForm.classList.add("g-hidden");
        }

        function showManual() {
            stepTitle.textContent = "Sign in";
            stepSubtitle.innerHTML = 'Use your Google Account for <span class="g-app-name">ShopFusion</span>';
            chooserStep.classList.add("g-hidden");
            manualStep.classList.remove("g-hidden");
            consentForm.classList.add("g-hidden");
            clientError.classList.add("g-hidden");
            emailInput.focus();
        }

        function showConsent(email, name) {
            const cleanEmail = email.trim().toLowerCase();
            const cleanName = (name && name.trim().length >= 2)
                ? name.trim()
                : cleanEmail.split("@")[0].replace(/[._]/g, " ");

            submitEmail.value = cleanEmail;
            submitName.value = cleanName;
            chipEmail.textContent = cleanEmail;
            chipInitial.textContent = cleanName.charAt(0).toUpperCase();

            stepTitle.textContent = "Sign in to ShopFusion";
            stepSubtitle.textContent = "Confirm your Google Account";
            chooserStep.classList.add("g-hidden");
            manualStep.classList.add("g-hidden");
            consentForm.classList.remove("g-hidden");
        }

        const recent = loadRecentAccounts();
        if (recent.length === 0 && !emailInput.value) {
            showManual();
        } else if (emailInput.value) {
            showManual();
        } else {
            recent.forEach(function (acc) {
                const btn = document.createElement("button");
                btn.type = "button";
                btn.className = "g-account-item";

                const avatar = document.createElement("span");
                avatar.className = "g-avatar";
                avatar.textContent = (acc.name || acc.email || "G").charAt(0).toUpperCase();

                const meta = document.createElement("span");
                meta.className = "g-account-meta";

                const nm = document.createElement("div");
                nm.className = "g-account-name";
                nm.textContent = acc.name || acc.email;

                const em = document.createElement("div");
                em.className = "g-account-email";
                em.textContent = acc.email;

                meta.appendChild(nm);
                meta.appendChild(em);
                btn.appendChild(avatar);
                btn.appendChild(meta);

                btn.addEventListener("click", function () {
                    showConsent(acc.email, acc.name);
                });
                savedWrap.appendChild(btn);
            });
            showChooser();
        }

        document.getElementById("gUseAnotherBtn").addEventListener("click", showManual);
        document.getElementById("gBackToChooserBtn").addEventListener("click", function () {
            if (loadRecentAccounts().length > 0) {
                showChooser();
            } else {
                window.location.href = "${pageContext.request.contextPath}/auth/login";
            }
        });
        document.getElementById("gSwitchAccountBtn").addEventListener("click", function () {
            if (loadRecentAccounts().length > 0) {
                showChooser();
            } else {
                showManual();
            }
        });

        document.getElementById("gNextBtn").addEventListener("click", function () {
            const email = emailInput.value.trim();
            const name = nameInput.value.trim();
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;

            if (!email || !emailRegex.test(email)) {
                clientError.textContent = "Please enter a valid Google email address.";
                clientError.classList.remove("g-hidden");
                emailInput.focus();
                return;
            }
            if (name && name.length < 2) {
                clientError.textContent = "Full name must be at least 2 characters.";
                clientError.classList.remove("g-hidden");
                nameInput.focus();
                return;
            }

            clientError.classList.add("g-hidden");
            showConsent(email, name);
        });

        consentForm.addEventListener("submit", function () {
            saveRecentAccount(submitEmail.value, submitName.value);
            const btn = document.getElementById("gContinueBtn");
            btn.disabled = true;
            btn.textContent = "Signing in...";
        });
    })();
</script>
</body>
</html>
