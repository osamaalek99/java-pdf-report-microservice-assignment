const { ApiError } = require("../../utils");
const {
    getClassTeachers,
    addClassTeacher,
    getClassTeacherById,
    updateClassTeacherById,
    findAllTeachers,
    findClassById,
    findClassByName,
    findSectionById,
    findSectionByName,
    findTeacherById,
} = require("./class-teacher-repository")

const fetchAllClassTeachers = async () => {
    const data = await getClassTeachers();
    return Array.isArray(data) ? data : [];
}

const addNewClassTeacher = async (payload) => {
    const resolved = await resolvePayload(payload);
    const affectedRow = await addClassTeacher(resolved);
    if (affectedRow <= 0) {
        throw new ApiError(500, "Unable to add class teacher");
    }

    return { message: "Class teacher added successfully" };
}

const fetchClassTeacherDetailById = async (id) => {
    const classTeacherDetail = await getClassTeacherById(id);
    if (!classTeacherDetail) {
        throw new ApiError(404, "Class teacher detail not found");
    }

    return classTeacherDetail;
}

const updateClassTeacher = async (payload) => {
    const resolved = await resolvePayload(payload);
    const affectedRow = await updateClassTeacherById(resolved);
    if (affectedRow <= 0) {
        throw new ApiError(500, "Unable to update class teacher detail");
    }

    return { message: "Class teacher detail updated successfully" };
}

const getAllTeachers = async () => {
    const teachers = await findAllTeachers();
    if (teachers.length <= 0) {
        throw new ApiError(404, "Teachers not found");
    }
    return teachers;
}

const resolvePayload = async (payload) => {
    const {
        classId,
        sectionId,
        teacherId,
        class: classNameInput,
        section: sectionNameInput,
        teacher,
        id
    } = payload || {};

    const classRec = classId ? await findClassById(classId) : await findClassByName(classNameInput);
    if (!classRec) {
        throw new ApiError(400, "Invalid class");
    }

    const sectionRec = sectionId ? await findSectionById(sectionId) : await findSectionByName(sectionNameInput);
    if (!sectionRec) {
        throw new ApiError(400, "Invalid section");
    }

    const resolvedTeacherId = teacherId ?? teacher;
    if (!resolvedTeacherId) {
        throw new ApiError(400, "Teacher is required");
    }
    const teacherRec = await findTeacherById(resolvedTeacherId);
    if (!teacherRec) {
        throw new ApiError(400, "Invalid teacher");
    }

    return {
        id,
        className: classRec.name,
        section: sectionRec.name,
        teacher: resolvedTeacherId,
    };
};

module.exports = {
    fetchAllClassTeachers,
    addNewClassTeacher,
    fetchClassTeacherDetailById,
    updateClassTeacher,
    getAllTeachers
};
