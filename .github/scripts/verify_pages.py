from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import urlsplit
from xml.etree import ElementTree

SITE = Path("_site")
BASE_URL = "https://gurkenlabs.github.io/input4j/"
SITEMAP_NS = {"sitemap": "http://www.sitemaps.org/schemas/sitemap/0.9"}
INTEGRATION = "docs/java-game-integration.html"
GUIDES = {
    INTEGRATION,
    "docs/architecture-ffm-api.html",
    "docs/controller-compatibility.html",
    "docs/cross-platform-java-input.html",
    "docs/litiengine-input4j-migration.html",
}


class Page(HTMLParser):
    def __init__(self, path):
        super().__init__()
        self.canonicals = []
        self.social_urls = []
        self.redirects = []
        self.code_samples = []
        self.in_code = False
        self.ids = set()
        self.outline_links = []
        self.in_outline = False
        self.feed(path.read_text(encoding="utf-8"))

    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        if "id" in attrs:
            self.ids.add(attrs["id"])
        if tag == "nav":
            self.in_outline = attrs.get("aria-labelledby") == "guide-toc-title"
        if tag == "a" and self.in_outline:
            self.outline_links.append(attrs.get("href", ""))
        if tag == "link" and attrs.get("rel") == "canonical":
            self.canonicals.append(attrs["href"])
        if tag == "meta" and attrs.get("property") == "og:url":
            self.social_urls.append(attrs["content"])
        if tag == "meta" and attrs.get("http-equiv") == "refresh":
            self.redirects.append(attrs["content"])
        if tag == "code" and attrs.get("class") == "language-java":
            self.in_code = True
            self.code_samples.append("")

    def handle_endtag(self, tag):
        if tag == "nav":
            self.in_outline = False
        if tag == "code":
            self.in_code = False

    def handle_data(self, data):
        if self.in_code:
            self.code_samples[-1] += data


def main():
    assert (SITE / "assets/css/style.css").is_file(), "Missing compiled site stylesheet"

    sitemap = ElementTree.parse(SITE / "sitemap.xml")
    urls = [item.text for item in sitemap.findall(".//sitemap:loc", SITEMAP_NS)]
    assert len(urls) == len(set(urls)), "Duplicate sitemap URLs"
    assert {
        BASE_URL,
        BASE_URL + "docs/",
        *(BASE_URL + guide for guide in GUIDES),
    }.issubset(urls), "The sitemap is missing an important page"

    for url in urls:
        assert url.startswith(BASE_URL), f"Invalid sitemap URL: {url}"
        path = urlsplit(url).path.removeprefix("/input4j/")
        output = SITE / path
        if not path or path.endswith("/"):
            output /= "index.html"
        assert output.is_file(), f"Sitemap points to a missing page: {url}"
        page = Page(output)
        assert page.canonicals == [url], f"Wrong canonical URL for {url}"
        assert page.social_urls == [url], f"Wrong Open Graph URL for {url}"
        if path in GUIDES:
            assert page.outline_links, f"Missing page outline for {url}"
            for link in page.outline_links:
                assert link.startswith("#") and link[1:] in page.ids, f"Broken outline link {link!r} in {url}"

    legacy = Page(SITE / "guides/java-game-integration.html")
    target = BASE_URL + INTEGRATION
    assert legacy.canonicals == [target], "Wrong canonical on legacy guide"
    assert legacy.redirects == [f"0; url={target}"], "Legacy guide does not redirect"
    assert BASE_URL + "guides/java-game-integration.html" not in urls

    example = Path("_includes/examples/QuickStart.java").read_text(encoding="utf-8").strip()
    for path in ("index.html", INTEGRATION):
        assert example in Page(SITE / path).code_samples, f"Quick Start is missing from {path}"


if __name__ == "__main__":
    main()
