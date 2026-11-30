package com.luck.report.web.utils;

import com.luck.report.web.modules.report.service.impl.DesignerService;
import org.apache.commons.lang3.StringUtils;

import com.luck.report.infra.modules.servlet.provider.ApiResponse;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class DownloadUtils {

    /**
     * 通过 DesignerService 解析报表的真实名称
     *
     * @param designerService DesignerService 实例
     * @param reportPath        报表文件路径
     * @return 解析后的真实报表名称，解析失败时回退到 reportPath 本身
     */
    public static String resolveReportName(DesignerService designerService, String reportPath) {
        try {
            return designerService.resolveProvider(reportPath).getReportFile(reportPath).getName();
        } catch (Exception e) {
            return reportPath;
        }
    }

    /**
     * 构建下载文件名
     *
     * @param reportFileName 报表文件名，用于在用户未指定文件名时作为默认名称，类型：String，可为空
     * @param fileName       用户指定的文件名，类型：String，可为空
     * @param extName        文件扩展名（如 .pdf、.docx、.xlsx），类型：String，不可为空
     * @return 构建后的下载文件名（UTF-8编码），类型：String
     */
    public static String buildDownloadFileName(String reportFileName, String fileName, String extName) {
        StringBuilder result = new StringBuilder();
        if (StringUtils.isNotBlank(fileName)) {
            result.append(fileName);
            if (!fileName.toLowerCase().endsWith(extName)) {
                result.append(extName);
            }
        } else {
            String reportName = reportFileName == null ? "" : reportFileName;
            int pos = reportName.toLowerCase().indexOf(".ureport.xml");
            if (pos > 0) {
                reportName = reportName.substring(0, pos);
            }
            result.append(reportName).append(extName);
        }
        return result.toString();
    }

    /**
     * 构建下载响应头
     *
     * @param response        HTTP响应对象，用于设置响应头，类型：ApiResponse，不可为空
     * @param reportFileName  报表文件名，用于在用户未指定文件名时作为默认名称，类型：String，可为空
     * @param fileName        用户指定的文件名，类型：String，可为空
     * @param extName         文件扩展名（如 .pdf、.docx、.xlsx），类型：String，不可为空
     * @return 构建后的下载文件名，类型：String
     */
    public static String buildDownloadHeader(ApiResponse response, String reportFileName, String fileName, String extName) {
        String downloadFileName = buildDownloadFileName(reportFileName, fileName, extName);

        try {
            String encodedFileName = URLEncoder.encode(downloadFileName, StandardCharsets.UTF_8.name())
                    .replaceAll("\\+", "%20");

            String fallbackFileName = new String(downloadFileName.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1);

            response.setContentType("application/octet-stream;charset=UTF-8");
            response.setHeader("Content-Disposition",
                    "attachment;filename=\"" + fallbackFileName + "\";filename*=UTF-8''" + encodedFileName);
        } catch (UnsupportedEncodingException e) {
            response.setContentType("application/octet-stream;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment;filename=\"" + downloadFileName + "\"");
        }

        return downloadFileName;
    }

    /**
     * 写出下载附件
     *
     * @param response       HTTP 响应
     * @param reportFileName 报表文件名
     * @param fileName       用户指定文件名，可为空
     * @param extName        扩展名（如 .pdf）
     * @param buffer         导出内容
     */
    public static void writeAttachment(ApiResponse response, String reportFileName, String fileName,
                                       String extName, ByteArrayOutputStream buffer) throws IOException {
        buildDownloadHeader(response, reportFileName, fileName, extName);
        writeBufferToResponse(response, buffer);
    }

    /**
     * 写出响应正文
     *
     * @param response    HTTP 响应
     * @param contentType 响应 Content-Type
     * @param buffer      导出内容
     */
    public static void writeBody(ApiResponse response, String contentType, ByteArrayOutputStream buffer)
            throws IOException {
        response.setContentType(contentType);
        writeBufferToResponse(response, buffer);
    }

    /**
     * 将导出内容写入响应流
     *
     * @param response HTTP 响应
     * @param buffer   导出内容
     */
    private static void writeBufferToResponse(ApiResponse response, ByteArrayOutputStream buffer) throws IOException {
        OutputStream out = response.getOutputStream();
        buffer.writeTo(out);
        out.flush();
    }

}
