import { useEffect } from "react";
import { getPostList } from "./api/postApi";
import "./App.css";

function App() {
  useEffect(() => {
    const fetchPosts = async () => {
      try {
        const response = await getPostList();
        console.log(response.data);
      } catch (error) {
        console.error("포스트 목록 조회 실패:", error);
      }
    };

    fetchPosts();
  }, []);

  return (
    <div>
      <h1>Mood Archive</h1>
    </div>
  );
}

export default App;
