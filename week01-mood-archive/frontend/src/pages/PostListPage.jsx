import { useCallback, useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom';
import { getPostList } from '../api/postApi';
import { Search } from "lucide-react";
import "../styles/PostListPage.css"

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

    // 추가 게시글 조회 및 중복 요청 방지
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

        const target = observerRef.current;
        
        if (!target || loading || loadingMore || !hasMore || error || loadMoreError) {
            return;
        }
        
        // 추가 게시글 조회를 위한 스크롤 감지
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
                        <Link 
                            key={post.postNo}
                            to={`/posts/${post.postNo}`}>
                            <img 
                                className='masonry-image'
                                src={
                                    post.imageUrl
                                        ? `${import.meta.env.VITE_SERVER_URL}${post.imageUrl}`
                                        : '/fallback.jpg'
                                    }
                                alt={`게시글 ${post.postNo} 이미지`}
                                // 이미지 로딩 실패 시 기본 이미지 적용
                                onError={(e) => {
                                    if (!e.currentTarget.src.endsWith('/fallback.jpg')) {
                                        e.currentTarget.src = '/fallback.jpg'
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
