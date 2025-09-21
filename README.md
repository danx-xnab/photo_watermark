# 图片水印工具 (Photo Watermark Tool)

这是一个Java命令行程序，可以批量为图片添加水印。水印内容基于图片的EXIF信息中的拍摄时间（年月日），用户可以自定义字体大小、颜色和位置。

## 功能特点

- 读取图片的EXIF信息，提取拍摄时间作为水印
- 支持自定义字体大小、颜色和位置
- 可处理单个图片文件或整个目录下的所有图片
- 处理后的图片保存在原目录名_watermark的子目录中
- 支持常见图片格式：JPG、PNG、BMP

## 环境要求

- Java 8 或更高版本
- Maven 3.6 或更高版本

## 安装方法

1. 克隆仓库
   ```bash
   git clone https://github.com/your-username/photo-watermark.git
   cd photo-watermark
   ```

2. 编译项目
   ```bash
   mvn clean package
   ```

3. 编译完成后，在`target`目录下会生成可执行的JAR文件：`photo-watermark-1.0-SNAPSHOT-jar-with-dependencies.jar`

## 使用方法

1. 运行程序
   ```bash
   java -jar target/photo-watermark-1.0-SNAPSHOT-jar-with-dependencies.jar
   ```

2. 按照提示输入以下信息：
   - 图片文件路径（可以是单个文件或目录）
   - 水印字体大小（默认：24）
   - 水印字体颜色（black/blue/red/green/yellow，默认：black）
   - 水印位置（top-left/center/bottom-right，默认：bottom-right）

3. 程序会自动处理图片并将结果保存在原目录名_watermark的子目录中

## 依赖项

- [Apache Commons Imaging](https://commons.apache.org/proper/commons-imaging/) - 用于提取EXIF信息
- [Apache Commons IO](https://commons.apache.org/proper/commons-io/) - 用于文件操作

## 示例

假设你有一个包含图片的目录`D:\photos`，运行程序后，处理后的图片会保存在`D:\photos_watermark`目录中。

## 注意事项

- 如果图片没有EXIF信息或无法提取拍摄时间，程序会使用当前日期作为水印
- 程序会跳过不支持的文件格式
- 请确保有足够的磁盘空间来保存处理后的图片

## 许可证

本项目采用MIT许可证 - 详见[LICENSE](LICENSE)文件

## 作者

[Your Name]