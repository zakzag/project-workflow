import { cp, rm } from "node:fs/promises";
import path from "node:path";
import { fileURLToPath } from "node:url";

const extensionRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const webDistDir = path.resolve(extensionRoot, "../../packages/web/dist");
const targetDir = path.resolve(extensionRoot, "media/web");

try {
  await rm(targetDir, { recursive: true, force: true });
  await cp(webDistDir, targetDir, { recursive: true });
} catch (error) {
  throw new Error(
    `Web UI build was not found at ${webDistDir}. Build @project-workflow/web before the VS Code extension.`,
    { cause: error }
  );
}
