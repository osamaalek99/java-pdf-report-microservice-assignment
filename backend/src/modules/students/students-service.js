const { ApiError, sendAccountVerificationEmail } = require("../../utils");
const { env } = require("../../config");
const axios = require("axios");
const {
    findAllStudents,
    findStudentDetail,
    findStudentToSetStatus,
    addOrUpdateStudent,
    deleteStudentById,
} = require("./students-repository");
const { findUserById } = require("../../shared/repository");

const checkStudentId = async (id) => {
    const isStudentFound = await findUserById(id);
    if (!isStudentFound || isStudentFound.role_id !== 3) {
        throw new ApiError(404, "Student not found");
    }
}

const getAllStudents = async (payload) => {
    const students = await findAllStudents(payload);
    if (students.length <= 0) {
        throw new ApiError(404, "Students not found");
    }

    return students;
}

const getStudentDetail = async (id) => {
    await checkStudentId(id);

    const student = await findStudentDetail(id);
    if (!student) {
        throw new ApiError(404, "Student not found");
    }

    return student;
}

const addNewStudent = async (payload) => {
    const ADD_STUDENT_AND_EMAIL_SEND_SUCCESS = "Student added and verification email sent successfully.";
    const ADD_STUDENT_AND_BUT_EMAIL_SEND_FAIL = "Student added, but failed to send verification email.";
    try {
        const result = await addOrUpdateStudent(payload);
        if (!result.status) {
            throw new ApiError(400, result.message);
        }

        try {
            await sendAccountVerificationEmail({ userId: result.userId, userEmail: payload.email });
            return { message: ADD_STUDENT_AND_EMAIL_SEND_SUCCESS, id: result.userId };
        } catch (error) {
            return { message: ADD_STUDENT_AND_BUT_EMAIL_SEND_FAIL, id: result.userId }
        }
    } catch (error) {
        if (error instanceof ApiError) {
            throw error;
        }
        throw new ApiError(500, "Unable to add student");
    }
}

const updateStudent = async (payload) => {
    const result = await addOrUpdateStudent(payload);
    if (!result.status) {
        throw new ApiError(500, result.message);
    }

    return { message: result.message };
}

const setStudentStatus = async ({ userId, reviewerId, status }) => {
    await checkStudentId(userId);

    const affectedRow = await findStudentToSetStatus({ userId, reviewerId, status });
    if (affectedRow <= 0) {
        throw new ApiError(500, "Unable to disable student");
    }

    return { message: "Student status changed successfully" };
}

const deleteStudent = async (userId) => {
    await checkStudentId(userId);

    const affectedRow = await deleteStudentById(userId);
    if (affectedRow <= 0) {
        throw new ApiError(500, "Unable to delete student");
    }

    return { message: "Student deleted successfully" };
}

const getStudentReportPdf = async ({ userId, cookieHeader, csrfToken }) => {
    const baseUrl = env.JAVA_SERVICE_URL || "http://localhost:8081";
    const url = `${baseUrl}/api/v1/students/${userId}/report`;

    try {
        const response = await axios.get(url, {
            responseType: "stream",
            headers: {
                ...(env.REPORT_SERVICE_TOKEN
                    ? { "X-Report-Service-Token": env.REPORT_SERVICE_TOKEN }
                    : {}),
                ...(cookieHeader ? { Cookie: cookieHeader } : {}),
                ...(csrfToken ? { "X-CSRF-Token": csrfToken } : {}),
            },
        });
        return {
            status: response.status,
            headers: response.headers,
            data: response.data,
        };
    } catch (error) {
        if (axios.isAxiosError(error) && error.response) {
            const status = error.response.status;
            if (status === 404) {
                throw new ApiError(404, "Student report not found");
            }
            if (status === 401 || status === 403) {
                throw new ApiError(502, "Report service authentication failed");
            }
            throw new ApiError(502, "Report service error");
        }
        throw new ApiError(502, "Report service unavailable");
    }
};

module.exports = {
    getAllStudents,
    getStudentDetail,
    addNewStudent,
    setStudentStatus,
    updateStudent,
    deleteStudent,
    getStudentReportPdf,
};
