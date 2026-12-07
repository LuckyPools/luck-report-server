/*******************************************************************************
 * Copyright 2017 Bstek
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License.  You may obtain a copy
 * of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.  See the
 * License for the specific language governing permissions and limitations under
 * the License.
 ******************************************************************************/
package com.luck.report.core.provider.image;

import com.luck.report.core.exception.ReportComputeException;
import com.luck.report.core.utils.ImageUtils;
import com.luck.report.infra.modules.servlet.provider.ApiRequest;
import com.luck.report.infra.modules.servlet.utils.HttpUtils;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.util.ResourceUtils;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Path;

/**
 * @author Jacky.gao
 * @since 2017年3月6日
 */
public class DefaultImageProvider implements ImageProvider, ApplicationContextAware {
    private ApplicationContext applicationContext;
    private String baseWebPath;

    @Override
    public InputStream getImage(String path) {
        ImageUtils.validatePath(path);
        try {
            if (path.startsWith(ResourceUtils.CLASSPATH_URL_PREFIX) || path.startsWith("/WEB-INF")) {
                return applicationContext.getResource(path).getInputStream();
            }
            Path localPath = ImageUtils.buildLocalPath(baseWebPath, path);
            return new FileInputStream(localPath.toFile());
        } catch (IOException e) {
            throw new ReportComputeException(e);
        }
    }

    @Override
    public boolean support(String path) {
        if (path.startsWith(ResourceUtils.CLASSPATH_URL_PREFIX)) {
            return true;
        } else if (baseWebPath != null && (path.startsWith("/") || path.startsWith("/WEB-INF"))) {
            return true;
        }
        return false;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        baseWebPath = getWebPathFromContext(applicationContext);
        if (baseWebPath == null) {
            try {
                ApiRequest request = HttpUtils.getRequest();
                if (request != null) {
                    ApiRequest.ServletContext servletContext = request.getServletContext();
                    if (servletContext != null) {
                        baseWebPath = servletContext.getRealPath("/");
                    }
                }
            } catch (Exception ignored) {
            }
        }
        this.applicationContext = applicationContext;
    }

    /**
     * 从 WebApplicationContext 反射取 web 根路径，失败返回 null
     */
    private String getWebPathFromContext(ApplicationContext ctx) {
        try {
            Class<?> wacClass = Class.forName(
                    "org.springframework.web.context.WebApplicationContext");
            if (!wacClass.isInstance(ctx)) {
                return null;
            }
            Method getServletContext = wacClass.getMethod("getServletContext");
            Object servletContext = getServletContext.invoke(ctx);
            if (servletContext == null) {
                return null;
            }
            Method getRealPath = servletContext.getClass().getMethod("getRealPath", String.class);
            Object result = getRealPath.invoke(servletContext, "/");
            return result != null ? result.toString() : null;
        } catch (Exception ignored) {
            return null;
        }
    }
}
