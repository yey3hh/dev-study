import { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom"
import { getPostDetail } from "../api/postApi";
import "../styles/PostDetailPage.css"

const PostDetailPage = () => {
    const { postNo } = useParams();
    const [post, setPost] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    console.log(postNo);

    useEffect(() => {
        const fetchPostDetail = async () => {
            setLoading(true);
            setError(null);

            try {
                const response = await getPostDetail(postNo);
                setPost(response.data.data);
                console.log(response);
            
            } catch (error) {
                console.error("게시글을 불러오지 못했습니다. : ", error);
                setError("게시글을 불러오지 못했습니다.");
            } finally {
                setLoading(false);
            };
        };

        fetchPostDetail();
    }, [postNo]);

    if (loading) {
        return <div>로딩 중...</div>
    }
    if (error) {
        return <div>{error}</div>
    }
    if (!post) {
        return <div>게시글 정보가 없습니다.</div>
    }

    return (
        <div className="detail-container">
            <div>
                {/* 뒤로가는 이모티콘? < 이거 쓰고 싶음 ㅋ 뭔지 알지 */}
                <Link
                    className="detail-back"
                    to={"/"}
                    aria-label="목록으로 돌아가기"
                >
                    <svg
                        width="24"
                        height="24"
                        viewBox="0 0 24 24"
                        fill="none"
                        stroke="currentColor"
                        strokeWidth="2"
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        aria-hidden="true"
                    >
                        <path d="M15 18L9 12L15 6" />
                    </svg>
                </Link>
            </div>
            <div className="detail-card">
                <div className="detail-image">
                    <img 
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
                </div>
                <div className="detail-info">
                    <Link 
                        className="detail-edit"
                        to={`/posts/${post.postNo}/edit`}>
                            edit
                    </Link>

                    <div className="detail-source">
                        <p>{post.sourceUrl}</p>
                    </div>

                    <div>
                        <h1>{post.title}</h1>
                        <p>{post.content}</p>
                        <p>{post.nickname}</p>
                    </div>

                    <div className="detail-date">
                        <p>{post.createdAt}</p>
                        <p>{post.updatedAt}</p>
                    </div>
                </div>
            </div>
        </div>
    )
}

export default PostDetailPage
