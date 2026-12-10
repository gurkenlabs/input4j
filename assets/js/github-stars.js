(() => {
  const countLabel = document.querySelector('[data-github-stars]');
  if (!countLabel) {
    return;
  }

  const cacheKey = 'input4j:github-stars';
  const maxAge = 60 * 60 * 1000;
  const isStarCount = count => Number.isSafeInteger(count) && count >= 0;

  const showCount = count => {
    const formattedCount = count.toLocaleString();
    countLabel.textContent = formattedCount;
    countLabel.closest('a').setAttribute(
      'aria-label', `${formattedCount} ${count === 1 ? 'star' : 'stars'} for input4j on GitHub`
    );
  };

  try {
    const cached = JSON.parse(localStorage.getItem(cacheKey));
    const age = Date.now() - cached?.savedAt;
    if (isStarCount(cached?.count) && age >= 0 && age < maxAge) {
      showCount(cached.count);
      return;
    }
  } catch {
    // The badge also works when storage is disabled.
  }

  const refreshCount = async () => {
    try {
      const response = await fetch('https://api.github.com/repos/gurkenlabs/input4j');
      if (!response.ok) {
        return;
      }

      const { stargazers_count: count } = await response.json();
      if (isStarCount(count)) {
        showCount(count);
        localStorage.setItem(cacheKey, JSON.stringify({ count, savedAt: Date.now() }));
      }
    } catch {
      // Keep the GitHub link usable if the request or cache write fails.
    }
  };

  if (document.readyState === 'complete') {
    refreshCount();
  } else {
    window.addEventListener('load', refreshCount, { once: true });
  }
})();
