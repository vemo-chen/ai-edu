import { mount } from "@vue/test-utils";
import { describe, expect, it, vi } from "vitest";
import PointEntryPanel from "./PointEntryPanel.vue";
import ReviewList from "./ReviewList.vue";
import TeacherClassPage from "./TeacherClassPage.vue";
import TeacherHome from "./TeacherHome.vue";

vi.mock("vue-router", () => ({
  useRoute: () => ({ params: { classId: "1" } })
}));

vi.mock("../../api/http", () => ({
  apiGet: vi.fn(async (path: string) => {
    if (path === "/points/reviews/pending") {
      return [{ review_id: 7, student_name: "陈晨", value: 3, reason: "走廊奔跑" }];
    }
    if (path === "/classes/1") {
      return {
        name: "三年级 2 班",
        students: [{ id: 1, name: "陈晨", student_no: "S1" }]
      };
    }
    return [{ id: 1, name: "三年级 2 班", grade_name: "三年级" }];
  }),
  apiPost: vi.fn(async () => ({ ok: true }))
}));

describe("Teacher H5", () => {
  it("shows teacher classes and pending review count", async () => {
    const wrapper = mount(TeacherHome, {
      global: { stubs: { RouterLink: { template: "<a><slot /></a>" } } }
    });
    await vi.dynamicImportSettled();

    expect(wrapper.text()).toContain("三年级 2 班");
    expect(wrapper.text()).toContain("待审核 1");
  });

  it("opens point entry for a selected student", async () => {
    const wrapper = mount(TeacherClassPage);
    await vi.dynamicImportSettled();
    await wrapper.get(".student-row").trigger("click");

    expect(wrapper.text()).toContain("陈晨 · 加分");
  });

  it("requires a reason for deduction", async () => {
    const wrapper = mount(PointEntryPanel, {
      props: { studentId: 1, studentName: "陈晨", operatorUserId: 2 }
    });
    await wrapper.findAll(".segmented button")[1].trigger("click");
    await wrapper.get(".full-action").trigger("click");

    expect(wrapper.text()).toContain("扣分必须填写理由");
  });

  it("submits award with selected rule default value", async () => {
    const { apiPost } = await import("../../api/http");
    const wrapper = mount(PointEntryPanel, {
      props: { studentId: 1, studentName: "陈晨", operatorUserId: 2 }
    });

    await wrapper.get(".full-action").trigger("click");

    expect(apiPost).toHaveBeenCalledWith("/points/transactions", expect.objectContaining({
      direction: "award",
      value: 5,
      reason: "上课举手"
    }));
  });

  it("shows approve and reject actions for pending reviews", async () => {
    const wrapper = mount(ReviewList, {
      props: {
        reviewerUserId: 2,
        reviews: [{ review_id: 7, student_name: "陈晨", value: 3, reason: "走廊奔跑" }]
      }
    });

    expect(wrapper.text()).toContain("通过");
    expect(wrapper.text()).toContain("驳回");
  });
});
