import api from "./axiosConfig";

interface LoginResponse {
    token: string;
    username: string;
}

export const loginUser = async(username: string, password: string) => {
        const response = await api.post<LoginResponse>('/auth/login', {username, password});

        if(response.data.token){
            localStorage.setItem('token', response.data.token);
            localStorage.setItem('username', response.data.username);
        }
        return response.data;
};

export const registerUser = async (username: string, password: string) => {
        const response = await api.post<LoginResponse>('/auth/register', { username, password });
        if (response.data.token) {
            localStorage.setItem('token', response.data.token);
            localStorage.setItem('username', response.data.username);
        }
        return response.data;
};

export const logoutUser = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    window.location.href = '/login';
};