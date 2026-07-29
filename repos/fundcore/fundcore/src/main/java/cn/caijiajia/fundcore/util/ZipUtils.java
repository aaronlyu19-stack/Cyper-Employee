package cn.caijiajia.fundcore.util;

import cn.caijiajia.framework.exceptions.CjjServerException;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.io.inputstream.ZipInputStream;
import net.lingala.zip4j.model.LocalFileHeader;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.CompressionMethod;
import net.lingala.zip4j.model.enums.EncryptionMethod;
import org.apache.commons.io.IOUtils;

import java.io.*;
import java.util.List;

public class ZipUtils {
    //获取加密压缩包的文件流 过滤目录 并且只扫描当前根目录
    public List<FileEntry> extract(InputStream inputStream,String password){
        //
        LocalFileHeader nextEntry;
        List <FileEntry> fileEntries = Lists.newArrayList();
        try (ZipInputStream zipInputStream = new ZipInputStream(inputStream,password.toCharArray())){
            while ((nextEntry=zipInputStream.getNextEntry())!=null){
                if(nextEntry.isDirectory()){
                    continue;
                }
                ByteArrayOutputStream byteArrayOutputStream=new ByteArrayOutputStream();
                IOUtils.copy(zipInputStream,byteArrayOutputStream);
                ByteArrayInputStream byteArrayInputStream=new ByteArrayInputStream(byteArrayOutputStream.toByteArray());
                fileEntries.add(FileEntry.builder().fileName(nextEntry.getFileName()).inputStream(byteArrayInputStream).build()) ;
            }
        } catch (IOException e) {
            throw new CjjServerException(1001,"加压压缩文件异常",e);
        }
        return fileEntries;
    }
    @Builder
    @Getter
    public static class FileEntry{
        private String fileName;
        private InputStream inputStream;
    }


    /**
     * 压缩多个文件到ZIP（使用AES加密）
     * @param sourceFiles 要压缩的文件列表
     * @param targetZipPath 生成的ZIP文件路径
     * @param password 压缩密码（null表示不加密）
     */
    public static void compress(List<File> sourceFiles, String targetZipPath, String password) throws ZipException {
        if (sourceFiles == null || sourceFiles.isEmpty()) {
            throw new ZipException("源文件列表不能为空");
        }

        ZipParameters zipParameters = new ZipParameters();
        zipParameters.setCompressionMethod(CompressionMethod.DEFLATE);
        zipParameters.setEncryptFiles(password != null);

        if (password != null) {
            zipParameters.setEncryptionMethod(EncryptionMethod.AES);
        }

        try {
            ZipFile zipFile = new ZipFile(targetZipPath, password != null ? password.toCharArray() : null);

            for (File file : sourceFiles) {
                if (file == null || !file.exists()) {
                    continue;
                }
                if (file.isDirectory()) {
                    zipFile.addFolder(file, zipParameters);
                } else {
                    zipFile.addFile(file, zipParameters);
                }
            }
        } catch (ZipException e) {
            throw new ZipException("压缩失败: " + e.getMessage());
        }
    }

    /**
     * 解压ZIP文件到指定目录
     * @param inputStream ZIP文件输入流
     * @param destPath 解压目标路径
     * @param password 解压密码（null表示无密码）
     * @return 解压后的所有文件列表
     */
    public static List<File> decompress(InputStream inputStream, String destPath, String password) throws IOException {
        List<File> extractedFiles = Lists.newArrayList();
        File tempZipFile = null;
        
        try {
            File destDir = new File(destPath);
            if (!destDir.exists()) {
                destDir.mkdirs();
            }

            tempZipFile = File.createTempFile("zip_", ".zip");
            try (FileOutputStream fos = new FileOutputStream(tempZipFile)) {
                IOUtils.copy(inputStream, fos);
            }

            ZipFile zipFile = new ZipFile(tempZipFile, password != null ? password.toCharArray() : null);

            zipFile.extractAll(destPath);

            collectFiles(destDir, extractedFiles);

            return extractedFiles;
        } catch (ZipException e) {
            throw new CjjServerException(1001, "解压缩文件异常: " + e.getMessage(), e);
        } finally {
            if (tempZipFile != null && tempZipFile.exists()) {
                tempZipFile.delete();
            }
        }
    }

    /**
     * 递归收集目录下所有文件（不包括子目录）
     * @param dir 目标目录
     * @param fileList 收集到的文件列表
     */
    private static void collectFiles(File dir, List<File> fileList) {
        if (dir.isFile()) {
            fileList.add(dir);
            return;
        }
        
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    collectFiles(file, fileList);
                } else {
                    fileList.add(file);
                }
            }
        }
    }

}
