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
package com.luck.report.core.utils;

import com.luck.report.core.Utils;
import com.luck.report.core.exception.ReportComputeException;
import com.luck.report.core.image.ChartImageProcessor;
import com.luck.report.core.image.ImageFileType;
import com.luck.report.core.image.ImageLoadStats;
import com.luck.report.core.image.ImageOutputSize;
import com.luck.report.core.image.ImageProcessor;
import com.luck.report.core.image.ImageType;
import com.luck.report.core.image.StaticImageProcessor;
import org.apache.commons.io.IOUtils;
import org.springframework.context.ApplicationContext;

import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;

/**
 * @author Jacky.gao
 * @since 2017年3月20日
 */
public class ImageUtils {
    /**
     * 解码/缩放后长边上限，避免超大图占满堆
     */
    public static final int DEFAULT_MAX_IMAGE_EDGE = 1920;

    /**
     * 内置默认图 classpath
     */
    public static final String IMAGE_NOT_EXIST_PATH = "classpath:images/image-not-exist.jpg";

    private static final Logger log = Logger.getGlobal();

    private static final Map<String, ImageFileType> IMAGE_FILE_TYPE_BY_EXTENSION;

    private static Map<ImageType, ImageProcessor<?>> imageProcessorMap = new HashMap<ImageType, ImageProcessor<?>>();

    static {
        Map<String, ImageFileType> byExtension = new HashMap<String, ImageFileType>();
        for (ImageFileType type : ImageFileType.values()) {
            byExtension.put(type.getExtension(), type);
        }
        IMAGE_FILE_TYPE_BY_EXTENSION = Collections.unmodifiableMap(byExtension);

        StaticImageProcessor staticImageProcessor = new StaticImageProcessor();
        imageProcessorMap.put(ImageType.image, staticImageProcessor);
        ChartImageProcessor chartImageProcessor = new ChartImageProcessor();
        imageProcessorMap.put(ImageType.chart, chartImageProcessor);
    }

    public static InputStream base64DataToInputStream(String base64Data) {
        byte[] bytes = Base64.getDecoder().decode(base64Data);
        return new ByteArrayInputStream(bytes);
    }

    /**
     * 从路径提取扩展名（小写、不含点）；忽略 query/fragment，无法解析返回 null
     */
    public static String extractExtension(String path) {
        if (path == null) {
            return null;
        }
        String cleaned = path.trim();
        if (cleaned.isEmpty()) {
            return null;
        }
        int query = cleaned.indexOf('?');
        if (query >= 0) {
            cleaned = cleaned.substring(0, query);
        }
        int hash = cleaned.indexOf('#');
        if (hash >= 0) {
            cleaned = cleaned.substring(0, hash);
        }
        int slash = Math.max(cleaned.lastIndexOf('/'), cleaned.lastIndexOf('\\'));
        String name = slash >= 0 ? cleaned.substring(slash + 1) : cleaned;
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            return null;
        }
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    /**
     * 按扩展名查找图片类型，未知返回 null
     */
    public static ImageFileType getImageFileTypeByExtension(String extension) {
        if (extension == null || extension.isEmpty()) {
            return null;
        }
        return IMAGE_FILE_TYPE_BY_EXTENSION.get(extension.toLowerCase(Locale.ROOT));
    }

    /**
     * 从路径解析图片类型，无法解析返回 null
     */
    public static ImageFileType getImageFileType(String path) {
        return getImageFileTypeByExtension(extractExtension(path));
    }

    /**
     * data URI 用 MIME：内容确为 SVG 时用 svg+xml，否则与编码结果一致为 image/png
     */
    public static String getMimeType(String path, String base64Data) {
        if (getImageFileType(path) == ImageFileType.SVG && isSvgBase64(base64Data)) {
            return ImageFileType.SVG.getMimeType();
        }
        return ImageFileType.PNG.getMimeType();
    }

    /**
     * 校验图片路径扩展名，非法则抛出
     */
    public static void validatePath(String path) {
        if (getImageFileType(path) == null) {
            throw new ReportComputeException("Only image file extensions are allowed for image path: " + path);
        }
    }

    /**
     * 拼 web 根下本地图片路径，normalize 后不得逃出根目录
     */
    public static Path buildLocalPath(String baseWebPath, String userPath) {
        if (baseWebPath == null || baseWebPath.isEmpty()) {
            throw new ReportComputeException("Web root path is unavailable for local image loading.");
        }
        if (userPath == null || userPath.isEmpty()) {
            throw new ReportComputeException("Image path is empty.");
        }
        Path base = Paths.get(baseWebPath).toAbsolutePath().normalize();
        String relative = userPath.startsWith("/") ? userPath.substring(1) : userPath;
        Path localPath = base.resolve(relative).normalize();
        if (!localPath.startsWith(base)) {
            throw new ReportComputeException("Image path escapes web root: " + userPath);
        }
        return localPath;
    }

