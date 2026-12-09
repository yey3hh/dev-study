import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom';
import { getPostList } from '../api/postApi';
import "../styles/PostListPage.css"
{/*
    useState : 서버에서 받아온 게시글 목록을 저장
    useEffect : 페이지에 처음 들어왔을 때 API 호출
    async/await : 서버 응답이 올 때까지 기다리기
    map() : 게시글 배열을 하나씩 화면에 출력
*/}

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
        <div className='list-container'>
            <header className='list-header'>
                <h1 className='list-logo'>MOOD Archive</h1>

                <Link className='list-create' to={`/posts/new`}>
                    + Create
                </Link>
            </header>
            <div className='masonry-container'>
                {postList.map((post) => (
                    /*<p key={post.postNo}>{post.postNo}</p>*/
                    <Link 
                        key={post.postNo}
                        to={`/posts/${post.postNo}`}>
                        <img 
                            className='masonry-image'
                            src={
                                post.imageUrl
                                    ? `${import.meta.env.VITE_SERVER_URL}${post.imageUrl}`
                                    : '/fuckinn.jpg'
                                }
                            alt={`게시글 ${post.postNo} 이미지`}
                            onError={(e) => {
                                if (!e.currentTarget.src.endsWith('/fuckinn.jpg')) {
                                    e.currentTarget.src = '/fuckinn.jpg'
                                }
                            }}
                        />
                        {/*
                            - 삼항 연산자 → 이미지 주소가 없는 경우 처리
                            - onError → 이미지 주소는 있지만 로딩에 실패한 경우 처리
                            onError	이미지 로딩 실패 시 발생하는 이벤트
                            e	발생한 이벤트 객체
                            e.currentTarget	이벤트 핸들러가 등록된 img 요소
                            .src	해당 이미지의 주소
                            - endsWith() : 문자열이 특정 문자열로 끝나는지 확인
                            - ! : 조건의 결과를 반대로 변경
                        */}
                    </Link>
                ))}
            </div>
        </div>
    )
}

export default PostListPage
