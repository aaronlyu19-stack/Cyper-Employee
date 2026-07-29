package cn.caijiajia.loancore.springbatch.file;

import cn.caijiajia.cloud.service.oss.api.OssService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * @author zfl
 * @date 2024/10/17 10:31
 */
@Slf4j
@Component
public class OssFileHandlerImpl implements IFileHandler {
    @Value("${caijiajia.oss.append.cache:131072}")
    private int cacheSize;
    private final ThreadLocal<ByteBuffer> threadLocal = ThreadLocal.withInitial(() -> ByteBuffer.allocate(OssFileHandlerImpl.this.cacheSize));
    @Autowired
    private OssService ossService;

    public InputStream read(String bucketName, String fileKey) throws Exception {
        try {
            return ossService.downloadFile(bucketName, fileKey);
        } catch (Exception e) {
            log.warn("读取文件异常:bucketName:{},fileKey:{}", bucketName, fileKey);
            throw e;
        }
    }

    public Boolean write(String bucketName, String fileKey, InputStream inputStream, String dir) throws Exception {
        return this.ossService.uploadFile(bucketName, this.convertFilePath(dir) + this.convertFilePath(fileKey), (File) null);
    }

    public void delete(String bucketName, String fileKey) {
        this.ossService.delete(bucketName, this.convertFilePath(fileKey));
    }

    public void move(String bucketName, String src, String target) {
        this.ossService.copyObject(bucketName, this.convertFilePath(src), bucketName, this.convertFilePath(target));
    }

    public Boolean support(String protocol) {
        return "oss".equals(protocol);
    }

    public Long appendWrite(String bucketName, String path, ByteBuffer buffer, Long newPosition) throws Exception {
        ByteBuffer cache = this.threadLocal.get();
        int srcPosition = buffer.capacity();
        int cachePosition = cache.position();
        int position = srcPosition + cachePosition;
        if (position >= this.cacheSize) {
            log.info("当前缓冲区存在字节为:[{}],append后缓冲区大小为[{}],超过缓冲区大小[{}]，自动推送!", new Object[]{cachePosition, position, this.cacheSize});
            ByteBuffer bf = ByteBuffer.allocate(position);
            cache.flip();
            byte[] by = new byte[cachePosition];
            cache.get(by);
            bf.put(by).put(buffer.array());
            newPosition = this.doAppend(bucketName, path, bf, newPosition);
            this.doClear();
        } else {
            log.debug("当前缓冲区存在字节为:[{}],append后缓冲区大小为[{}]，未超过缓冲区大小[{}],append进缓冲区!", new Object[]{cachePosition, position, this.cacheSize});
            cache.put(buffer.array());
        }

        return newPosition;
    }

    public Long refresh(String bucketName, String path, Long position) {
        ByteBuffer cache = this.threadLocal.get();
        log.info("刷新当前缓冲区,当前缓冲区字节数为:[{}]", cache.position());
        cache.flip();
        byte[] limitByte = new byte[cache.limit()];
        cache.get(limitByte);
        Long newPosition = this.doAppend(bucketName, path, ByteBuffer.wrap(limitByte), position);
        this.doClear();
        return newPosition;
    }

    private Long doAppend(String bucketName, String path, ByteBuffer buffer, Long newPosition) {
        return this.ossService.appendObject(bucketName, this.convertFilePath(path), new ByteArrayInputStream(buffer.array()), newPosition).getNextPosition();
    }

    private void doClear() {
        this.threadLocal.set(ByteBuffer.allocate(this.cacheSize));
    }


    public void truncate(String bucketName, String path, Long position) throws Exception {
        log.warn("oss 不支持文件截断，先把文件下载到本地，截断后，然后上传！");

        InputStream in = this.ossService.downloadFile(bucketName, this.convertFilePath(path));
        File file = new File(path);
        if (!file.getParentFile().exists()) {
            if (file.getParentFile().mkdirs()) {
                log.error("文件目录创建失败");
            }
        }

        if (file.exists()) {
            Files.delete(file.toPath());
        }

        try {
            if (file.createNewFile()) {
                log.error("文件创建失败!");
            }
            FileUtils.copyInputStreamToFile(in, file);
        } catch (Exception var15) {
            log.error("文件下载失败!", var15);
        } finally {
            try {
                in.close();
            } catch (IOException var14) {
                log.error("文件关闭失败！", var14);
            }

        }

        RandomAccessFile randomAccessFile = new RandomAccessFile(file, "rw");
        FileChannel channel = randomAccessFile.getChannel();
        channel.truncate(position);
        channel.close();
        log.info("文件截断完毕，开始上传文件");
        this.delete(bucketName, path);
        if (position == 0L) {
            this.ossService.appendObject(bucketName, this.convertFilePath(path), new ByteArrayInputStream(new byte[0]), 0L).getNextPosition();
        } else {
            this.write(bucketName, path, Files.newInputStream(Paths.get(path)), "");
        }

        log.info("文件已写入oss，删除本地缓存文件");
        Files.delete(file.toPath());
    }

    public Boolean supportTruncate() {
        return Boolean.FALSE;
    }

    public void createFile(String bucketName, String filePath) throws Exception {
        this.ossService.appendObject(bucketName, this.convertFilePath(filePath), new ByteArrayInputStream(new byte[0]), 0L).getNextPosition();
    }

    private String convertFilePath(String filePath) {
        if (filePath.contains("\\")) {
            log.warn("File path contain '\\' oss not support, convert to '/' ");
            filePath = filePath.replaceAll("\\\\", "/");
        }

        return filePath;
    }

    public Boolean doesObjectExist(String bucketName, String objectName) {
        return this.ossService.doesObjectExist(bucketName, this.convertFilePath(objectName));
    }


}
