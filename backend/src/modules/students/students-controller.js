const asyncHandler = require("express-async-handler");
const {
    getAllStudents,
    addNewStudent,
    getStudentDetail,
    setStudentStatus,
    updateStudent,
    deleteStudent,
    getStudentReportPdf,
} = require("./students-service");

const parseStudentQuery = (req) => {
    const parsed = { ...(req.query || {}) };

    // Frontend helper uses commas instead of '&' between query params. Support both.
    const rawQuery = req.originalUrl?.split("?")[1];
    if (rawQuery && rawQuery.includes(",") && !rawQuery.includes("&")) {
        for (const part of rawQuery.split(",")) {
            const [rawKey, rawValue] = part.split("=");
            if (!rawKey || rawValue === undefined) continue;
            const key = decodeURIComponent(rawKey);
            const value = decodeURIComponent(rawValue);
            if (parsed[key] === undefined) parsed[key] = value;
        }
    }

    return parsed;
};

const handleGetAllStudents = asyncHandler(async (req, res) => {
    const query = parseStudentQuery(req);
    const payload = {
        name: query.name,
        roll: query.roll,
        section: query.section,
        className: query.className ?? query.class,
    };

    const students = await getAllStudents(payload);
    res.json({ students });
});

const handleAddStudent = asyncHandler(async (req, res) => {
    const payload = req.body;
    const message = await addNewStudent(payload);

    res.json(message);
});

const handleUpdateStudent = asyncHandler(async (req, res) => {
    const { id: userId } = req.params;
    const payload = req.body;
    const message = await updateStudent({ ...payload, userId });

    res.json(message);
});

const handleGetStudentDetail = asyncHandler(async (req, res) => {
    const { id } = req.params;
    const student = await getStudentDetail(id);

    res.json(student);
});

const handleStudentStatus = asyncHandler(async (req, res) => {
    const { id: userId } = req.params;
    const { id: reviewerId } = req.user;
    const { status } = req.body;

    const message = await setStudentStatus({ userId, reviewerId, status });
    res.json(message);
});

const handleDeleteStudent = asyncHandler(async (req, res) => {
    const { id: userId } = req.params;
    const message = await deleteStudent(userId);

    res.json(message);
});

const handleGetStudentReport = asyncHandler(async (req, res) => {
    const { id: userId } = req.params;
    const cookieHeader = req.headers.cookie;
    const csrfToken = req.headers["x-csrf-token"];

    const result = await getStudentReportPdf({ userId, cookieHeader, csrfToken });

    const contentType = result.headers?.["content-type"] || "application/pdf";
    const contentDisposition =
        result.headers?.["content-disposition"] || `attachment; filename="student-${userId}-report.pdf"`;

    res.setHeader("Content-Type", contentType);
    res.setHeader("Content-Disposition", contentDisposition);
    res.status(result.status || 200);
    if (result.data && typeof result.data.pipe === "function") {
        result.data.on("error", (err) => {
            res.destroy(err);
        });
        result.data.pipe(res);
        return;
    }
    res.status(502).json({ error: "Invalid report response" });
});

module.exports = {
    handleGetAllStudents,
    handleGetStudentDetail,
    handleAddStudent,
    handleStudentStatus,
    handleUpdateStudent,
    handleDeleteStudent,
    handleGetStudentReport,
};
