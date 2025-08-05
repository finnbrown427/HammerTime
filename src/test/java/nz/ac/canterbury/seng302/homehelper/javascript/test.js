/**
 * @jest-environment jsdom
 */

function createTestPage() {
    document.body.innerHTML = `
    <div id="app">
      <h1>Test Page</h1>
      <button id="test-button" class="btn btn-primary">Click Me</button>
    </div>
  `;
}

function handleButtonClick() {
    const button = document.getElementById('test-button');
    if (button) {
        button.textContent = 'Clicked!';
        button.setAttribute('data-clicked', 'true');
    }
}

describe('Button Tests', () => {
    beforeEach(() => {
        // Set up DOM before each test
        createTestPage();

        // Add event listener
        const button = document.getElementById('test-button');
        if (button) {
            button.addEventListener('click', handleButtonClick);
        }
    });

    afterEach(() => {
        document.body.innerHTML = '';
    });

    test('button exists on the page', () => {
        const button = document.getElementById('test-button');

        expect(button).not.toBeNull();
        expect(button).toBeTruthy();
        expect(button.tagName.toLowerCase()).toBe('button');
    });

    test('button has correct text content', () => {
        const button = document.getElementById('test-button');

        expect(button.textContent).toBe('Click Me');
    });

    test('button has correct CSS classes', () => {
        const button = document.getElementById('test-button');

        expect(button.className).toContain('btn');
        expect(button.className).toContain('btn-primary');
        expect(button.classList.contains('btn')).toBe(true);
        expect(button.classList.contains('btn-primary')).toBe(true);
    });

    test('button is clickable and responds to clicks', () => {
        const button = document.getElementById('test-button');

        expect(button.disabled).toBe(false);
        expect(button.hasAttribute('disabled')).toBe(false);

        button.click();

        expect(button.textContent).toBe('Clicked!');
        expect(button.getAttribute('data-clicked')).toBe('true');
    });

    test('button can be clicked multiple times', () => {
        const button = document.getElementById('test-button');
        const clickSpy = jest.fn();

        button.addEventListener('click', clickSpy);

        button.click();
        button.click();
        button.click();

        expect(clickSpy).toHaveBeenCalledTimes(3);
    });

    test('button has proper accessibility attributes', () => {
        const button = document.getElementById('test-button');

        expect(button.tabIndex).toBeGreaterThanOrEqual(0);

        expect(button.tagName.toLowerCase()).toBe('button');
    });

    test('button can receive focus', () => {
        const button = document.getElementById('test-button');

        button.focus();

        expect(document.activeElement).toBe(button);
    });
});