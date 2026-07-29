package cn.caijiajia.loancore.springbatch.file;

import java.io.InputStream;
import java.nio.ByteBuffer;

/**
 * @author zfl
 * @date 2024/10/17 10:02
 */
public interface IFileHandler {

    InputStream read(String bucketName, String fileKey) throws Exception;

    Boolean write(String bucketName, String fileKey, InputStream inputStream, String dir) throws Exception;

    //
    void delete(String bucketName, String fileKey);

    //
    void move(String bucketName,String src, String target);

    Boolean support(String fileType);

    Long appendWrite(String bucketName, String fileKey, ByteBuffer buffer, Long newPosition) throws Exception;

    //
    void truncate(String bucketName, String path, Long position) throws Exception;

    Boolean supportTruncate();

    void createFile(String bucketName, String fileKey) throws Exception;

    //
    Boolean doesObjectExist(String bucketName, String fileKey);

    //
    Long refresh(String bucketName, String path, Long position);
}