    /**
     * 按源图与请求尺寸计算输出尺寸，并按 maxEdge 限制长边
     */
    public static ImageOutputSize computeOutputSize(int srcWidth, int srcHeight, int reqWidth, int reqHeight, int maxEdge) {
        int targetWidth = reqWidth > 0 ? reqWidth : srcWidth;
        int targetHeight = reqHeight > 0 ? reqHeight : srcHeight;
        if (targetWidth <= 0) {
            targetWidth = 1;
        }
        if (targetHeight <= 0) {
            targetHeight = 1;
        }
        if (maxEdge > 0) {
            int longEdge = Math.max(targetWidth, targetHeight);
            if (longEdge > maxEdge) {
                double scale = (double) maxEdge / (double) longEdge;
                targetWidth = Math.max(1, (int) Math.round(targetWidth * scale));
                targetHeight = Math.max(1, (int) Math.round(targetHeight * scale));
            }
        }
        return new ImageOutputSize(targetWidth, targetHeight);
    }

    /**
     * 按宽高缩放 base64 图片；未指定宽高时，超过 {@link #DEFAULT_MAX_IMAGE_EDGE} 仍会等比缩小
     */
    public static String scaleBase64Image(String base64Data, int width, int height) {
        String cacheKey = "base64|" + width + "x" + height + "|" + Integer.toHexString(base64Data.hashCode())
                + "|" + base64Data.length();
        String cached = getFromCache(cacheKey);
        if (cached != null) {
            return cached;
        }
        try {
            byte[] raw = Base64.getDecoder().decode(base64Data);
            String encoded = encodeImageBytes(raw, width, height);
            putToCache(cacheKey, encoded);
            return encoded;
        } catch (ReportComputeException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ReportComputeException(ex);
        }
    }

    @SuppressWarnings("unchecked")
    public static String getImageBase64Data(ImageType type, Object data, int width, int height) {
        String cacheKey = type + "|" + width + "x" + height + "|" + String.valueOf(data);
        String cached = getFromCache(cacheKey);
        if (cached != null) {
            return cached;
        }
        ImageProcessor<Object> targetProcessor = (ImageProcessor<Object>) imageProcessorMap.get(type);
        if (targetProcessor == null) {
            throw new ReportComputeException("Unknow image type :" + type);
        }
        InputStream inputStream = null;
        try {
            inputStream = targetProcessor.getImage(data);
            byte[] raw = IOUtils.toByteArray(inputStream);
            String encoded = encodeImageBytes(raw, width, height);
            putToCache(cacheKey, encoded);
            return encoded;
        } catch (ReportComputeException ex) {
            log.warning("Image [" + data + "] invalid, use default image. cause=" + ex.getMessage());
            return getDefaultImageBase64(width, height, cacheKey);
        } catch (Exception ex) {
            throw new ReportComputeException(ex);
        } finally {
            IOUtils.closeQuietly(inputStream);
        }
    }

    /**
     * 将内置默认图编码为 base64
     */
    private static String getDefaultImageBase64(int width, int height, String cacheKey) {
        InputStream defaultImage = null;
        try {
            ApplicationContext applicationContext = Utils.getApplicationContext();
            if (applicationContext == null) {
                throw new ReportComputeException("ApplicationContext is unavailable for default image.");
            }
            defaultImage = applicationContext.getResource(IMAGE_NOT_EXIST_PATH).getInputStream();
            byte[] raw = IOUtils.toByteArray(defaultImage);
            String encoded = encodeImageBytes(raw, width, height);
            putToCache(cacheKey, encoded);
            return encoded;
        } catch (ReportComputeException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ReportComputeException(ex);
        } finally {
            IOUtils.closeQuietly(defaultImage);
        }
    }

    private static String getFromCache(String cacheKey) {
        ImageLoadStats stats = ImageLoadStats.current();
        return stats == null ? null : stats.getCachedBase64(cacheKey);
    }

    private static void putToCache(String cacheKey, String base64) {
        ImageLoadStats stats = ImageLoadStats.current();
        if (stats != null) {
            stats.putCachedBase64(cacheKey, base64);
        }
    }

