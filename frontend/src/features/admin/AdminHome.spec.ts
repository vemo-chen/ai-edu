import { mount } from "@vue/test-utils";
import { describe, expect, it, vi } from "vitest";
import AdminHome from "./AdminHome.vue";

const push = vi.fn();

vi.mock("vue-router", () => ({
  useRouter: () => ({ push })
}));

vi.mock("../../api/http", () => ({
  apiGet: vi.fn(async () => [
    { id: 1, name: "三年级 2 班", grade_name: "三年级", school_name: "星河小学" }
  ])
}));

describe("AdminHome", () => {
  it("can return to dashboard and logout", async () => {
    const store = new Map<string, string>([["ai_edu_auth", "demo-token-admin"]]);
    Object.defineProperty(window, "localStorage", {
      configurable: true,
      value: {
        getItem: vi.fn((key: string) => store.get(key) ?? null),
        setItem: vi.fn((key: string, value: string) => store.set(key, value)),
        removeItem: vi.fn((key: string) => store.delete(key)),
        clear: vi.fn(() => store.clear())
      }
    });
    const wrapper = mount(AdminHome, {
      global: {
        stubs: {
          RouterLink: { template: "<a><slot /></a>" }
        }
      }
    });
    await vi.dynamicImportSettled();

    expect(wrapper.text()).toContain("学校管理门户");
    expect(wrapper.text()).toContain("班级管理");
    expect(wrapper.text()).toContain("全部班级");
    expect(wrapper.text()).toContain("新建班级");
    expect(wrapper.text()).toContain("打开班级大屏");
    expect(wrapper.text()).toContain("三年级 2 班");
    expect(wrapper.text()).toContain("启用中");
    await wrapper.get(".logout-action").trigger("click");

    expect(window.localStorage.removeItem).toHaveBeenCalledWith("ai_edu_auth");
    expect(push).toHaveBeenCalledWith("/login");
  });
});
