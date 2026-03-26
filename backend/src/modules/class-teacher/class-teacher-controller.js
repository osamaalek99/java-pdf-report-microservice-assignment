const asyncHandler = require("express-async-handler");
const { fetchAllClassTeachers, fetchClassTeacherDetailById, addNewClassTeacher, updateClassTeacher, getAllTeachers } = require("./class-teacher-service");

const handleGetClassTeachers = asyncHandler(async (req, res) => {
    const classTeachers = await fetchAllClassTeachers();
    res.json({ classTeachers });
});

const handleGetClassTeacherDetail = asyncHandler(async (req, res) => {
    const { id } = req.params;
    const detail = await fetchClassTeacherDetailById(id);
    res.json(detail);
});

const handleAddClassTeacher = asyncHandler(async (req, res) => {
    const payload = req.body;
    const message = await addNewClassTeacher(payload);
    res.json(message);
});

const handleUpdateClassTeacherDetail = asyncHandler(async (req, res) => {
    const { id } = req.params;
    const payload = req.body;
    const message = await updateClassTeacher({ ...payload, id });
    res.json(message);
});

const handleGetAllTeachers = asyncHandler(async (req, res) => {
    const teachers = await getAllTeachers();
    res.json({ teachers });
});

module.exports = {
    handleGetClassTeachers,
    handleGetClassTeacherDetail,
    handleAddClassTeacher,
    handleUpdateClassTeacherDetail,
    handleGetAllTeachers
};
