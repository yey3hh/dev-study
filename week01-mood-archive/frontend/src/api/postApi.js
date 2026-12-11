import axiosInstance from './axiosInstance';

export const getPostList = (page = 0, size = 12) => {
    // GET 요청
    return axiosInstance.get('/posts', {
        params: {page, size}
    });
};

export const getPostDetail = (postNo) => {
    // GET 요청
    return axiosInstance.get(`/posts/${postNo}`);
};

export const createPost = (post, file) => {
    const formData = new FormData();
    formData.append("post", new Blob(
        [JSON.stringify(post)],
        { type: "application/json" }
    ));

    formData.append("file", file);

    {/*
        우리가 필요한 Axios의 POST 요청 구조 : axiosInstance.post(url, data);    
    */}
    return axiosInstance.post('/posts', formData);
};

export const updatePost = (postNo, post, file) => {
    const formData = new FormData();
    formData.append("post", new Blob(
        [JSON.stringify(post)],
        { type: "application/json" }
    ));

    if (file != null) {
        formData.append("file", file);
    }

    return axiosInstance.put(`/posts/${postNo}`, formData);
};

export const deletePost = (postNo) => {
    return axiosInstance.delete(`/posts/${postNo}`);
};