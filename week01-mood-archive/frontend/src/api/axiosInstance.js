import axios from 'axios';

const axiosInstance = axios.create({
    // baseURL 설정
    baseURL: import.meta.env.VITE_API_BASE_URL,
    // timeout 설정
    timeout: 10000
});

export default axiosInstance;