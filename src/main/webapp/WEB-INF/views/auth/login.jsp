<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign In | ShopFusion — Premium Fashion</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css">

    <style>
        @import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap');

        :root {
            --sf-bg: #040507;
            --sf-card-bg: #090b10;
            --sf-card-border: rgba(255, 255, 255, 0.08);
            --sf-card-radius: 28px;
            
            --sf-primary: #c45f68;
            --sf-primary-dark: #aa4d56;
            --sf-primary-glow: rgba(196, 95, 104, 0.38);
            
            --sf-text-white: #ffffff;
            --sf-text-muted: #7e8796;
            --sf-text-subtle: #4b5563;
            
            --sf-input-bg: rgba(255, 255, 255, 0.045);
            --sf-input-border: rgba(255, 255, 255, 0.1);
            --sf-input-focus: #c45f68;
            --sf-input-radius: 12px;
        }

        * {
            box-sizing: border-box;
        }

        body.sf-auth-body {
            margin: 0;
            padding: 0;
            min-height: 100vh;
            background-color: var(--sf-bg);
            background-image: 
                radial-gradient(circle at 10% 20%, rgba(196, 95, 104, 0.09) 0%, transparent 40%),
                radial-gradient(circle at 90% 80%, rgba(30, 41, 59, 0.3) 0%, transparent 40%);
            font-family: 'Inter', -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
            color: var(--sf-text-white);
            display: flex;
            justify-content: center;
            align-items: center;
            position: relative;
            overflow-x: hidden;
        }

        .sf-auth-back-link {
            position: fixed;
            top: 24px;
            left: 28px;
            display: inline-flex;
            align-items: center;
            gap: 8px;
            color: var(--sf-text-muted);
            font-size: 13px;
            font-weight: 500;
            text-decoration: none;
            background: rgba(255, 255, 255, 0.05);
            border: 1px solid rgba(255, 255, 255, 0.08);
            padding: 8px 16px;
            border-radius: 20px;
            backdrop-filter: blur(12px);
            transition: all 0.25s ease;
            z-index: 50;
        }

        .sf-auth-back-link:hover {
            color: #ffffff;
            background: rgba(255, 255, 255, 0.1);
            border-color: rgba(255, 255, 255, 0.2);
            transform: translateX(-3px);
        }

        .sf-auth-back-link svg {
            width: 14px;
            height: 14px;
        }

        .sf-auth-page {
            width: 100%;
            padding: 30px 20px;
            display: flex;
            justify-content: center;
            align-items: center;
            position: relative;
            z-index: 10;
        }

        .sf-auth-container {
            width: 100%;
            max-width: 820px;
        }

        .sf-auth-card {
            display: grid;
            grid-template-columns: 1fr 1.15fr;
            background: var(--sf-card-bg);
            border: 1px solid var(--sf-card-border);
            border-radius: 20px;
            box-shadow: 
                0 30px 80px -20px rgba(0, 0, 0, 0.9),
                0 0 0 1px rgba(255, 255, 255, 0.06);
            overflow: hidden;
            min-height: 480px;
        }

        .sf-auth-hero-panel {
            background: #08090d;
            position: relative;
            display: flex;
            flex-direction: column;
            justify-content: flex-end;
            padding: 36px 32px;
            overflow: hidden;
            border-right: 1px solid rgba(255, 255, 255, 0.06);
        }

        .sf-hero-graphic {
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            pointer-events: none;
            z-index: 1;
        }

        .sf-hero-content {
            position: relative;
            z-index: 3;
            max-width: 320px;
            margin-bottom: 16px;
        }

        .sf-hero-title {
            font-size: 26px;
            font-weight: 700;
            line-height: 1.25;
            letter-spacing: -0.5px;
            color: #ffffff;
            margin: 0 0 12px 0;
        }

        .sf-hero-desc {
            font-size: 13.5px;
            line-height: 1.5;
            color: var(--sf-text-muted);
            margin: 0;
        }

        .sf-hero-footer {
            position: relative;
            z-index: 3;
            padding-top: 12px;
        }

        .sf-hero-brand-name {
            font-size: 12.5px;
            font-weight: 600;
            letter-spacing: 0.5px;
            color: rgba(255, 255, 255, 0.35);
        }

        .sf-auth-form-panel {
            background: #06070a;
            padding: 36px 40px;
            position: relative;
            display: flex;
            flex-direction: column;
            justify-content: center;
            overflow: hidden;
        }

        .sf-form-wave-lines {
            position: absolute;
            top: 0;
            right: 0;
            width: 100%;
            height: 100%;
            pointer-events: none;
            z-index: 1;
            opacity: 0.85;
        }

        .sf-form-inner {
            position: relative;
            z-index: 3;
            width: 100%;
            max-width: 380px;
            margin: 0 auto;
        }

        .sf-form-header {
            margin-bottom: 18px;
        }

        .sf-form-title {
            font-size: 24px;
            font-weight: 700;
            letter-spacing: -0.5px;
            color: #ffffff;
            margin: 0 0 6px 0;
        }

        .sf-form-subtitle {
            font-size: 13px;
            line-height: 1.45;
            color: var(--sf-text-muted);
            margin: 0;
        }

        .sf-pill-container {
            display: flex;
            justify-content: center;
            margin-bottom: 14px;
        }

        .sf-pill-switch {
            display: inline-flex;
            background: rgba(255, 255, 255, 0.05);
            border: 1px solid rgba(255, 255, 255, 0.08);
            border-radius: 20px;
            padding: 3px;
        }

        .sf-pill-btn {
            padding: 5px 15px;
            font-size: 12px;
            font-weight: 500;
            color: var(--sf-text-muted);
            text-decoration: none;
            border-radius: 16px;
            transition: all 0.2s ease;
        }

        .sf-pill-btn:hover {
            color: #ffffff;
        }

        .sf-pill-btn.active {
            background: rgba(255, 255, 255, 0.1);
            color: #ffffff;
            border: 1px solid rgba(255, 255, 255, 0.14);
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.4);
        }

        .sf-btn-google {
            width: 100%;
            height: 42px;
            background: rgba(255, 255, 255, 0.04);
            border: 1px solid rgba(255, 255, 255, 0.1);
            border-radius: 10px;
            color: #ffffff;
            text-decoration: none;
            font-size: 13px;
            font-weight: 500;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 10px;
            cursor: pointer;
            transition: all 0.2s ease;
            margin-bottom: 14px;
        }

        .sf-btn-google:hover {
            background: rgba(255, 255, 255, 0.08);
            border-color: rgba(255, 255, 255, 0.18);
        }

        .sf-btn-google svg {
            width: 16px;
            height: 16px;
        }

        .sf-auth-divider {
            display: flex;
            align-items: center;
            margin: 12px 0 16px 0;
        }

        .sf-auth-divider::before,
        .sf-auth-divider::after {
            content: "";
            flex: 1;
            height: 1px;
            background: rgba(255, 255, 255, 0.08);
        }

        .sf-auth-divider span {
            padding: 0 12px;
            font-size: 10.5px;
            font-weight: 600;
            letter-spacing: 1px;
            text-transform: uppercase;
            color: rgba(255, 255, 255, 0.3);
        }

        .sf-auth-alert {
            display: flex;
            align-items: flex-start;
            gap: 8px;
            padding: 10px 12px;
            border-radius: 8px;
            font-size: 12.5px;
            line-height: 1.4;
            margin-bottom: 14px;
        }

        .sf-auth-alert svg {
            width: 16px;
            height: 16px;
            flex-shrink: 0;
            margin-top: 1px;
        }

        .sf-auth-alert-error {
            background: rgba(239, 68, 68, 0.12);
            border: 1px solid rgba(239, 68, 68, 0.25);
            color: #fca5a5;
        }

        .sf-auth-alert-success {
            background: rgba(34, 197, 94, 0.12);
            border: 1px solid rgba(34, 197, 94, 0.25);
            color: #86efac;
        }

        .sf-auth-alert-info {
            background: rgba(59, 130, 246, 0.12);
            border: 1px solid rgba(59, 130, 246, 0.25);
            color: #93c5fd;
        }

        .sf-auth-form {
            display: flex;
            flex-direction: column;
            gap: 13px;
        }

        .sf-form-group {
            display: flex;
            flex-direction: column;
            gap: 5px;
        }

        .sf-form-row {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 10px;
        }

        .sf-form-label-row {
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .sf-form-label {
            font-size: 12.5px;
            font-weight: 500;
            color: #94a3b8;
        }

        .sf-forgot-link {
            font-size: 12px;
            color: var(--sf-text-muted);
            text-decoration: none;
            transition: color 0.15s ease;
        }

        .sf-forgot-link:hover {
            color: var(--sf-primary);
            text-decoration: underline;
        }

        .sf-input-wrap {
            position: relative;
            display: flex;
            align-items: center;
            background: var(--sf-input-bg);
            border: 1px solid var(--sf-input-border);
            border-radius: 10px;
            transition: all 0.2s ease;
        }

        .sf-input-wrap:focus-within {
            border-color: var(--sf-primary);
            background: rgba(255, 255, 255, 0.07);
            box-shadow: 0 0 0 3px var(--sf-primary-glow);
        }

        .sf-input {
            width: 100%;
            height: 42px;
            padding: 0 14px;
            background: transparent;
            border: none;
            outline: none;
            font-size: 13.5px;
            color: #ffffff;
            font-family: inherit;
        }

        .sf-input::placeholder {
            color: #475569;
        }

        .sf-toggle-pw {
            position: absolute;
            right: 12px;
            background: transparent;
            border: none;
            color: #64748b;
            cursor: pointer;
            padding: 4px;
            display: flex;
            align-items: center;
            justify-content: center;
            transition: color 0.15s ease;
        }

        .sf-toggle-pw:hover {
            color: #cbd5e1;
        }

        .sf-toggle-pw svg {
            width: 16px;
            height: 16px;
        }

        .sf-remember-row {
            display: flex;
            align-items: center;
            gap: 7px;
            font-size: 12px;
            color: var(--sf-text-muted);
            user-select: none;
            cursor: pointer;
        }

        .sf-remember-row input[type="checkbox"] {
            accent-color: var(--sf-primary);
            width: 14px;
            height: 14px;
            cursor: pointer;
        }

        .sf-btn-submit {
            height: 44px;
            margin-top: 4px;
            width: 100%;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            background: linear-gradient(135deg, #c45f68 0%, #aa4d56 100%);
            border: none;
            border-radius: 10px;
            color: #ffffff;
            font-size: 14px;
            font-weight: 600;
            letter-spacing: 0.2px;
            cursor: pointer;
            box-shadow: 0 6px 20px var(--sf-primary-glow);
            transition: all 0.25s ease;
        }

        .sf-btn-submit:hover {
            background: linear-gradient(135deg, #d36b74 0%, #b8545e 100%);
            box-shadow: 0 8px 24px rgba(196, 95, 104, 0.5);
            transform: translateY(-1px);
        }

        .sf-btn-submit:active {
            transform: translateY(0);
        }

        .sf-btn-submit svg {
            width: 16px;
            height: 16px;
            transition: transform 0.2s ease;
        }

        .sf-btn-submit:hover svg {
            transform: translateX(3px);
        }

        @media (max-width: 1024px) {
            .sf-auth-container {
                max-width: 760px;
            }
            .sf-auth-hero-panel {
                padding: 32px 26px;
            }
            .sf-auth-form-panel {
                padding: 32px 28px;
            }
        }

        @media (max-width: 820px) {
            .sf-auth-card {
                grid-template-columns: 1fr;
                min-height: auto;
            }

            .sf-auth-hero-panel {
                display: none;
            }

            .sf-auth-form-panel {
                padding: 32px 24px;
            }

            .sf-form-row {
                grid-template-columns: 1fr;
            }
        }

        @media (max-width: 480px) {
            .sf-auth-page {
                padding: 16px 12px;
            }
            .sf-auth-card {
                border-radius: 16px;
            }
            .sf-auth-form-panel {
                padding: 26px 18px;
            }
            .sf-form-title {
                font-size: 20px;
            }
            .sf-form-subtitle {
                font-size: 12.5px;
            }
        }
    </style>
</head>
<body class="sf-auth-body">

<main class="sf-auth-page">
    <div class="sf-auth-container">
        <div class="sf-auth-card">

            <!-- LEFT HERO PANEL (DesignCode Grayscale Cosmic Aesthetic) -->
            <div class="sf-auth-hero-panel">
                <svg class="sf-hero-graphic" viewBox="0 0 500 700" fill="none" xmlns="http://www.w3.org/2000/svg" preserveAspectRatio="xMidYMid slice">
                    <circle cx="260" cy="220" r="180" stroke="rgba(255,255,255,0.08)" stroke-width="1"/>
                    <circle cx="260" cy="220" r="130" stroke="rgba(255,255,255,0.05)" stroke-width="1" stroke-dasharray="3 6"/>
                    <circle cx="260" cy="220" r="90" stroke="rgba(196,95,104,0.18)" stroke-width="1.5"/>

                    <g fill="rgba(255,255,255,0.12)">
                        <circle cx="160" cy="60" r="1"/><circle cx="180" cy="60" r="1"/><circle cx="200" cy="60" r="1"/><circle cx="220" cy="60" r="1"/>
                        <circle cx="150" cy="80" r="1.2"/><circle cx="170" cy="80" r="1.2"/><circle cx="190" cy="80" r="1.2"/><circle cx="210" cy="80" r="1.2"/><circle cx="230" cy="80" r="1.2"/>
                        <circle cx="140" cy="100" r="1"/><circle cx="160" cy="100" r="1.5"/><circle cx="180" cy="100" r="1.5"/><circle cx="200" cy="100" r="1.5"/><circle cx="220" cy="100" r="1.5"/><circle cx="240" cy="100" r="1"/>
                        <circle cx="150" cy="120" r="1.2"/><circle cx="170" cy="120" r="1.2"/><circle cx="190" cy="120" r="1.2"/><circle cx="210" cy="120" r="1.2"/><circle cx="230" cy="120" r="1.2"/>
                        <circle cx="160" cy="140" r="1"/><circle cx="180" cy="140" r="1"/><circle cx="200" cy="140" r="1"/><circle cx="220" cy="140" r="1"/>
                    </g>

                    <path d="M-40 460 Q 90 380 220 430 T 540 400 L 540 720 L -40 720 Z" fill="rgba(14, 18, 27, 0.95)"/>
                    <path d="M-40 510 Q 140 430 310 490 T 540 470 L 540 720 L -40 720 Z" fill="rgba(8, 10, 16, 0.98)"/>
                    <path d="M-40 460 Q 90 380 220 430 T 540 400" stroke="rgba(255,255,255,0.08)" stroke-width="1.5" fill="none"/>
                    <path d="M-40 510 Q 140 430 310 490 T 540 470" stroke="rgba(196,95,104,0.22)" stroke-width="1.5" fill="none"/>
                </svg>

                <div class="sf-hero-content">
                    <h1 class="sf-hero-title">
                        Build your style system one outfit at a time.
                    </h1>
                    <p class="sf-hero-desc">
                        Curated collections, exclusive designs, and member updates stay connected to one account.
                    </p>
                </div>

                <div class="sf-hero-footer">
                    <span class="sf-hero-brand-name">ShopFusion</span>
                </div>
            </div>

            <!-- RIGHT FORM PANEL (DesignCode Form Layout) -->
            <div class="sf-auth-form-panel">
                <svg class="sf-form-wave-lines" viewBox="0 0 500 700" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <path d="M 520,20 C 340,160 210,360 110,720" stroke="rgba(255,255,255,0.05)" stroke-width="1.5"/>
                    <path d="M 540,50 C 360,190 230,390 130,720" stroke="rgba(255,255,255,0.04)" stroke-width="1.2"/>
                    <path d="M 560,80 C 380,220 250,420 150,720" stroke="rgba(196,95,104,0.12)" stroke-width="1.5"/>
                    <path d="M 580,110 C 400,250 270,450 170,720" stroke="rgba(255,255,255,0.03)" stroke-width="1"/>
                </svg>

                <div class="sf-form-inner">
                    <div class="sf-form-header">
                        <h2 class="sf-form-title">Sign In to ShopFusion</h2>
                        <p class="sf-form-subtitle">Courses, templates, and member access stay connected to one account.</p>
                    </div>

                    <div class="sf-pill-container">
                        <div class="sf-pill-switch">
                            <a href="${pageContext.request.contextPath}/auth/login" class="sf-pill-btn active">Sign in</a>
                            <a href="${pageContext.request.contextPath}/auth/register" class="sf-pill-btn">Create account</a>
                        </div>
                    </div>

                    <c:url var="googleLoginUrl" value="/auth/google">
                        <c:if test="${not empty redirect}">
                            <c:param name="redirect" value="${redirect}"/>
                        </c:if>
                    </c:url>
                    <a href="${googleLoginUrl}" class="sf-btn-google" id="googleSignInBtn">
                        <svg viewBox="0 0 24 24">
                            <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
                            <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
                            <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.06H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.94l2.85-2.22.81-.63z"/>
                            <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.06l3.66 2.84c.87-2.6 3.3-4.52 6.16-4.52z"/>
                        </svg>
                        <span>Sign in with Google</span>
                    </a>

                    <div class="sf-auth-divider">
                        <span>OR</span>
                    </div>

                    <c:if test="${not empty errorMessage}">
                        <div class="sf-auth-alert sf-auth-alert-error" role="alert">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <circle cx="12" cy="12" r="10"/>
                                <line x1="12" y1="8" x2="12" y2="12"/>
                                <line x1="12" y1="16" x2="12.01" y2="16"/>
                            </svg>
                            <span><c:out value="${errorMessage}"/></span>
                        </div>
                    </c:if>

                    <c:if test="${not empty successMessage}">
                        <div class="sf-auth-alert sf-auth-alert-success" role="alert">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
                                <polyline points="22 4 12 14.01 9 11.01"/>
                            </svg>
                            <span><c:out value="${successMessage}"/></span>
                        </div>
                    </c:if>

                    <c:if test="${not empty infoMessage}">
                        <div class="sf-auth-alert sf-auth-alert-info" role="alert">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <circle cx="12" cy="12" r="10"/>
                                <line x1="12" y1="8" x2="12" y2="12"/>
                                <line x1="12" y1="16" x2="12.01" y2="8"/>
                            </svg>
                            <span><c:out value="${infoMessage}"/></span>
                        </div>
                    </c:if>

                    <form action="${pageContext.request.contextPath}/auth/login" method="post" class="sf-auth-form" id="loginForm">
                        <c:if test="${not empty redirect}">
                            <input type="hidden" name="redirect" value="<c:out value='${redirect}'/>"/>
                        </c:if>

                        <div class="sf-form-group">
                            <label for="email" class="sf-form-label">Email</label>
                            <div class="sf-input-wrap">
                                <input
                                    type="email"
                                    id="email"
                                    name="email"
                                    class="sf-input"
                                    placeholder="you@example.com"
                                    value="<c:out value='${email}'/>"
                                    autocomplete="email"
                                    required
                                />
                            </div>
                        </div>

                        <div class="sf-form-group">
                            <div class="sf-form-label-row">
                                <label for="password" class="sf-form-label">Password</label>
                                <a href="#" class="sf-forgot-link">Reset password</a>
                            </div>
                            <div class="sf-input-wrap">
                                <input
                                    type="password"
                                    id="password"
                                    name="password"
                                    class="sf-input"
                                    placeholder="At least 6 characters"
                                    autocomplete="current-password"
                                    required
                                />
                                <button type="button" class="sf-toggle-pw" id="togglePasswordBtn" aria-label="Toggle password visibility">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                        <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                                        <circle cx="12" cy="12" r="3"/>
                                    </svg>
                                </button>
                            </div>
                        </div>

                        <label class="sf-remember-row">
                            <input type="checkbox" name="rememberMe" value="true"/>
                            <span>Remember me on this device</span>
                        </label>

                        <button type="submit" class="sf-btn-submit">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4"/>
                                <polyline points="10 17 15 12 10 7"/>
                                <line x1="15" y1="12" x2="3" y2="12"/>
                            </svg>
                            <span>Sign in</span>
                        </button>
                    </form>
                </div>

            </div>
        </div>
    </div>
</main>

<script>
    document.addEventListener("DOMContentLoaded", function () {
        const toggleBtn = document.getElementById("togglePasswordBtn");
        const passwordInput = document.getElementById("password");

        if (toggleBtn && passwordInput) {
            toggleBtn.addEventListener("click", function () {
                const isPassword = passwordInput.getAttribute("type") === "password";
                passwordInput.setAttribute("type", isPassword ? "text" : "password");
            });
        }
    });
</script>

</body>
</html>
