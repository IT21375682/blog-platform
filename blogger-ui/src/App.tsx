import { Navigate, Route, Routes, Link } from "react-router-dom";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import PostsPage from "./pages/PostsPage";
import PostDetailPage from "./pages/PostDetailPage";
import NewPostPage from "./pages/NewPostPage";
import { useAuth } from "./state/AuthContext";
import type { JSX } from "react";

function PrivateRoute({ children }: { children: JSX.Element }) {
  const { isAuthed } = useAuth();
  return isAuthed ? children : <Navigate to="/login" replace />;
}

export default function App() {
  const { isAuthed, logout } = useAuth();

  return (
    <div className="layout">
      <header className="header">
        <a href="/" className="brand">Blogger</a>
        <nav className="row">
          <Link to="/">Posts</Link>
          <Link to="/new">New Post</Link>
          <span style={{flex:1}} />
          {isAuthed ? (
            <button onClick={logout} style={{width: "auto"}}>Logout</button>
          ) : (
            <>
              <Link to="/login">Login</Link>
              <Link to="/register">Register</Link>
            </>
          )}
        </nav>
      </header>

      <main className="main">
        <Routes>
          <Route path="/" element={<PostsPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/posts/:slug" element={<PostDetailPage />} />
          <Route
            path="/new"
            element={
              <PrivateRoute>
                <NewPostPage />
              </PrivateRoute>
            }
          />
        </Routes>
      </main>
    </div>
  );
}
