import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import * as z from "zod";
import { useState } from "react";
import apiFetch from "../api";
import { Copy, Check } from "lucide-react";

// ✅ Validation schema
const schema = z.object({
  originalUrl: z.string().url("Enter a valid URL"),
  customAlias: z.string()
    .trim()
    .max(20, "Alias too long (max 20 characters)")
    .optional()
    .or(z.literal("")), // allow empty
});

export default function Shorten() {
  const { register, handleSubmit, formState: { errors } } = useForm({
    resolver: zodResolver(schema),
  });

  const [result, setResult] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [copied, setCopied] = useState(false);

  const onSubmit = async (data) => {
    setLoading(true);
    setError("");
    setResult(null);

    const payload = { ...data };
    if (!payload.customAlias) delete payload.customAlias;

    try {
      const res = await apiFetch("/shorten", {
        method: "POST",
        body: payload,
      });
      setResult(res);
    } catch (e) {
      setError(e.data || e.message || "Shorten failed");
    } finally {
      setLoading(false);
    }
  };

  const handleCopy = () => {
    if (result?.shortUrl) {
      navigator.clipboard.writeText(result.shortUrl);
      setCopied(true);
      setTimeout(() => setCopied(false), 1500);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-b from-gray-100 to-gray-200 p-4">
      <div className="w-full max-w-md bg-white shadow-xl rounded-2xl p-6 border border-gray-100">
        <h2 className="text-2xl font-bold mb-6 text-center text-gray-800">
          🔗 URL Shortener
        </h2>

        {/* Form */}
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          <div>
            <input
              {...register("originalUrl")}
              className="w-full p-3 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
              placeholder="Paste your long URL here"
            />
            {errors.originalUrl && (
              <p className="text-red-500 text-sm mt-1">
                {errors.originalUrl.message}
              </p>
            )}
          </div>

          <div>
            <input
              {...register("customAlias")}
              className="w-full p-3 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
              placeholder="Custom alias (optional)"
            />
            {errors.customAlias && (
              <p className="text-red-500 text-sm mt-1">
                {errors.customAlias.message}
              </p>
            )}
          </div>

          <button
            type="submit"
            className="w-full bg-blue-600 hover:bg-blue-700 text-white font-medium p-3 rounded-lg transition disabled:opacity-60"
            disabled={loading}
          >
            {loading ? "Shortening..." : "Shorten URL"}
          </button>

          {error && (
            <p className="text-red-500 text-sm text-center">{error}</p>
          )}
        </form>

        {/* Result */}
        {result && (
          <div className="mt-6 bg-green-50 border border-green-200 rounded-lg p-4 text-center">
            <p className="text-sm text-gray-600 mb-2">
              Your shortened URL:
            </p>
            <div className="flex items-center justify-center space-x-2">
              <a
                href={result.shortUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="text-blue-600 underline break-all font-medium"
              >
                {result.shortUrl}
              </a>
              <button
                onClick={handleCopy}
                className="text-gray-600 hover:text-gray-800 transition"
                title="Copy to clipboard"
              >
                {copied ? <Check size={18} color="green" /> : <Copy size={18} />}
              </button>
            </div>
            {copied && (
              <p className="text-green-600 text-xs mt-1">Copied!</p>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
