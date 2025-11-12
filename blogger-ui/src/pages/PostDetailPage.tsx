import { useParams, Link } from "react-router-dom";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { api } from "../utils/api";
import { useForm } from "react-hook-form";
import { useAuth } from "../state/AuthContext";
import { useEffect, useState } from "react";
import { connectComments } from "../utils/ws";

type Post = { id: string; title: string; contentHtml: string; slug: string };
type Comment = { id: string; content: string; createdAt: string; authorId: string };
type CommentsPage = { content: Comment[] };
type Form = { content: string };

export default function PostDetailPage() {
  const { slug = "" } = useParams();
  const qc = useQueryClient();
  const { isAuthed } = useAuth();

  const { data: post } = useQuery({
    queryKey: ["post", slug],
    queryFn: async () => (await api.get<Post>(`/api/posts/${slug}`)).data,
  });

  const { data: commentsPage } = useQuery({
    queryKey: ["comments", post?.id],
    enabled: !!post?.id,
    queryFn: async () => (await api.get<CommentsPage>(`/api/comments/post/${post!.id}?page=0&size=50`)).data,
  });

  // Local list that can be updated live
  const [comments, setComments] = useState<Comment[]>([]);
  useEffect(() => {
    setComments(commentsPage?.content || []);
  }, [commentsPage?.content]);

  // Subscribe once we know post.id
  useEffect(() => {
    if (!post?.id) return;
    const disconnect = connectComments(post.id, (c: Comment) => {
      setComments((prev) => [...prev, c]); // append at end
    });
    return disconnect;
  }, [post?.id]);

  const { register, handleSubmit, reset } = useForm<Form>();
  const addComment = useMutation({
    mutationFn: async (v: Form) => (await api.post(`/api/comments`, { postId: post!.id, content: v.content })).data,
    onSuccess: () => { reset(); /* server broadcast will add it live */ },
  });

  if (!post) return <div className="card">Loading…</div>;

  return (
    <div className="stack">
      <div className="card">
        <h2>{post.title}</h2>
        <div dangerouslySetInnerHTML={{ __html: post.contentHtml }} />
      </div>

      <div className="card">
        <h3>Comments</h3>
        <ul>
          {comments.map((c) => (
            <li key={c.id}><small>{new Date(c.createdAt).toLocaleString()}</small><br />{c.content}</li>
          ))}
        </ul>

        {isAuthed ? (
          <form onSubmit={handleSubmit((v) => addComment.mutate(v))} className="row">
            <input placeholder="Write a comment" {...register("content", { required: true })} />
            <button type="submit" disabled={addComment.isPending}>Send</button>
          </form>
        ) : (
          <p><Link to="/login">Login</Link> to comment</p>
        )}
      </div>
    </div>
  );
}
