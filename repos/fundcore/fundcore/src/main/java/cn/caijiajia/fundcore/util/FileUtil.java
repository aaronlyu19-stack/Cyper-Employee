package cn.caijiajia.fundcore.util;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import com.google.common.base.Strings;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Created by zhanghao on 2019/7/26.
 */
@Slf4j
public class FileUtil {

    private static final int BUFFER_SIZE = 2 * 1024;

    public static final String LINE_SEPARATOR = System.getProperty("line.separator");

    private FileUtil() {

    }

    public static String inputStreamToString(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return null;
        }
        try (ByteArrayOutputStream result = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) != -1) {
                result.write(buffer, 0, length);
            }
            return result.toString(StandardCharsets.UTF_8.name());
        }
    }

    /**
     * 读取文件内容
     *
     * @param in 输入流
     * @return 文件内容
     */
    public static String readFileByInputStream(InputStream in) {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(in));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append(LINE_SEPARATOR);
            }
            return sb.toString();
        } catch (Exception e) {
            log.warn("readFileByInputStream,异常", e);
            throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
        }
    }


    /**
     * 在指定目录创建空zip文件
     *
     * @throws Exception
     */
    public static File createEmptyzip(String folderPath, String fileName) throws Exception {
        ZipOutputStream zoutput = null;
        try {
            File folder = new File(folderPath);
            File file = new File(folderPath, fileName);
            if (!folder.exists()) {
                folder.mkdir();
            }
            file.createNewFile();
            FileOutputStream fOutputStream = new FileOutputStream(file);
            zoutput = new ZipOutputStream(fOutputStream);
            return file;
        } finally {
            if (Objects.nonNull(zoutput)){
                zoutput.closeEntry();
                zoutput.close();
            }
        }
    }

    public static void toZip(String srcDir, OutputStream out, boolean keepDirStructure) throws RuntimeException {
        try (ZipOutputStream zos = new ZipOutputStream(out)){
            File sourceFile = new File(srcDir);
            compress(sourceFile, zos, sourceFile.getName(), keepDirStructure);
        } catch (Exception e) {
            throw new RuntimeException("zip error from ZipUtils", e);
        }
    }

    /**
     * 递归压缩方法
     *
     * @param sourceFile       源文件
     * @param zos              zip输出流
     * @param name             压缩后的名称
     * @param KeepDirStructure 是否保留原来的目录结构,true:保留目录结构;
     *                         false:所有文件跑到压缩包根目录下(注意：不保留目录结构可能会出现同名文件,会压缩失败)
     * @throws Exception
     */
    private static void compress(File sourceFile, ZipOutputStream zos, String name,
                                 boolean KeepDirStructure) throws Exception {
        byte[] buf = new byte[BUFFER_SIZE];
        if (sourceFile.isFile()) {
            // 向zip输出流中添加一个zip实体，构造器中name为zip实体的文件的名字
            zos.putNextEntry(new ZipEntry(name));
            // copy文件到zip输出流中
            int len;
            FileInputStream in = new FileInputStream(sourceFile);
            while ((len = in.read(buf)) != -1) {
                zos.write(buf, 0, len);
            }
            // Complete the entry
            zos.closeEntry();
            in.close();
        } else {
            File[] listFiles = sourceFile.listFiles();
            if (listFiles == null || listFiles.length == 0) {
                // 需要保留原来的文件结构时,需要对空文件夹进行处理
                if (KeepDirStructure) {
                    // 空文件夹的处理
                    zos.putNextEntry(new ZipEntry(name + "/"));
                    // 没有文件，不需要文件的copy
                    zos.closeEntry();
                }

            } else {
                for (File file : listFiles) {
                    // 判断是否需要保留原来的文件结构
                    if (KeepDirStructure) {
                        // 注意：file.getName()前面需要带上父文件夹的名字加一斜杠,
                        // 不然最后压缩包中就不能保留原来的文件结构,即：所有文件都跑到压缩包根目录下了
                        compress(file, zos, name + "/" + file.getName(), KeepDirStructure);
                    } else {
                        compress(file, zos, file.getName(), KeepDirStructure);
                    }

                }
            }
        }
    }

    /**
     * 递归创建文件
     *
     * @param fileName
     * @param height
     * @throws IOException
     */
    public static void createFileRecursion(String fileName, Integer height) {
        try {
            Path path = Paths.get(fileName);
            if (Files.exists(path)) {
                // 如果文件存在
                return;
            }
            if (Files.exists(path.getParent())) {
                // 如果父级文件存在，直接创建文件
                if (height == 0) {
                    Files.createFile(path);
                } else {
                    Files.createDirectory(path);
                }
            } else {
                createFileRecursion(path.getParent().toString(), height + 1);
                createFileRecursion(fileName, height);
            }
        } catch (Exception e) {

        }
    }

    /**
     * 解析文本字符串，并封装到传入的实体中
     *
     * @param fileStr
     * @param separator
     * @param filedIndexMap
     * @param clz
     * @param <T>
     * @return
     */
    public static <T> List<T> parseFile(String fileStr, String separator, Map<String, Integer> filedIndexMap, Class<T> clz) {
        if (Strings.isNullOrEmpty(fileStr)) {
            return new ArrayList<>();
        }

        Field[] declaredFields = clz.getDeclaredFields();
        Scanner in = null;
        try {
            List<T> list = new ArrayList<>();
            in = new Scanner(fileStr.trim());
            while (in.hasNextLine()) {
                String str = in.nextLine();
                String[] dataStr = str.split(separator);
                T o = clz.newInstance();
                for (Field field : declaredFields) {
                    if (filedIndexMap.containsKey(field.getName())) {
                        int index = filedIndexMap.get(field.getName());
                        field.setAccessible(true);
                        field.set(o, dataStr[index]);
                    }
                }
                list.add(o);
            }
            return list;
        } catch (Exception e) {
            log.warn("parseFile,异常", e);
            throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
        } finally {
            if (in != null) {
                in.close();
            }
        }
    }

}
