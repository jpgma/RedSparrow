"""Builds the landing page into site/dist. Needs only Python.

python build.py                  page with the download switched off
python build.py --apk <file>     page that offers this APK
"""
import argparse
import hashlib
import html
import json
import pathlib
import re
import shutil

SITE = pathlib.Path(__file__).resolve().parent
SRC = SITE / "src"
GRADLE = SITE.parent / "RedSparrow/app/build.gradle"
HAS_MARKUP = {"over2", "fonts_credit"}


def fill(template, values):
    return re.sub(r"\{\{(\w+)\}\}", lambda m: values[m[1]], template)


def digest(name):
    return hashlib.sha256((SRC / name).read_bytes()).hexdigest()[:10]


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--apk", type=pathlib.Path)
    parser.add_argument("--out", type=pathlib.Path, default=SITE / "dist")
    args = parser.parse_args()

    out = args.out
    if out.exists():
        if any(out.iterdir()) and not (out / "index.html").exists():
            parser.error(f"{out} has files that did not come from this build")
        shutil.rmtree(out)
    shutil.copytree(SRC, out, ignore=shutil.ignore_patterns("*.html"))

    version = re.search(r'versionName = "([^"]+)"', GRADLE.read_text("utf-8"))[1]
    apk = None
    if args.apk:
        apk = f"red-sparrow-{version}.apk"
        shutil.copyfile(args.apk, out / apk)

    url = json.loads((SITE / "site.json").read_text("utf-8"))["url"]
    page = (SRC / "page.html").read_text("utf-8")
    get = (SRC / "get.html").read_text("utf-8")

    for lang, copy in json.loads((SITE / "copy.json").read_text("utf-8")).items():
        english = lang == "en"
        root = "../" if english else "./"
        values = {k: v if k in HAS_MARKUP else html.escape(v) for k, v in copy.items()}
        values["fonts_credit"] = values["fonts_credit"].replace("{root}", root)
        values |= {
            "lang": lang, "root": root, "url": url, "path": "en/" if english else "",
            "pt_current": "" if english else 'aria-current="page"',
            "en_current": 'aria-current="page"' if english else "",
            "version_css": digest("style.css"), "version_js": digest("main.js"),
        }
        if apk:
            size = f"{args.apk.stat().st_size / 1e6:.1f} MB"
            values["meta"] = values["meta"].format(version=version, size=size if english else size.replace(".", ","))
            values["button"] = f'<a class="cta" href="{root}{apk}" download>{values["cta"]}</a>'
        else:
            values["meta"] = values["unavailable_meta"]
            values["button"] = f'<button type="button" class="cta" disabled>{values["unavailable"]}</button>'
        values["get_top"] = values["get_bottom"] = fill(get, values)

        target = out / values["path"] / "index.html"
        target.parent.mkdir(exist_ok=True)
        target.write_text(fill(page, values), "utf-8", newline="\n")

    # The phone's stats check asks for this
    (out / "health").write_text("ok\n", "ascii", newline="\n")

    print(f"{out}: {'download ' + apk if apk else 'download switched off'}")


if __name__ == "__main__":
    main()
