import { useEffect, useState } from "react";
import { Copy, Trash2, Check, ExternalLink } from "lucide-react";
import apiFetch from "../api";

export default function MyUrls() {
  const [urls, setUrls] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [copiedCode, setCopiedCode] = useState(null);

  useEffect(() => {
    fetchUrls();
  }, []);

  const fetchUrls = async () => {
    try {
      const data = await apiFetch("/my-urls");
      setUrls(data);
    } catch (e) {
      setError(e.data?.message || "Failed to load URLs");
    } finally {
      setLoading(false);
    }
  };

  const handleCopy = (url) => {
    navigator.clipboard.writeText(url);
    setCopiedCode(url);
    setTimeout(() => setCopiedCode(null), 1500);
  };

  const handleDelete = async (code) => {
    if (!window.confirm("Delete this short URL?")) return;
    try {
      await apiFetch(`/urls/${code}`, { method: "DELETE" });
      setUrls((prev) => prev.filter((u) => u.shortCode !== code));
    } catch (e) {
      alert(e.data?.message || "Delete failed");
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-b from-gray-100 to-gray-200 p-6 flex flex-col items-center">
      <div className="w-full max-w-4xl bg-white shadow-xl rounded-2xl p-6 border border-gray-100">
        <h2 className="text-2xl font-bold mb-6 text-center text-gray-800">
          📊 My Shortened URLs
        </h2>

        {loading && <div className="text-center text-gray-600">Loading...</div>}
        {error && <div className="text-red-500 text-center">{error}</div>}

        {!loading && urls.length === 0 && (
          <div className="text-center text-gray-500">No URLs found. Try shortening one!</div>
        )}

        <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {urls.map((u) => (
            <div
              key={u.shortCode}
              className="border rounded-xl p-4 shadow-sm hover:shadow-md bg-gray-50 transition"
            >
              <div className="flex justify-between items-center">
                <a
                  href={u.shortUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="text-blue-600 font-semibold hover:underline break-all"
                >
                  {u.shortUrl}
                </a>
                <button
                  onClick={() => handleCopy(u.shortUrl)}
                  className="text-gray-500 hover:text-gray-800 ml-2"
                  title="Copy"
                >
                  {copiedCode === u.shortUrl ? (
                    <Check size={18} color="green" />
                  ) : (
                    <Copy size={18} />
                  )}
                </button>
              </div>

              <div className="mt-2 text-sm text-gray-600 break-all">
                {u.originalUrl}
              </div>

              {u.createdAt && (
                <div className="mt-1 text-xs text-gray-400">
                  Created on: {new Date(u.createdAt).toLocaleDateString()}
                </div>
              )}

              <div className="mt-3 flex justify-end space-x-2">
                <a
                  href={u.shortUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="text-blue-500 hover:text-blue-700"
                  title="Open"
                >
                  <ExternalLink size={18} />
                </a>
                <button
                  onClick={() => handleDelete(u.shortCode)}
                  className="text-red-500 hover:text-red-700"
                  title="Delete"
                >
                  <Trash2 size={18} />
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
