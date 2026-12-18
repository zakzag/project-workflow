import { readFile } from "node:fs/promises";
import * as vscode from "vscode";

let panel: vscode.WebviewPanel | undefined;

export function activate(context: vscode.ExtensionContext): void {
  const disposable = vscode.commands.registerCommand("projectWorkflow.openPanel", async () => {
    if (panel) {
      panel.reveal();
      return;
    }

    panel = vscode.window.createWebviewPanel(
      "projectWorkflow.panel",
      "Project Workflow",
      vscode.ViewColumn.One,
      {
        enableScripts: true,
        localResourceRoots: [vscode.Uri.joinPath(context.extensionUri, "media", "web")]
      }
    );

    panel.onDidDispose(() => {
      panel = undefined;
    });

    try {
      await renderPanel(panel, context.extensionUri);
    } catch (error) {
      const message = error instanceof Error ? error.message : String(error);
      void vscode.window.showErrorMessage(`Project Workflow panel could not load: ${message}`);
    }
  });

  context.subscriptions.push(disposable);
}

async function renderPanel(webviewPanel: vscode.WebviewPanel, extensionUri: vscode.Uri): Promise<void> {
  const webRoot = vscode.Uri.joinPath(extensionUri, "media", "web");
  const indexUri = vscode.Uri.joinPath(webRoot, "index.html");
  let html = await readFile(indexUri.fsPath, "utf8");

  html = html.replace(
    /(src|href)="\.\/([^"]+)"/g,
    (_match: string, attribute: string, relativePath: string) => {
      const resourceUri = vscode.Uri.joinPath(webRoot, ...relativePath.split("/"));
      return `${attribute}="${webviewPanel.webview.asWebviewUri(resourceUri).toString()}"`;
    }
  );

  const contentSecurityPolicy = [
    "default-src 'none'",
    `img-src ${webviewPanel.webview.cspSource} data:`,
    `style-src ${webviewPanel.webview.cspSource} 'unsafe-inline'`,
    `script-src ${webviewPanel.webview.cspSource}`
  ].join("; ");

  html = html.replace(
    "<head>",
    `<head>\n    <meta http-equiv="Content-Security-Policy" content="${contentSecurityPolicy}">`
  );

  webviewPanel.webview.html = html;
}

export function deactivate(): void {
  panel?.dispose();
  panel = undefined;
}
