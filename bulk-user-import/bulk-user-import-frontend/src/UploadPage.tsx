import React, { useState } from "react";

export const UploadPage: React.FC = () => {
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [isUploading, setIsUploading] = useState(false);
  const [users, setUsers] = useState<any[]>([]);

  const handleFileChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    setMessage(null);
    setError(null);

    const file = event.target.files?.[0] || null;
    setSelectedFile(file);
  };

  const handleUpload = async () => {
    if (!selectedFile) {
      setError("Please select a file first.");
      return;
    }

    setIsUploading(true);
    setMessage(null);
    setError(null);

    try {
      const formData = new FormData();
      // IMPORTANT: the key "file" must match @RequestParam("file") in backend
      formData.append("file", selectedFile);

      const response = await fetch("http://localhost:8080/api/upload", {
        method: "POST",
        body: formData,
      });

      if (!response.ok) {
        const text = await response.text();
        throw new Error(text || "Upload failed");
      }

      const data = await response.json();
      setMessage(data.message || "File uploaded successfully.");
    } catch (err: any) {
      setError(err.message || "Something went wrong.");
    } finally {
      setIsUploading(false);
    }
  };

  const handleLoadUsers = async () => {
    setError(null);
    setMessage(null);

    try {
      const response = await fetch("http://localhost:8080/api/users");
      if (!response.ok) {
        throw new Error("Failed to load users");
      }
      const data = await response.json();
      setUsers(data);
      setMessage(`Loaded ${data.length} users.`);
    } catch (err: any) {
      setError(err.message || "Could not load users.");
    }
  };

  return (
    <div style={{ maxWidth: 600, margin: "2rem auto", fontFamily: "sans-serif" }}>
      <h1>Bulk User Import</h1>

      <div style={{ marginBottom: "1rem" }}>
        <input
          type="file"
          accept=".csv"
          onChange={handleFileChange}
        />
      </div>

      <div style={{ marginBottom: "1rem" }}>
        <button onClick={handleUpload} disabled={!selectedFile || isUploading}>
          {isUploading ? "Uploading..." : "Upload CSV"}
        </button>
      </div>

      <div style={{ marginBottom: "1rem" }}>
        <button onClick={handleLoadUsers}>
          Load Imported Users
        </button>
      </div>

      {message && (
        <div style={{ color: "green", marginBottom: "1rem" }}>{message}</div>
      )}
      {error && (
        <div style={{ color: "red", marginBottom: "1rem" }}>{error}</div>
      )}

      {users.length > 0 && (
        <table
          style={{
            width: "100%",
            borderCollapse: "collapse",
            marginTop: "1rem",
          }}
        >
          <thead>
            <tr>
              <th style={{ border: "1px solid #ccc", padding: "4px" }}>ID</th>
              <th style={{ border: "1px solid #ccc", padding: "4px" }}>First Name</th>
              <th style={{ border: "1px solid #ccc", padding: "4px" }}>Last Name</th>
              <th style={{ border: "1px solid #ccc", padding: "4px" }}>Email</th>
            </tr>
          </thead>
          <tbody>
            {users.map((u, index) => (
              <tr key={index}>
                <td style={{ border: "1px solid #ccc", padding: "4px" }}>{u.id}</td>
                <td style={{ border: "1px solid #ccc", padding: "4px" }}>{u.firstName}</td>
                <td style={{ border: "1px solid #ccc", padding: "4px" }}>{u.lastName}</td>
                <td style={{ border: "1px solid #ccc", padding: "4px" }}>{u.email}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
};
