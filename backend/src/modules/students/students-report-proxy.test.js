const test = require("node:test");
const assert = require("node:assert/strict");
const path = require("node:path");
const Module = require("node:module");

test("GET /students/:id/report proxies PDF stream with headers", async () => {
  const servicePath = path.resolve(__dirname, "./students-service.js");
  const controllerPath = path.resolve(__dirname, "./students-controller.js");

  const fakeStream = {
    on: () => fakeStream,
    pipe: (dest) => {
      fakeStream.pipedTo = dest;
      return dest;
    },
    pipedTo: null,
  };

  const mockService = new Module(servicePath);
  mockService.exports = {
    // Provide placeholders to avoid noisy warnings during module load.
    getAllStudents: () => {
      throw new Error("not used in this test");
    },
    addNewStudent: () => {
      throw new Error("not used in this test");
    },
    getStudentDetail: () => {
      throw new Error("not used in this test");
    },
    setStudentStatus: () => {
      throw new Error("not used in this test");
    },
    updateStudent: () => {
      throw new Error("not used in this test");
    },
    deleteStudent: () => {
      throw new Error("not used in this test");
    },
    getStudentReportPdf: async ({ userId, cookieHeader, csrfToken }) => {
      assert.equal(userId, "123");
      assert.equal(cookieHeader, "accessToken=abc");
      assert.equal(csrfToken, "csrf123");
      return {
        status: 200,
        headers: {
          "content-type": "application/pdf",
          "content-disposition": 'attachment; filename="student-123-report.pdf"',
        },
        data: fakeStream,
      };
    },
  };

  // Inject mock before loading controller
  require.cache[servicePath] = mockService;
  delete require.cache[controllerPath];

  const controller = require("./students-controller");

  const req = {
    params: { id: "123" },
    headers: { cookie: "accessToken=abc", "x-csrf-token": "csrf123" },
  };

  const res = {
    headers: {},
    statusCode: null,
    destroyed: false,
    setHeader(key, value) {
      this.headers[key] = value;
    },
    status(code) {
      this.statusCode = code;
      return this;
    },
    destroy() {
      this.destroyed = true;
    },
    json() {
      throw new Error("Unexpected JSON response");
    },
  };

  await controller.handleGetStudentReport(req, res, () => {});

  assert.equal(res.statusCode, 200);
  assert.equal(res.headers["Content-Type"], "application/pdf");
  assert.equal(res.headers["Content-Disposition"], 'attachment; filename="student-123-report.pdf"');
  assert.equal(fakeStream.pipedTo, res);
});
