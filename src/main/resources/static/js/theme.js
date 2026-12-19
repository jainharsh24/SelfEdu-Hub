(function () {
    const STORAGE_KEY = 'selfedu-theme';
    const DEFAULT_THEME = 'day';

    function getStoredTheme() {
        try {
            const saved = window.localStorage.getItem(STORAGE_KEY);
            return saved === 'night' || saved === 'day' ? saved : DEFAULT_THEME;
        } catch (err) {
            return DEFAULT_THEME;
        }
    }

    function updateToggleButtons(theme) {
        const isNight = theme === 'night';
        document.querySelectorAll('[data-theme-toggle]').forEach(button => {
            button.setAttribute('aria-pressed', String(isNight));
            button.setAttribute('title', isNight ? 'Switch to soft day theme' : 'Switch to night theme');
            const label = button.querySelector('.theme-toggle-label');
            const icon = button.querySelector('.theme-toggle-icon');
            if (label) {
                label.textContent = isNight ? 'Day' : 'Night';
            }
            if (icon) {
                icon.textContent = isNight ? '☀' : '☾';
            }
        });
    }

    function applyTheme(theme, persist = false) {
        const next = theme === 'night' ? 'night' : 'day';
        document.documentElement.setAttribute('data-theme', next);
        if (persist) {
            try {
                window.localStorage.setItem(STORAGE_KEY, next);
            } catch (err) {
                // Ignore storage errors (private mode, blocked storage)
            }
        }
        updateToggleButtons(next);
        window.dispatchEvent(new CustomEvent('themechange', { detail: { theme: next } }));
    }

    function toggleTheme() {
        const current = document.documentElement.getAttribute('data-theme') || getStoredTheme();
        applyTheme(current === 'night' ? 'day' : 'night', true);
    }

    const initialTheme = getStoredTheme();
    document.documentElement.setAttribute('data-theme', initialTheme);

    document.addEventListener('DOMContentLoaded', () => {
        updateToggleButtons(document.documentElement.getAttribute('data-theme') || initialTheme);
    });

    document.addEventListener('click', event => {
        const button = event.target.closest('[data-theme-toggle]');
        if (!button) {
            return;
        }
        toggleTheme();
    });

    window.ThemeToggle = {
        get: () => document.documentElement.getAttribute('data-theme') || DEFAULT_THEME,
        set: (theme) => applyTheme(theme, true),
        toggle: toggleTheme
    };
})();
