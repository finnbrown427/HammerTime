/**
 * @jest-environment jsdom
 */

let proceedToStream;

beforeEach(() => {
    document.body.innerHTML =
        '<button id="proceedToStream" type="submit">Start Streaming</button>'

    // Import the function
    const avCheckModule = require('../../../../../../../../main/resources/static/javascript/avCheck');
    proceedToStream = avCheckModule.proceedToStream;
});

test('proceed to stream with correct href', () => {
    const location = new URL('https://www.example.com')
    location.assign = jest.fn()
    location.replace = jest.fn()
    location.reload = jest.fn()

    delete window.location
    window.location = location


    proceedToStream();

    expect(window.location.href).toEqual("http://localhost/"
    );
});