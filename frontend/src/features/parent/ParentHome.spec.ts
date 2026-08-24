import { mount } from "@vue/test-utils";
import { describe, expect, it, vi } from "vitest";
import ParentHome from "./ParentHome.vue";

vi.mock("../../api/http", () => ({
  apiGet: vi.fn(async (path: string) => {
    if (path === "/points/students/1/summary") {
      return {
        schoolGrowthValue: 120,
        availableSchoolPoints: 45,
        availableHomePoints: 18
      };
    }
    if (path === "/points/students/1/transactions") {
      return [
        { id: 1, direction: "award", value: 5, reason: "上课举手", point_scope: "school" },
        { id: 2, direction: "deduct", value: 2, reason: "课间奔跑", point_scope: "school" }
      ];
    }
    if (path === "/rewards?scope=home") {
      return [{ id: 3, name: "选一本书", cost: 20, reward_scope: "home" }];
    }
    return [];
  }),
  apiPost: vi.fn(async () => ({ ok: true }))
}));

describe("ParentHome", () => {
  it("shows school growth, school points, and home points separately", async () => {
    const wrapper = mount(ParentHome);
    await vi.dynamicImportSettled();

    expect(wrapper.text()).toContain("学校成长值");
    expect(wrapper.text()).toContain("120");
    expect(wrapper.text()).toContain("学校可用分");
    expect(wrapper.text()).toContain("家庭分");
  });

  it("shows teacher reasons for awards and deductions", async () => {
    const wrapper = mount(ParentHome);
    await vi.dynamicImportSettled();

    expect(wrapper.text()).toContain("上课举手");
    expect(wrapper.text()).toContain("课间奔跑");
  });

  it("submits home point with reason", async () => {
    const { apiPost } = await import("../../api/http");
    const wrapper = mount(ParentHome);
    await vi.dynamicImportSettled();

    await wrapper.get(".home-point-submit").trigger("click");

    expect(apiPost).toHaveBeenCalledWith("/points/transactions", expect.objectContaining({
      scope: "home",
      direction: "award",
      reason: "家庭阅读"
    }));
  });

  it("renders home rewards and redeem action", async () => {
    const wrapper = mount(ParentHome);
    await vi.dynamicImportSettled();

    expect(wrapper.text()).toContain("选一本书");
    expect(wrapper.text()).toContain("兑换");
  });
});
