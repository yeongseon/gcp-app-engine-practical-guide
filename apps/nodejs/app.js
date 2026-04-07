import express from "express";

const app = express();
const port = process.env.PORT || 8080;

function metadata() {
    return {
        project: process.env.GOOGLE_CLOUD_PROJECT || "unknown",
        service: process.env.GAE_SERVICE || "default",
        version: process.env.GAE_VERSION || "unknown",
        instance: process.env.GAE_INSTANCE || "unknown",
        environment: process.env.APP_ENV || "development",
    };
}

app.get("/", (_req, res) => {
    const info = metadata();
    res.json({
        message: "Hello from the App Engine Node.js reference app.",
        project: info.project,
        service: info.service,
        version: info.version,
    });
});

app.get("/healthz", (_req, res) => {
    res.json({ status: "ok", ...metadata() });
});

app.listen(port, () => {
    console.log(`App listening on port ${port}`);
});
