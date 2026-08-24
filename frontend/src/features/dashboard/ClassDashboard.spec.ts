import { mount } from "@vue/test-utils";
import { describe, expect, it, vi } from "vitest";
import ClassDashboard from "./ClassDashboard.vue";

const push = vi.fn();

vi.mock("vue-router", () => ({
  useRoute: () => ({ params: { classId: "1" } }),
  useRouter: () => ({ push })
}));

const classDetail = {
  id: 1,
  name: "三年级 2 班",
  grade_name: "三年级",
  school_name: "星河小学",
  seatLayout: { rows_count: 2, columns_count: 2 },
  seats: [
    { id: 1, student_id: 1, student_name: "陈晨", seat_row: 1, seat_column: 1 }
  ]
};

vi.mock("../../api/http", () => ({
  apiGet: vi.fn(async (path: string) => {
    if (path.includes("/ranking")) {
      return [{ student_id: 1, student_name: "陈晨", behavior_score: 8 }];
    }
    if (path.includes("/reviews/pending")) {
      return [{ review_id: 1 }];
    }
    return classDetail;
  })
}));

describe("ClassDashboard", () => {
  const store = new Map<string, string>();

  const mountDashboard = () =>
    mount(ClassDashboard, {
      global: {
        stubs: {
          RouterLink: { template: "<a><slot /></a>" }
        }
      }
    });

  it("renders seat cards with student names", async () => {
    const wrapper = mountDashboard();
    await vi.dynamicImportSettled();

    expect(wrapper.text()).toContain("陈晨");
  });

  it("renders activity feed, pending reviews, ranking, and current period", async () => {
    const wrapper = mountDashboard();
    await vi.dynamicImportSettled();

    expect(wrapper.text()).toContain("动态消息");
    expect(wrapper.text()).toContain("待确认");
    expect(wrapper.text()).toContain("星光榜");
    expect(wrapper.text()).toContain("晨读时光");
  });

  it("shows growth or pet reserved status on seat cards", async () => {
    const wrapper = mountDashboard();
    await vi.dynamicImportSettled();

    expect(wrapper.text()).toContain("形象/宠物预留");
  });

  it("handles empty seat layout", async () => {
    const { apiGet } = await import("../../api/http");
    vi.mocked(apiGet).mockImplementationOnce(async () => ({
      ...classDetail,
      seatLayout: null,
      seats: []
    }));
    const wrapper = mountDashboard();
    await vi.dynamicImportSettled();

    expect(wrapper.text()).toContain("还没有创建座位布局");
  });

  it("logs out and returns to login", async () => {
    store.set("ai_edu_auth", "demo-token-admin");
    Object.defineProperty(window, "localStorage", {
      configurable: true,
      value: {
        getItem: vi.fn((key: string) => store.get(key) ?? null),
        setItem: vi.fn((key: string, value: string) => store.set(key, value)),
        removeItem: vi.fn((key: string) => store.delete(key)),
        clear: vi.fn(() => store.clear())
      }
    });
    const wrapper = mountDashboard();
    await vi.dynamicImportSettled();

    await wrapper.get(".logout-action").trigger("click");

    expect(window.localStorage.removeItem).toHaveBeenCalledWith("ai_edu_auth");
    expect(push).toHaveBeenCalledWith("/login");
  });
});
