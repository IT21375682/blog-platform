import { useQuery } from "@tanstack/react-query";
import { api } from "../utils/api";
import { Link } from "react-router-dom";

type Post = { id: string; slug: string; title: string; tags: string[]; status: string };
type Page<T> = { content: T[] };

export default function PostsPage() {
  const { data } = useQuery({
    queryKey: ["posts"],
    queryFn: async () => (await api.get<Page<Post>>("/api/posts?page=0&size=20")).data,
  });

  return (
    <div className="card">
      <h2>Posts show</h2>
      <ul>
        {data?.content?.map((p) => (
          <li key={p.id}>
            <Link to={`/posts/${p.slug}`}>{p.title}</Link>
            {p.tags?.length ? <small> — {p.tags.join(", ")}</small> : null}
          </li>
        ))}
      </ul>
    </div>
  );
}
