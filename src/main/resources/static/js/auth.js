// 공통 인증 헬퍼 — 토큰 저장/첨부/리다이렉트
(function (global) {
    const TOKEN_KEY = 'accessToken';

    function getToken() {
        return localStorage.getItem(TOKEN_KEY);
    }

    function setToken(token) {
        localStorage.setItem(TOKEN_KEY, token);
    }

    function clearToken() {
        localStorage.removeItem(TOKEN_KEY);
    }

    function decodePayload(token) {
        try {
            const payload = token.split('.')[1];
            const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
            const json = decodeURIComponent(atob(base64).split('').map(c =>
                '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)
            ).join(''));
            return JSON.parse(json);
        } catch {
            return null;
        }
    }

    function currentUser() {
        const token = getToken();
        if (!token) return null;
        const payload = decodePayload(token);
        if (!payload) return null;
        if (payload.exp && payload.exp * 1000 < Date.now()) {
            clearToken();
            return null;
        }
        return {
            id: payload.sub,
            name: payload.name,
            email: payload.email,
            role: payload.role,
            storeId: payload.storeId ?? null,
        };
    }

    function isManager() {
        const u = currentUser();
        return !!u && u.role === 'ADMIN' && u.storeId != null;
    }

    function requireLogin(redirect = '/login.html') {
        if (!currentUser()) {
            const back = encodeURIComponent(location.pathname + location.search);
            location.href = `${redirect}?back=${back}`;
            return false;
        }
        return true;
    }

    function requireManager(redirect = '/') {
        if (!requireLogin()) return false;
        if (!isManager()) {
            alert('관리자 권한이 필요합니다.');
            location.href = redirect;
            return false;
        }
        return true;
    }

    // 인증이 포함된 fetch 래퍼.
    // 401 → 로그인 페이지로, 403 → 호출자에게 에러 전달
    async function authFetch(url, options = {}) {
        const token = getToken();
        const headers = new Headers(options.headers || {});
        if (token) headers.set('Authorization', `Bearer ${token}`);
        const res = await fetch(url, { ...options, headers });
        if (res.status === 401) {
            clearToken();
            const back = encodeURIComponent(location.pathname + location.search);
            location.href = `/login.html?back=${back}`;
            return Promise.reject(new Error('Unauthorized'));
        }
        return res;
    }

    async function logout() {
        clearToken();
        location.href = '/';
    }

    global.Auth = {
        getToken,
        setToken,
        clearToken,
        currentUser,
        isManager,
        requireLogin,
        requireManager,
        authFetch,
        logout,
    };
})(window);
