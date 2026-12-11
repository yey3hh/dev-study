import { useCallback, useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom';
import { getPostList } from '../api/postApi';
import { Search } from "lucide-react";
import "../styles/PostListPage.css"
import Sidebar from '../components/Sidebar';
{/*
    useState : 서버에서 받아온 게시글 목록을 저장
    useEffect : 페이지에 처음 들어왔을 때 API 호출
    async/await : 서버 응답이 올 때까지 기다리기
    map() : 게시글 배열을 하나씩 화면에 출력
*/}

const PostListPage = () => {
    const [postList, setPostList] = useState([]);
    const [error, setError] = useState(null);
    const [loading, setLoading] = useState(true);

    const [page, setPage] = useState(0);
    const [hasMore, setHasMore] = useState(true);
    const [loadingMore, setLoadingMore] = useState(false);
    const [loadMoreError, setLoadMoreError] = useState(null);

    // 스크롤 감지용
    const observerRef = useRef(null);

    // 추가 조회 중복 요청 방지용
    const isFetchingRef = useRef(false);

    useEffect(() => {
        const fetchPosts = async () => {

            setLoading(true);
            setError(null);

            try {
                const response = await getPostList();
                if (response.data.success) {
                    setPostList(response.data.data.content);
                    console.log(response);
                    setHasMore(!response.data.data.last);
                    setPage(response.data.data.number);
                } else {
                    setError("게시글을 불러오지 못했습니다.");
                }
            } catch (error) {
                console.error("게시글을 불러오지 못했습니다. : ", error);
                setError("게시글을 불러오지 못했습니다.")
            } finally {
                setLoading(false);
            }
        };

        fetchPosts();
    }, []);

    const fetchMorePosts = useCallback(async () => {
        if(
            loading || 
            loadingMore || 
            !hasMore || 
            error || 
            isFetchingRef.current
        ) return;

        isFetchingRef.current = true;
        setLoadingMore(true);
        setLoadMoreError(null);

        try {
            const response = await getPostList(page + 1);

            if (response.data.success) {
                setPostList(prev => [
                    ...prev,
                    ...response.data.data.content
                ]);

                setHasMore(!response.data.data.last);
                setPage(response.data.data.number);
            } else {
                console.error("추가 게시글 조회에 실패했습니다.");
                setLoadMoreError("추가 게시글을 불러오지 못했습니다.");
            }
        } catch (error) {
            console.error("추가 게시글 조회에 실패했습니다.", error);
            setLoadMoreError("추가 게시글을 불러오지 못했습니다.")
        } finally {
            isFetchingRef.current = false;
            setLoadingMore(false);
        }
    }, [loading, loadingMore, hasMore, error, page]);

    useEffect(() => {
        /*
            observerRef.current	: 감지할 실제 DOM 요소
            new IntersectionObserver() : 요소를 감지하는 객체 생성
            entries	: 감지 대상의 교차 상태 정보
            isIntersecting : 감지 대상이 관찰 영역과 겹치는지 확인
            threshold: 0.1 : 감지 대상의 10% 교차를 알림 기준으로 설정
            observe(target) : 대상 감지 시작
            disconnect() : 감지 종료
        */
        const target = observerRef.current;

        if (!target || loading || loadingMore || !hasMore || error || loadMoreError) {
            return;
        }

        const observer = new IntersectionObserver(
            (entries) => {
                if (entries[0].isIntersecting) {
                    fetchMorePosts();
                }
            },
            {
                threshold: 0.1
            }
        );

        observer.observe(target);

        return () => {
            observer.disconnect();
        }
    }, [fetchMorePosts, loading, loadingMore, hasMore, error, loadMoreError]);


    return (
        <div className='list-container'>
            <Sidebar />
            <header className='list-header'>
                <div className='list-search'>
                    <Search />
                    <input 
                        type="text" 
                        placeholder='Search your mood...' 
                        aria-label='Search posts'
                    />
                </div>
            </header>
            {loading ? (
                <p className="list-status">게시글을 불러오는 중입니다.</p>
            ) : error ? (
                <p className="list-status list-error">{error}</p>
            ) : postList.length === 0 ? (
                <p className="list-status">등록된 게시글이 없습니다.</p>
            ) : (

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
            )}

            {loadMoreError && !loadingMore && (
                <div className='load-more-error'>
                    <p>{loadMoreError}</p>

                    <button onClick={fetchMorePosts}>
                        다시 시도
                    </button>
                </div>
            )}

            {loadingMore && (
                <p className="list-status">
                    게시글을 더 불러오는 중입니다.
                </p>
            )}
            <div ref={observerRef} style={{ height: "20px" }} />
        </div>
    )
}

export default PostListPage
