"use strict";

// Only a hint about what to show first: the download link works everywhere except on iOS, where it is pointless.
const agent = navigator.userAgent;
const isIpad = navigator.platform === "MacIntel" && navigator.maxTouchPoints > 1;
document.documentElement.dataset.os =
  /Android/i.test(agent) ? "android" :
  /iPhone|iPad|iPod/i.test(agent) || isIpad ? "ios" :
  /Mobi/i.test(agent) ? "other" : "desktop";

for (const link of document.querySelectorAll("a.cta")) {
  link.addEventListener("click", () => {
    const box = link.parentElement.querySelector(".dedication");
    const title = document.createElement("strong");
    title.textContent = box.dataset.text;
    const steps = document.createElement("a");
    steps.href = "#install";
    steps.textContent = box.dataset.status;
    box.replaceChildren(title, steps);
  });
}

for (const button of document.querySelectorAll(".copy")) {
  const label = button.textContent;
  button.addEventListener("click", async () => {
    try {
      await navigator.clipboard.writeText(document.querySelector("link[rel=canonical]").href);
      button.textContent = button.dataset.done;
    } catch {
      button.textContent = button.dataset.fail;
    }
    setTimeout(() => { button.textContent = label; }, 3000);
  });
}

const heroName = document.getElementById("hero-name");
const loserName = document.getElementById("loser-name");
const anonymous = loserName.textContent;
const showName = () => { loserName.textContent = heroName.value.trim() || anonymous; };
heroName.addEventListener("input", showName);
showName();