    private static String encodeImageBytes(byte[] raw, int reqWidth, int reqHeight) throws Exception {
        ImageOutputSize dimension = readDimension(raw);
        if (dimension == null) {
            if (isSvgData(raw)) {
                return Base64.getEncoder().encodeToString(raw);
            }
            throw new ReportComputeException("Image data is not a decodable image format.");
        }
        int srcW = dimension.getWidth();
        int srcH = dimension.getHeight();
        ImageOutputSize outputSize = computeOutputSize(srcW, srcH, reqWidth, reqHeight, DEFAULT_MAX_IMAGE_EDGE);
        int outW = outputSize.getWidth();
        int outH = outputSize.getHeight();
        BufferedImage source = readImageWithSubsample(raw, srcW, srcH, outputSize);
        try {
            BufferedImage target = source;
            if (source.getWidth() != outW || source.getHeight() != outH) {
                target = scaleImage(source, outW, outH);
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try {
                ImageIO.write(target, "png", baos);
                return Base64.getEncoder().encodeToString(baos.toByteArray());
            } finally {
                if (target != source) {
                    target.flush();
                }
            }
        } finally {
            source.flush();
        }
    }

    private static BufferedImage scaleImage(BufferedImage source, int width, int height) {
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = output.createGraphics();
        try {
            g.setComposite(AlphaComposite.SrcOver);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(source, 0, 0, width, height, null);
        } finally {
            g.dispose();
        }
        return output;
    }

    private static ImageOutputSize readDimension(byte[] raw) {
        if (raw == null || raw.length == 0) {
            return null;
        }
        ImageInputStream imageInput = null;
        try {
            imageInput = ImageIO.createImageInputStream(new ByteArrayInputStream(raw));
            if (imageInput == null) {
                return null;
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) {
                return null;
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0) {
                    return null;
                }
                return new ImageOutputSize(width, height);
            } finally {
                reader.dispose();
            }
        } catch (Exception ex) {
            return null;
        } finally {
            if (imageInput != null) {
                try {
                    imageInput.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    /**
     * base64 内容是否为 SVG（只解码文件头，避免大图整段解码）
     */
    private static boolean isSvgBase64(String base64Data) {
        if (base64Data == null || base64Data.isEmpty()) {
            return false;
        }
        try {
            String chunk = base64Data.length() > 400 ? base64Data.substring(0, 400) : base64Data;
            int pad = chunk.length() % 4;
            if (pad != 0) {
                chunk = chunk.substring(0, chunk.length() - pad);
            }
            if (chunk.isEmpty()) {
                return false;
            }
            return isSvgData(Base64.getDecoder().decode(chunk));
        } catch (RuntimeException ex) {
            return false;
        }
    }

    /**
     * 是否为 SVG 文本（ImageIO 无法按位图解码）
     */
    private static boolean isSvgData(byte[] raw) {
        if (raw == null || raw.length < 4) {
            return false;
        }
        int len = Math.min(raw.length, 256);
        String head = new String(raw, 0, len, StandardCharsets.UTF_8).trim().toLowerCase(Locale.ROOT);
        return (head.startsWith("<?xml") && head.contains("<svg")) || head.startsWith("<svg");
    }

    private static BufferedImage readImageWithSubsample(byte[] raw, int srcWidth, int srcHeight, ImageOutputSize outputSize)
            throws Exception {
        ImageInputStream imageInput = ImageIO.createImageInputStream(new ByteArrayInputStream(raw));
        if (imageInput == null) {
            BufferedImage fallback = ImageIO.read(new ByteArrayInputStream(raw));
            if (fallback == null) {
                throw new ReportComputeException("Cannot read image data.");
            }
            return fallback;
        }
        ImageReader reader = null;
        try {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) {
                BufferedImage fallback = ImageIO.read(new ByteArrayInputStream(raw));
                if (fallback == null) {
                    throw new ReportComputeException("Cannot read image data.");
                }
                return fallback;
            }
            reader = readers.next();
            reader.setInput(imageInput, true, true);
            ImageReadParam param = reader.getDefaultReadParam();
            int sample = Math.max(1, (int) Math.ceil(Math.max(
                    (double) srcWidth / (double) outputSize.getWidth(),
                    (double) srcHeight / (double) outputSize.getHeight())));
            if (sample > 1) {
                param.setSourceSubsampling(sample, sample, 0, 0);
            }
            BufferedImage image = reader.read(0, param);
            if (image == null) {
                throw new ReportComputeException("Cannot read image data.");
            }
            return image;
        } finally {
            if (reader != null) {
                reader.dispose();
            }
            imageInput.close();
        }
    }
}
