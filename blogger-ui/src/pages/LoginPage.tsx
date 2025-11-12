import { useForm } from "react-hook-form";
import { useAuth } from "../state/AuthContext";
import { useNavigate, Link } from "react-router-dom";

type Form = { email: string; password: string };

export default function LoginPage() {
  const { register, handleSubmit } = useForm<Form>();
  const { login } = useAuth();
  const nav = useNavigate();

  return (
    <div className="card">
      <h2>Login</h2>
      <form onSubmit={handleSubmit(async (v) => { await login(v.email, v.password); nav("/"); })} className="stack">
        <input placeholder="Email" {...register("email", { required: true })} />
        <input placeholder="Password" type="password" {...register("password", { required: true })} />
        <button type="submit">Sign in</button>
      </form>
      <p>No account? <Link to="/register">Register</Link></p>
    </div>
  );
}
