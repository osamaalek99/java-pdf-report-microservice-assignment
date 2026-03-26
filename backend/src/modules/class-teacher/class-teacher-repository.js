const { processDBRequest } = require("../../utils");

const getClassTeachers = async () => {
    const query = `
        SELECT
            t1.id,
            c.id AS "classId",
            t1.class_name AS "className",
            s.id AS "sectionId",
            t1.section_name AS "sectionName",
            t1.teacher_id AS "teacherId",
            t2.name AS "teacherName"
        FROM class_teachers t1
        LEFT JOIN users t2 ON t1.teacher_id =  t2.id
        LEFT JOIN classes c ON t1.class_name = c.name
        LEFT JOIN sections s ON t1.section_name = s.name
        ORDER BY t1.class_name
    `;
    const { rows } = await processDBRequest({ query });
    return rows;
}

const addClassTeacher = async (payload) => {
    const { className, section, teacher } = payload;
    const query = `
    INSERT INTO class_teachers (class_name, section_name, teacher_id)
    VALUES($1, $2, $3)
    `;
    const queryParams = [className, section, teacher];
    const { rowCount } = await processDBRequest({ query, queryParams });
    return rowCount;
}

const getClassTeacherById = async (id) => {
    const query = `
        SELECT
            t1.id,
            c.id AS "classId",
            t1.class_name AS "className",
            s.id AS "sectionId",
            t1.section_name AS "sectionName",
            t1.teacher_id AS "teacherId"
        FROM class_teachers t1
        LEFT JOIN classes c ON t1.class_name = c.name
        LEFT JOIN sections s ON t1.section_name = s.name
        WHERE t1.id = $1`;
    const { rows } = await processDBRequest({ query, queryParams: [id] });
    return rows[0];
}

const updateClassTeacherById = async (payload) => {
    const { id, className, section, teacher } = payload;
    const query = `
        UPDATE class_teachers
        SET class_name = $1, section_name = $2, teacher_id = $3
        WHERE id = $4
    `;
    const queryParams = [className, section, teacher, id];
    const { rowCount } = await processDBRequest({ query, queryParams });
    return rowCount;
}

const findAllTeachers = async () => {
    const teacherRole = 2;
    const query = `
        SELECT id, name
        FROM users
        WHERE role_id = $1
    `;
    const queryParams = [teacherRole];
    const { rows } = await processDBRequest({ query, queryParams });
    return rows;
};

const findClassById = async (id) => {
    const query = `SELECT id, name FROM classes WHERE id = $1`;
    const { rows } = await processDBRequest({ query, queryParams: [id] });
    return rows[0];
};

const findClassByName = async (name) => {
    if (!name) return null;
    const query = `SELECT id, name FROM classes WHERE name = $1`;
    const { rows } = await processDBRequest({ query, queryParams: [name] });
    return rows[0];
};

const findSectionById = async (id) => {
    const query = `SELECT id, name FROM sections WHERE id = $1`;
    const { rows } = await processDBRequest({ query, queryParams: [id] });
    return rows[0];
};

const findSectionByName = async (name) => {
    if (!name) return null;
    const query = `SELECT id, name FROM sections WHERE name = $1`;
    const { rows } = await processDBRequest({ query, queryParams: [name] });
    return rows[0];
};

const findTeacherById = async (id) => {
    const query = `SELECT id FROM users WHERE id = $1 AND role_id = 2`;
    const { rows } = await processDBRequest({ query, queryParams: [id] });
    return rows[0];
};

module.exports = {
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
};
