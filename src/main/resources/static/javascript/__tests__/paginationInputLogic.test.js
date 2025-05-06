const goToPage = require('../paginationUtils');

describe('goToPage', () => {
    let navigateMock;
    let invalidMock;

    beforeEach(() => {
        navigateMock = jest.fn();
        invalidMock = jest.fn();
    });

    test('navigates to a valid different page', () => {
        goToPage({
            page: 2,
            max: 5,
            currentPage: 1,
            baseUrl: '/games?',
            onNavigate: navigateMock,
            onInvalid: invalidMock
        });

        expect(navigateMock).toHaveBeenCalledWith('/games?page=2');
        expect(invalidMock).not.toHaveBeenCalled();
    });

    test('does not navigate to the current page', () => {
        goToPage({
            page: 1,
            max: 5,
            currentPage: 1,
            baseUrl: '/games?',
            onNavigate: navigateMock,
            onInvalid: invalidMock
        });

        expect(navigateMock).not.toHaveBeenCalled();
        expect(invalidMock).not.toHaveBeenCalled();
    });

    test('calls onInvalid for page too low', () => {
        goToPage({
            page: 0,
            max: 5,
            currentPage: 2,
            baseUrl: '/games?',
            onNavigate: navigateMock,
            onInvalid: invalidMock
        });

        expect(navigateMock).not.toHaveBeenCalled();
        expect(invalidMock).toHaveBeenCalledWith(expect.stringContaining('between 1 and 5'));
    });

    test('calls onInvalid for page too high', () => {
        goToPage({
            page: 10,
            max: 5,
            currentPage: 2,
            baseUrl: '/games?',
            onNavigate: navigateMock,
            onInvalid: invalidMock
        });

        expect(navigateMock).not.toHaveBeenCalled();
        expect(invalidMock).toHaveBeenCalledWith(expect.stringContaining('between 1 and 5'));
    });

    test('cleans up query string and adds separator', () => {
        goToPage({
            page: 3,
            max: 10,
            currentPage: 1,
            baseUrl: '/games?category=arcade&page=1',
            onNavigate: navigateMock,
            onInvalid: invalidMock
        });

        expect(navigateMock).toHaveBeenCalledWith('/games?category=arcade&page=3');
    });

    test('appends query if none exists', () => {
        goToPage({
            page: 3,
            max: 10,
            currentPage: 1,
            baseUrl: '/games',
            onNavigate: navigateMock,
            onInvalid: invalidMock
        });

        expect(navigateMock).toHaveBeenCalledWith('/games?page=3');
    });
});
