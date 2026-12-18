import { describe, expect, it } from "vitest";
import { coreInfo } from "./index.js";

describe("coreInfo", () => {
  it("exposes the core package identity", () => {
    expect(coreInfo).toEqual({
      name: "project-workflow",
      version: "0.0.0"
    });
  });
});
