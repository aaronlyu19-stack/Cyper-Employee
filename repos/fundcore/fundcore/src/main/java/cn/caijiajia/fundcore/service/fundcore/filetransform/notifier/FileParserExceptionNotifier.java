package cn.caijiajia.fundcore.service.fundcore.filetransform.notifier;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.filetransform.FileReTransResultBo;
import cn.caijiajia.fundcore.service.fundcore.filetransform.exception.FileReTransParseException;

/**
 * 这个是在解析异常时的通知器 在解析器内不允许返回这个类
 */
public class FileParserExceptionNotifier implements FileResultNotifier {
    private Exception exception;

    public FileParserExceptionNotifier(Exception exception){
        this.exception=exception;
    }

    @Override
    public Object notice(FileReTransResultBo fileTransResultBo) {
        if(exception instanceof CjjException){
            throw (CjjException)exception;
        }else {
            if(exception instanceof FileReTransParseException){
                FileReTransParseException exception = (FileReTransParseException) this.exception;
                throw new CjjClientException(1001,"解析异常"+exception.getMessage(),exception);
            }else {
                throw new CjjServerException(1001,"系统未知异常",exception);
            }
        }
    }
}
