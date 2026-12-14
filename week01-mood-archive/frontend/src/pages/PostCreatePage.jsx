import { useState, useEffect } from "react"
import { Link, useNavigate } from "react-router-dom";
import { createPost } from "../api/postApi";
import "../styles/PostCreatePage.css"

const PostCreatePage = () => {
    const [formData, setFormData] = useState({
        title: "",
        content: "",
        sourceUrl: "",
        file: null
    });

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);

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

        if(loading) return;

        setError(null);
        setLoading(true);

        try {
            const { file, ...post } = formData;
            const response = await createPost(post, file);

            if (response.data.success) {
                alert("포스트가 등록되었습니다.");
                navigate(`/posts/${response.data.data.postNo}`);
            } else {
                setError("포스트 등록에 실패하였습니다.");
            }
        } catch (error) {
            console.error("작성에 실패하였습니다. : ", error);
            setError(
                error.response?.data?.message
                || "작성에 실패하였습니다.")
        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="create-container">
            <form onSubmit={handleSubmit}>
                <div className="create-header">
                    {/* 뒤로 가기 */}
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
                    {/* 페이지 제목 */}
                    <h1>Create a post</h1>
                    {/* 등록 버튼 */}
                    <button type="submit" disabled={loading}>
                        {loading ? "Publishing..." : "Publish"}
                    </button>

                </div>

                {error && <p className="create-error">{error}</p>}

                <div className="create-card">
                    <div className="create-image">
                        <label htmlFor="file" className="file-upload-label">
                            {formData.file ? "Change image" : "Choose an image"}
                        </label>
                        {/* 이미지 파일 선택 */}
                        <input 
                            id="file"
                            className="file-upload-input"
                            type="file" 
                            name="file"
                            accept=".jpg, .jpeg, .png"
                            onChange={handleFileChange}
                            required
                        />
                        {/* 이미지 미리보기 */}
                        {previewUrl? (
                            <img
                                className="create-preview"
                                src={previewUrl}                       
                                alt="이미지 미리보기"
                            />
                        ) : (
                            <p>이미지를 선택하세요.</p>
                        )}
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

export default PostCreatePage
