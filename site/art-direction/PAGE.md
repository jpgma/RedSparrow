# Page specification

## 1. Overture / hero
390px reference: 16px gutters, 358px content. Top language switch 44px targets, eyebrow, original logo width 288px (or smaller integer scale), then portrait cropped to a 358×220 stage, headline 30/32, intro 16/22, CTA 56px, metadata and direct-source note. Target CTA bottom <= 650px at 390px width. On short screens reduce portrait to 120px, then move it below CTA if necessary; never shrink text to fit. No browser chrome assumed. Desktop >= 900px: max 1120px, two columns, portrait left 48%, logo/headline/action right; QR replaces primary action for desktop, with direct APK link secondary. On iOS replace action with Android-only copy and no download. Unknown platforms show Android requirement and direct link. Use platform detection only as a hint, not a security gate.

## 2. Act I — Mission
Story and story note, then original player sprite and enemy lineup on black. Show mechanics, enemy and upgrade copy as three editorial paragraphs separated by gold rules, not cards. Screenshot slot labelled, no fake capture; hide in production until supplied. Desktop split story and mechanics from screenshot slot. Mobile single column.

## 3. Act II — Defeat
Centered serif score heading and game-over quotation; label as game text, not testimonial. No fake leaderboard or names. Desktop max 680px text measure.

## 4. Act III — Installation
Four numbered steps, vertical on mobile; two columns on desktop. Step 3 expands native settings guidance in plain language; no fake OS screenshot. All steps visible by default, no mandatory accordion. Safety paragraph and repeated CTA with metadata, same platform logic. Footer date line.

## States
Default purple button, gold border and ivory label. Hover (fine pointer only) lighter purple; active dark purple and 1px downward translation; focus 3px ivory outline with 3px offset. Missing APK URL/version/size at deploy: fail build or disable link and show unavailable text, never publish placeholder URL. Download uses same-origin link; click announces requested status in polite live region, reveals dedication and install steps link, never claims completion. Retry remains available. No forced scroll or countdown. Desktop QR generated at build from actual canonical HTTPS URL, quiet zone 4 modules, black on ivory, minimum 128px, adjacent copy link. iOS and desktop state changes retain heading and metadata. Language switch persists locally if possible; fallback PT. No flags.

## Motion
Hero art enters with opacity 0.85→1 over 240ms ease-out, no blocking; curtain is static. CTA press 80ms ease-out; dedication appears 180ms ease-out after click; no repeated flashing or infinite animation. Reduced motion: all immediate, no translation or fades. No audio. All content visible if JS fails; native link and install steps work without JS, English can be separate static path if needed.

## Implementation constraints
Static HTML/CSS/vanilla JS; no frameworks, remote font calls, trackers or video. Use system Georgia and system sans, optional locally hosted VT323 WOFF2 (developer obtains open-licensed file). Semantic headings, real links, keyboard navigation, 44px targets, contrast >=4.5:1 normal text. Budget <1 MB transferred before APK; target art <=300KB, original logo/starfield <=120KB, sprites <=60KB, fonts <=60KB, code <=40KB, screenshot <=200KB. Lazy-load below fold. Do not serve mockups or reference sheets as page resources. Test 320/390/430px, desktop 1440px, Android 8+ browser, iOS, keyboard, reduced motion, both languages, failed download and slow connection. No actual APK, URL, QR payload, screenshot, version or size supplied: deployment inputs remain outstanding.
