/**
 * @jest-environment jsdom
 */

document.body.innerHTML = `
  <ul class="nav-tabs">
    <li><a class="nav-link" href="#tab1">Tab 1</a></li>
    <li><a class="nav-link" href="#tab2">Tab 2</a></li>
  </ul>
  <div id="displayTabs"></div>
`;

global.window = window;
global.document = document;

const {
    makeTabsTabbable,
    initTabs,
} = require('../../../../../../../../main/resources/static/javascript/makeTabsTabbable.js');

describe('U70017 - Tabs tabbable/accessibility', () => {
    beforeEach(() => {
        document.body.innerHTML = `
      <ul class="nav-tabs">
        <li><a class="nav-link" href="#tab1">Tab 1</a></li>
        <li><a class="nav-link" href="#tab2">Tab 2</a></li>
      </ul>
      <div id="displayTabs"></div>
    `;

        jest.clearAllMocks();
        jest.useFakeTimers();
    });

    afterEach(() => {
        document.body.innerHTML = '';
        jest.useRealTimers();
        jest.restoreAllMocks();
        jest.resetModules();
    });

    test('links initially have no tabindex set', () => {
        const links = document.querySelectorAll('.nav-tabs .nav-link');
        expect(links.length).toBe(2);
        links.forEach(link => {
            expect(link.hasAttribute('tabindex')).toBe(false);
        });
    });

    test('makeTabsTabbable sets tabindex="0" on all .nav-tabs .nav-link', () => {
        makeTabsTabbable();

        const links = document.querySelectorAll('.nav-tabs .nav-link');
        expect(links.length).toBe(2);
        links.forEach(link => {
            expect(link.getAttribute('tabindex')).toBe('0');
        });
    });

    test('makeTabsTabbable does nothing (no throw) when there are no .nav-link elements', () => {
        document.body.innerHTML = `<div id="displayTabs"></div>`;
        expect(() => makeTabsTabbable()).not.toThrow();
        expect(document.querySelectorAll('[tabindex="0"]').length).toBe(0);
    });
});
