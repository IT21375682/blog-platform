import { useForm } from "react-hook-form";
import { useAuth } from "../state/AuthContext";
import { useNavigate, Link } from "react-router-dom";

type Form = { email: string; password: string; name: string };

export default function RegisterPage() {
  const { register, handleSubmit } = useForm<Form>();
  const { register: doRegister } = useAuth();
  const nav = useNavigate();

  return (
    <div className="card">
      <h2>Register</h2>
      <form onSubmit={handleSubmit(async (v) => { await doRegister(v.email, v.password, v.name); nav("/"); })} className="stack">
        <input placeholder="Name" {...register("name", { required: true })} />
        <input placeholder="Email" {...register("email", { required: true })} />
        <input placeholder="Password" type="password" {...register("password", { required: true, minLength: 6 })} />
        <button type="submit">Create account</button>
      </form>
      <p>Already have an account? <Link to="/login">Login</Link></p>
    </div>
  );
}
