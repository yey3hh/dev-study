import {BrowserRouter, Routes, Route} from 'react-router-dom';
import PostListPage from './pages/PostListPage';
import PostDetailPage from './pages/PostDetailPage';
import PostCreatePage from './pages/PostCreatePage';
import PostEditPage from './pages/PostEditPage';
import Layout from './components/Layout';
import "./App.css";

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<Layout />}>
          <Route path='/' element={<PostListPage />} />
          <Route path='/posts/:postNo' element={<PostDetailPage />} />
          <Route path='/posts/new' element={<PostCreatePage />} />
          <Route path='/posts/:postNo/edit' element={<PostEditPage />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
