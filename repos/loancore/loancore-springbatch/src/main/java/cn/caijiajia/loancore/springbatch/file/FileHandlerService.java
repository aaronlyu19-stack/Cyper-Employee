package cn.caijiajia.loancore.springbatch.file;

import cn.caijiajia.loancore.springbatch.config.ErrorResponseEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Optional;

/**
 * @author zfl
 * @date 2024/10/17 11:38
 */
@Slf4j
@Component
public class FileHandlerService {
    @Autowired
    List<IFileHandler> iFileHandlers;

    private IFileHandler iFileHandler;

    private IFileHandler getFileHandler(String fileType){
        Optional<IFileHandler> first = this.iFileHandlers.stream()
                .filter(fileHandler -> fileHandler.support(fileType))
                .findFirst();
        if(first.isPresent()){
            return first.get();
        }
        throw new CjjServerException(ErrorResponseEnum.INNER_ERROR.getCode(),String.format(ErrorResponseEnum.INNER_ERROR.getMsgTemplate(),iFileHandler,fileType));
    }

    public InputStream read(String bucketName, String fileKey,String fileType) throws Exception {
        try {
            IFileHandler fileHandler = getFileHandler(fileType);
            return fileHandler.read(bucketName,fileKey);
        }catch (Exception e){
            log.warn("文件读取失败,bucketName:{},fileKey:{},fileType:{}",bucketName,fileKey,fileType,e);
            throw e;
        }

    }

    public void createBatchTmpFile(String bucketName, String fileKey,String fileType) throws Exception {
        log.debug("createBatchTmpFile() 参数 invoking bucketName:{},fileKey:{},fileType:{}",bucketName,fileKey,fileType );
        IFileHandler fileHandler = getFileHandler(fileType);
        fileHandler.createFile(bucketName,fileKey);
        log.debug("createBatchTmpFile() invoked");
    }

    public Boolean doesObjectExist(String bucketName, String fileKey,String fileType) {
        log.debug("doesObjectExist() 参数 invoking bucketName:{},fileKey:{},fileType:{}",bucketName,fileKey,fileType );
        IFileHandler fileHandler = getFileHandler(fileType);
        Boolean res = fileHandler.doesObjectExist(bucketName,fileKey);
        log.debug("doesObjectExist() invoked res:[{}]", res);
        return res;
    }

    public Long refresh(String bucketName,String fileKey,String fileType, Long position) {
        log.debug("refresh() 参数 invoking fileKey:{},fileType:{},position:{}",fileKey,fileType,position);
        IFileHandler fileHandler = getFileHandler(fileType);
        Long newPosition = fileHandler.refresh(bucketName,fileKey,position);
        log.debug("refresh() invoked newPosition:[{}]", newPosition);
        return newPosition;
    }

    public void delete(String bucketName, String fileKey,String fileType) {
        log.debug("delete() 参数 invoking bucketName:{},fileKey:{},fileType:{}",bucketName,fileKey,fileType );
        IFileHandler fileHandler = getFileHandler(fileType);
        fileHandler.delete(bucketName,fileKey);
        log.debug("delete() invoked");
    }

    public Long append(String bucketName,String fileKey,String fileType, ByteBuffer byteBuffer, Long position) throws Exception {
        log.debug("append() invokeing");
        IFileHandler fileHandler = getFileHandler(fileType);
        Long newPosition = fileHandler.appendWrite(bucketName,fileKey, byteBuffer, position);
        log.debug("append() invoked position:[{}]", newPosition);
        return newPosition;
    }


}
