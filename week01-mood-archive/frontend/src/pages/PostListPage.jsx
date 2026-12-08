import { useEffect, useState } from 'react'
import { getPostList } from '../api/postApi';
/*
    useState : 서버에서 받아온 게시글 목록을 저장
    useEffect : 페이지에 처음 들어왔을 때 API 호출
    async/await : 서버 응답이 올 때까지 기다리기
    map() : 게시글 배열을 하나씩 화면에 출력
*/

const PostListPage = () => {
    const [postList, setPostList] = useState([]);

    useEffect(() => {
        const fetchPosts = async () => {
            const response = await getPostList();
            setPostList(response.data.data.content);
            console.log(response);
        };

        fetchPosts();
    }, []);

    return (
        <div>
            {postList.map((post) => (
                <p key={post.postNo}>{post.postNo}</p>
            ))}
        </div>
    )
}

export default PostListPage
