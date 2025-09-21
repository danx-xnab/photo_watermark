package com.photowatermark;

import org.apache.commons.imaging.ImageReadException;
import org.apache.commons.imaging.Imaging;
import org.apache.commons.imaging.common.ImageMetadata;
import org.apache.commons.imaging.formats.jpeg.JpegImageMetadata;
import org.apache.commons.imaging.formats.tiff.TiffField;
import org.apache.commons.imaging.formats.tiff.TiffImageMetadata;
import org.apache.commons.io.FileUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class PhotoWatermarkApp {

    // 支持的图片格式
    private static final List<String> SUPPORTED_IMAGE_FORMATS = Arrays.asList("jpg", "jpeg", "png", "bmp");
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        // 获取用户输入的图片文件路径
        System.out.print("请输入图片文件路径: ");
        String inputPath = scanner.nextLine();
        File inputFile = new File(inputPath);
        
        // 检查输入路径是否存在
        if (!inputFile.exists()) {
            System.out.println("错误: 输入的路径不存在。");
            return;
        }
        
        // 获取字体大小
        System.out.print("请输入水印字体大小 (默认: 24): ");
        String fontSizeStr = scanner.nextLine();
        int fontSize = fontSizeStr.isEmpty() ? 24 : Integer.parseInt(fontSizeStr);
        
        // 获取字体颜色
        System.out.print("请输入水印字体颜色 (black/blue/red/green/yellow, 默认: black): ");
        String fontColorStr = scanner.nextLine().toLowerCase();
        Color fontColor = getColorByName(fontColorStr.isEmpty() ? "black" : fontColorStr);
        
        // 获取水印位置
        System.out.print("请输入水印位置 (top-left/center/bottom-right, 默认: bottom-right): ");
        String positionStr = scanner.nextLine().toLowerCase();
        WatermarkPosition position = getPositionByName(positionStr.isEmpty() ? "bottom-right" : positionStr);
        
        // 处理图片
        try {
            processImages(inputFile, fontSize, fontColor, position);
            System.out.println("水印添加完成！");
        } catch (Exception e) {
            System.out.println("处理图片时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
        
        scanner.close();
    }
    
    // 根据颜色名称获取Color对象
    private static Color getColorByName(String colorName) {
        switch (colorName) {
            case "blue": return Color.BLUE;
            case "red": return Color.RED;
            case "green": return Color.GREEN;
            case "yellow": return Color.YELLOW;
            default: return Color.BLACK;
        }
    }
    
    // 根据位置名称获取WatermarkPosition枚举
    private static WatermarkPosition getPositionByName(String positionName) {
        switch (positionName) {
            case "top-left": return WatermarkPosition.TOP_LEFT;
            case "center": return WatermarkPosition.CENTER;
            case "bottom-right": return WatermarkPosition.BOTTOM_RIGHT;
            default: return WatermarkPosition.BOTTOM_RIGHT;
        }
    }
    
    // 处理图片文件或目录
    private static void processImages(File input, int fontSize, Color fontColor, WatermarkPosition position) throws IOException {
        if (input.isDirectory()) {
            // 处理目录
            File[] files = input.listFiles();
            if (files != null) {
                // 创建输出目录
                File outputDir = new File(input.getParent(), input.getName() + "_watermark");
                if (!outputDir.exists()) {
                    outputDir.mkdirs();
                }
                
                for (File file : files) {
                    if (file.isFile() && isSupportedImage(file)) {
                        processSingleImage(file, outputDir, fontSize, fontColor, position);
                    }
                }
            }
        } else if (isSupportedImage(input)) {
            // 处理单个文件
            File outputDir = new File(input.getParent(), new File(input.getParent()).getName() + "_watermark");
            if (!outputDir.exists()) {
                outputDir.mkdirs();
            }
            processSingleImage(input, outputDir, fontSize, fontColor, position);
        } else {
            System.out.println("跳过不支持的文件: " + input.getPath());
        }
    }
    
    // 检查是否为支持的图片格式
    private static boolean isSupportedImage(File file) {
        String extension = getFileExtension(file).toLowerCase();
        return SUPPORTED_IMAGE_FORMATS.contains(extension);
    }
    
    // 获取文件扩展名
    private static String getFileExtension(File file) {
        String name = file.getName();
        int lastDotIndex = name.lastIndexOf(".");
        if (lastDotIndex > 0 && lastDotIndex < name.length() - 1) {
            return name.substring(lastDotIndex + 1);
        }
        return "";
    }
    
    // 处理单个图片
    private static void processSingleImage(File inputFile, File outputDir, int fontSize, Color fontColor, WatermarkPosition position) throws IOException {
        try {
            // 读取图片
            BufferedImage image = ImageIO.read(inputFile);
            
            // 提取EXIF信息中的拍摄时间
            String captureDate = extractCaptureDate(inputFile);
            
            // 如果没有找到拍摄时间，使用当前时间
            if (captureDate == null) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
                captureDate = dateFormat.format(new Date());
            }
            
            // 添加水印
            addWatermark(image, captureDate, fontSize, fontColor, position);
            
            // 保存处理后的图片
            String outputFileName = inputFile.getName();
            File outputFile = new File(outputDir, outputFileName);
            String formatName = getFileExtension(inputFile).toUpperCase();
            if (formatName.equals("JPG")) {
                formatName = "JPEG";
            }
            ImageIO.write(image, formatName, outputFile);
            
            System.out.println("已处理: " + inputFile.getName() + " -> " + outputFile.getPath());
        } catch (Exception e) {
            System.out.println("处理文件时出错: " + inputFile.getPath() + ", 错误: " + e.getMessage());
        }
    }
    
    // 从图片中提取拍摄日期
    private static String extractCaptureDate(File imageFile) throws IOException, ImageReadException {
        ImageMetadata metadata = Imaging.getMetadata(imageFile);
        
        if (metadata instanceof JpegImageMetadata) {
            JpegImageMetadata jpegMetadata = (JpegImageMetadata) metadata;
            TiffImageMetadata exif = jpegMetadata.getExif();
            
            if (exif != null) {
                // 尝试获取DateTimeOriginal字段 (36867)
                TiffField dateTimeOriginal = exif.findField(36867);
                if (dateTimeOriginal != null) {
                    String dateTimeStr = dateTimeOriginal.getStringValue();
                    return formatDateString(dateTimeStr);
                }
                
                // 尝试获取DateTime字段 (306)
                TiffField dateTime = exif.findField(306);
                if (dateTime != null) {
                    String dateTimeStr = dateTime.getStringValue();
                    return formatDateString(dateTimeStr);
                }
            }
        }
        
        return null;
    }
    
    // 格式化日期字符串
    private static String formatDateString(String dateTimeStr) {
        try {
            // EXIF日期格式通常为: yyyy:MM:dd HH:mm:ss
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy:MM:dd HH:mm:ss");
            Date date = inputFormat.parse(dateTimeStr);
            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyyMMdd");
            return outputFormat.format(date);
        } catch (ParseException e) {
            // 如果解析失败，尝试提取前8个字符
            if (dateTimeStr.length() >= 8) {
                return dateTimeStr.substring(0, 8).replace(":", "");
            }
            return null;
        }
    }
    
    // 添加水印到图片
    private static void addWatermark(BufferedImage image, String watermarkText, int fontSize, Color fontColor, WatermarkPosition position) {
        Graphics2D g2d = image.createGraphics();
        
        // 设置字体和颜色
        Font font = new Font("Arial", Font.BOLD, fontSize);
        g2d.setFont(font);
        g2d.setColor(fontColor);
        
        // 计算水印位置
        FontMetrics metrics = g2d.getFontMetrics(font);
        int textWidth = metrics.stringWidth(watermarkText);
        int textHeight = metrics.getHeight();
        int x = 0, y = 0;
        
        switch (position) {
            case TOP_LEFT:
                x = 10;
                y = metrics.getAscent() + 10;
                break;
            case CENTER:
                x = (image.getWidth() - textWidth) / 2;
                y = (image.getHeight() + textHeight) / 2 - metrics.getDescent();
                break;
            case BOTTOM_RIGHT:
                x = image.getWidth() - textWidth - 10;
                y = image.getHeight() - metrics.getDescent() - 10;
                break;
        }
        
        // 绘制水印
        g2d.drawString(watermarkText, x, y);
        
        // 释放资源
        g2d.dispose();
    }
    
    // 水印位置枚举
    private enum WatermarkPosition {
        TOP_LEFT,
        CENTER,
        BOTTOM_RIGHT
    }
}