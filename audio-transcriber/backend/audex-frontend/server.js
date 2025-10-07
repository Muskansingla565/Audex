import express from "express";
import multer from "multer";
import cors from "cors";
import fs from "fs";

const app = express();
const PORT = 5000;

// Middleware
app.use(cors());
app.use(express.json());

// Setup Multer for file uploads
const upload = multer({ dest: "uploads/" });

// Upload & Transcribe Route
app.post("/api/transcribe", upload.single("audio"), async (req, res) => {
    try {
        if (!req.file) {
            return res.status(400).json({ error: "No file uploaded" });
        }

        // 🟢 Call Whisper CLI locally (instead of API)
        const { exec } = await import("child_process");

        // Use small model for faster response
        const command = `whisper "${req.file.path}" --model small --language en --output_format txt --output_dir transcripts`;

        exec(command, (error, stdout, stderr) => {
            if (error) {
                console.error("Error running whisper:", stderr);
                return res.status(500).json({ error: "Whisper failed" });
            }

            // Get transcript file
            const transcriptFile = `transcripts/${req.file.filename}.txt`;
            fs.readFile(transcriptFile, "utf8", (err, data) => {
                if (err) {
                    return res.status(500).json({ error: "Transcript read failed" });
                }
                res.json({ transcript: data });
            });
        });
    } catch (err) {
        console.error(err);
        res.status(500).json({ error: "Server error" });
    }
});

// Start server
app.listen(PORT, () => console.log(`Server running on http://localhost:${PORT}`));
