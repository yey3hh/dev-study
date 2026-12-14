import { useState, useEffect } from "react"
import { Link, useNavigate, useParams } from "react-router-dom";
import { updatePost, getPostDetail } from "../api/postApi";
import "../styles/PostCreatePage.css"

const PostEditPage = () => {
    const [formData, setFormData] = useState({
        title: "",
        content: "",
        sourceUrl: "",
        file: null
    });

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [submitting, setSubmitting] = useState(false);
    const [existingImageUrl, setExistingImageUrl] = useState(null);
    const [fetchError, setFetchError] = useState(null);
    const { postNo } = useParams();

    // 기존 이미지 부르기
    useEffect(() => {
        const fetchPostDetail = async () => {
            setLoading(true);
            setFetchError(null);

            try {
                const response = await getPostDetail(postNo);
                const post = response.data.data;

                setFormData({
                    title: post.title,
                    content: post.content,
                    sourceUrl: post.sourceUrl ?? "",
                    file: null
                });

                setExistingImageUrl(post.imageUrl);

            } catch (error) {
                console.error("게시글을 불러오지 못했습니다. : ", error);
                setFetchError("게시글을 불러오지 못했습니다.");
            } finally {
                setLoading(false);
            };
        };

        fetchPostDetail();
    }, [postNo]);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData(prev => ({
            ...prev,
            [name]: value
        }));
        if (error) {
            setError(null);
        }
    };

    // 이미지 파일 선택 이벤트
    const handleFileChange = (e) => {
        const file = e.target.files[0] || null;
        setFormData(prev => ({
            ...prev,
            file: file
        }));
        if (error) {
            setError(null);
        }
    };

    const [previewUrl, setPreviewUrl] = useState(null);

    useEffect(() => {
        if (!formData.file) {
            setPreviewUrl(null);
            return;
        }

        const url = URL.createObjectURL(formData.file);
        setPreviewUrl(url);

        return () => {
            URL.revokeObjectURL(url);
        };
    }, [formData.file]);

    const navigate = useNavigate();

    const handleSubmit = async (e) => {
        e.preventDefault();

        if(loading || submitting) return;

        setError(null);
        setSubmitting(true);

        try {
            const { file, ...post } = formData;
            const response = await updatePost(postNo, post, file);

            if (response.data.success) {
                alert("포스트가 수정되었습니다.");
                navigate(`/posts/${response.data.data.postNo}`);
            } else {
                setError("포스트 수정에 실패하였습니다.");
            }
        } catch (error) {
            console.error("수정에 실패하였습니다. : ", error);
            setError(
                error.response?.data?.message
                || "수정에 실패하였습니다.")
        } finally {
            setSubmitting(false);
        }
    }

    // 기존 게시글을 불러오지 못했는데 수정 폼이 나타나면 안되므로 아래와 같이 작성
    /* 
        조회용 useEffect 안에서 setError(null) 대신 setFetchError(null)을 사용하고, catch에서도 setFetchError로 오류를 저장 
        조회 실패와 수정 실패를 분리해야 수정 요청에 실패하더라도 입력 폼이 유지
    */
    if (loading) {
        return <p>게시글을 불러오는 중입니다.</p>;
    }

    if (fetchError) {
        return (
            <div>
                <p>{fetchError}</p>
                <Link to="/">목록으로 돌아가기</Link>
            </div>
        );
    }

    return (
        <div className="create-container">
            <form onSubmit={handleSubmit}>
                <div className="create-header">
                    {/* 뒤로 가기 */}
                    <Link
                        className="detail-back"
                        to={`/posts/${postNo}`}
                        aria-label="상세 페이지로 돌아가기"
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
                    {/* 페이지 제목 */}
                    <h1>Edit a post</h1>
                    {/* 등록 버튼 */}
                    <button type="submit" disabled={submitting}>
                        {submitting  ? "Saving..." : "Save"}
                    </button>

                </div>

                {error && <p className="create-error">{error}</p>}

                <div className="create-card">
                    <div className="create-image">
                        <label htmlFor="file" className="file-upload-label">
                            Change image
                        </label>
                        {/* 이미지 파일 선택 */}
                        <input 
                            id="file"
                            className="file-upload-input"
                            type="file" 
                            name="file"
                            accept=".jpg, .jpeg, .png"
                            onChange={handleFileChange}
                        />
                        {/* 이미지 미리보기 */}
                            <img
                                className="create-preview"
                                src={
                                    previewUrl ||
                                    (
                                        existingImageUrl
                                        ? `${import.meta.env.VITE_SERVER_URL}${existingImageUrl}`
                                        : "/fuckinn.jpg"
                                    )
                                }                       
                                alt="이미지 미리보기"
                                onError={e => {
                                    if (!e.currentTarget.src.endsWith("/fuckinn.jpg")) {
                                        e.currentTarget.src = "/fuckinn.jpg";
                                    }
                                }}
                            />
                            
                        {/* 이미지 형식 및 용량 안내 */}
                        <p>JPG, JPEG, PNG · 최대 10MB</p>
                    </div>
                    <div className="create-info">
                        {/* 제목 */}
                        <label htmlFor="title">title</label>
                        <input 
                            id="title"
                            type="text" 
                            name="title"
                            value={formData.title}
                            onChange={handleChange}
                            maxLength={50}
                            placeholder="Add a title"
                            required
                        />
                        {/* 내용 */}
                        <label htmlFor="content">Description</label>
                        <textarea 
                            id="content"
                            name="content"
                            value={formData.content}
                            onChange={handleChange}
                            placeholder="Tell us about your post"
                            required
                        />
                        {/* 출처 URL */}
                        <label htmlFor="sourceUrl">Source URL</label>
                        <input 
                            id="sourceUrl"
                            type="text" 
                            name="sourceUrl"
                            value={formData.sourceUrl}
                            onChange={handleChange}
                            placeholder="Add a link"
                            maxLength={2048}
                        />
                    </div>
                </div>
            </form>
        </div>
    )
}

export default PostEditPage
