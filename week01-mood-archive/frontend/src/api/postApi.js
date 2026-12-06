import axiosInstance from './axiosInstance';

export const getPostList = (page = 0, size = 12) => {
    // GET 요청
    return axiosInstance.get('/posts', {
        params: {page, size}
    });
};