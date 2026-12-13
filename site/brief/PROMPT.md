You are the art director for a one-page website. Its single job: get someone to download and install an Android game, "Red Sparrow: Zamooni Slayer Demo Edition". You own the concept, the mood and the visual direction. A developer will build the page from your package, so I want a strong point of view from you, not production code.

## The game

A small portrait space shooter for Android: pixel art on black space, written from scratch in 2015 and revived in 2026 to run on current phones. You fly the Red Sparrow by tilting the phone and touch where you want to shoot (or switch to two thumb sticks). Zamooni ships keep coming in waves, four kinds of them, the last being a giant eye. Every 100 points, up to 400, you claim a better shot. There is no winning: you survive as long as you can, then you lose.

Its sense of humour is deadpan and operatic. Real text from the game:
- Game over: "Yes, it's over. Earth is lost. Trumpets and drums resound in a monolithic requiem for the great hero called [your name], who triumphed epically over [N] Zamooni scout(s)."
- The high score table is titled "Best losers:".

The story draft (not in the demo): it is the year 2564, Earth is being destroyed, and a lone pilot sets out for revenge.
SECRET, for your inspiration only: the aliens were trying to save humanity and the hero wiped out Earth's last hope. The page must not reveal this. It may plant a doubt that only makes sense later.

## Attached references

1. The logo. Keep it as it is: the red, green and gold lettering is the identity.
2. Sprites that are really in the demo.
3. Concept art that is NOT in the demo. Use it for mood, never as if it were gameplay.
4. The in-game starfield.

The game's typeface is VT323 (open licence). Colours sampled from the game: red #FF0000, dark red #800000, yellow #FFFF00, Zamooni green #0FD000, gold #FFCC00 to #B56C00, teal #57C7C7 and #143D3D, play-button purple #410083, black.

## Your creative licence

Take risks. The palette, layout, storytelling, motion, extra typefaces, tone of voice and any interactive idea are yours. The page can be a poster, a transmission, a recruitment office, a requiem, a cabinet, a thing I have not thought of. Two things to steer away from: the generic "neon synthwave arcade" look, and the standard app landing page (phone mockup, three feature cards, testimonials). The sprites are crude and chunky; treat that as the charm, not as something to hide or repaint.

## Fixed points

- Most visitors are on an Android phone, in portrait. Design for 390 px wide first, then desktop.
- The download button is visible without scrolling and is impossible to miss.
- The APK comes directly from this site, not from Google Play, so the install steps are part of the design: (1) download the APK, (2) open it, (3) Android asks for permission to install apps from this source: allow it, (4) install and play. Make this reassuring and honest. Never tell people to turn off Play Protect or any other protection.
- Other visitors need an answer too: on desktop, a QR code to open the page on a phone; on iPhone, a kind (or funny) "Android only".
- Requires Android 8.0 or newer. Free. Show version and file size near the button as placeholders: {VERSION}, {SIZE}.
- Portuguese (Brazil) is the main language, English the second. Write all copy in both, and write the Portuguese as a Brazilian would, not as a translation.
- It is a static page served from a modest phone acting as the server: HTML, CSS and a little vanilla JavaScript, no framework, no video background. Aim for under 1 MB before the APK.
- Readable text contrast, large touch targets, and a calm version for people who prefer reduced motion.
- Invent no facts: no reviews, ratings, download counts, awards, or features that are not listed above. Where a real screenshot belongs, leave a labelled placeholder; do not fake gameplay.

## How we work

**Round 1, now:** give me three directions that differ in idea, not just in colour. For each: a name, the concept in two or three sentences, what the first screen looks like on a phone, the one memorable moment, a headline in Portuguese and English, and its biggest risk. Generate one image per direction showing the first screen in portrait. Then tell me which one you would fight for and why. Stop there and wait for my choice.

**Round 2, after I choose:** produce a downloadable ZIP named `red-sparrow-art-direction.zip` containing:
- `DIRECTION.md`: concept, mood, principles, and what to avoid
- `PAGE.md`: every section in order, with phone and desktop layout, states (button, hover, focus, install steps, desktop, iPhone) and motion (what moves, trigger, duration, easing, reduced-motion version)
- `COPY.md`: final copy in pt-BR and en, including page title, meta description, alt texts and microcopy
- `tokens.json`: colours with their roles, type scale, spacing, and pixel-scaling rules
- `mockups/`: phone and desktop PNGs of the full page
- `assets/`: any new art as separate files, PNG with transparency or SVG, with no text baked in
- `ASSETS.md`: each file, its purpose, its size, and whether it is original game art or newly made by you

If a mockup and the written spec disagree, say which one wins.
