package com.projectworkflow.jetbrains;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import com.intellij.ui.jcef.JBCefBrowser;
import org.jetbrains.annotations.NotNull;

public final class ProjectWorkflowToolWindowFactory implements ToolWindowFactory {
    @Override
    public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
        WebAssetServer assetServer = new WebAssetServer();
        JBCefBrowser browser = JBCefBrowser.createBuilder()
            .setUrl(assetServer.getUrl())
            .build();

        Disposable lifetime = Disposer.newDisposable("Project Workflow Panel");
        Disposer.register(lifetime, browser);
        Disposer.register(lifetime, assetServer);

        Content content = ContentFactory.getInstance().createContent(browser.getComponent(), "", false);
        content.setDisposer(lifetime);
        toolWindow.getContentManager().addContent(content);
    }
}
