import { useForm } from "react-hook-form";
import { api } from "../utils/api";
import { useNavigate } from "react-router-dom";

type Form = { title: string; contentHtml: string; tags: string; status: "DRAFT" | "PUBLISHED" };

export default function NewPostPage() {
  const { register, handleSubmit } = useForm<Form>({ defaultValues: { status: "PUBLISHED" } });
  const nav = useNavigate();

  return (
    <div className="card">
      <h2>New Post</h2>
      <form className="stack" onSubmit={handleSubmit(async (v) => {
        const tags = v.tags ? v.tags.split(",").map(s => s.trim()).filter(Boolean) : [];
        const { data } = await api.post("/api/posts", { title: v.title, contentHtml: v.contentHtml, tags, status: v.status });
        nav(`/posts/${data.slug}`);
      })}>
        <input placeholder="Title" {...register("title", { required: true })} />
        <textarea placeholder="HTML content" rows={10} {...register("contentHtml", { required: true })} />
        <input placeholder="Tags (comma separated)" {...register("tags")} />
        <div className="row">
          <label><input type="radio" value="DRAFT" {...register("status")} /> Draft</label>
          <label><input type="radio" value="PUBLISHED" {...register("status")} /> Publish</label>
        </div>
        <button type="submit">Create</button>
      </form>
    </div>
  );
}
