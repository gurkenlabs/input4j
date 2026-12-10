// Copy button functionality
function copyCode(button) {
  const codeBlock = button.closest('.code-block').querySelector('pre code, pre');
  if (codeBlock) {
    navigator.clipboard.writeText(codeBlock.textContent).then(() => {
      const original = button.textContent;
      button.textContent = 'Copied!';
      setTimeout(() => button.textContent = original, 2000);
    });
  }
}
