import { mount } from "@vue/test-utils";
import { beforeEach, describe, expect, it, vi } from "vitest";
import LoginPage from "./LoginPage.vue";

const push = vi.fn();

vi.mock("vue-router", () => ({
  useRouter: () => ({ push })
}));

vi.mock("../../api/http", () => ({
  apiPost: vi.fn(async () => ({
    userId: 1,
    role: "admin",
    name: "系统管理员",
    token: "demo-token-admin"
  }))
}));

describe("LoginPage", () => {
  beforeEach(() => {
    push.mockClear();
    const store = new Map<string, string>();
    Object.defineProperty(window, "localStorage", {
      configurable: true,
      value: {
        getItem: vi.fn((key: string) => store.get(key) ?? null),
        setItem: vi.fn((key: string, value: string) => store.set(key, value)),
        removeItem: vi.fn((key: string) => store.delete(key)),
        clear: vi.fn(() => store.clear())
      }
    });
  });

  it("submits admin account and navigates to dashboard", async () => {
    const { apiPost } = await import("../../api/http");
    const wrapper = mount(LoginPage);

    await wrapper.get('input[name="username"]').setValue("admin");
    await wrapper.get('input[name="password"]').setValue("admin");
    await wrapper.get("form").trigger("submit");
    await vi.dynamicImportSettled();

    expect(apiPost).toHaveBeenCalledWith("/auth/login", {
      username: "admin",
      password: "admin"
    });
    expect(push).toHaveBeenCalledWith("/dashboard/classes/1");
    expect(window.localStorage.getItem("ai_edu_auth")).toContain("demo-token-admin");
  });

  it("does not render the preset account hint", () => {
    const wrapper = mount(LoginPage);

    expect(wrapper.text()).not.toContain("admin / admin");
  });

  it("renders the localized single-screen login content", () => {
    const wrapper = mount(LoginPage);

    expect(wrapper.text()).toContain("Happy Campus");
    expect(wrapper.text()).toContain("让每一颗星星被看见");
    expect(wrapper.text()).toContain("欢迎回来");
    expect(wrapper.text()).toContain("登录账号");
    expect(wrapper.text()).toContain("登录密码");
    expect(wrapper.text()).not.toContain("OR CONTINUE WITH");
    expect(wrapper.text()).not.toContain("Google");
    expect(wrapper.text()).not.toContain("Apple ID");
    expect(wrapper.text()).not.toContain("Join our community");
    expect(wrapper.text()).not.toContain("Help Center");
  });
});
