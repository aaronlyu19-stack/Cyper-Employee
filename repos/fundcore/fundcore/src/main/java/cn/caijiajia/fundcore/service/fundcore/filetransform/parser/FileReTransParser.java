package cn.caijiajia.fundcore.service.fundcore.filetransform.parser;

import cn.caijiajia.fundcore.bo.filetransform.FileReTransBo;
import cn.caijiajia.fundcore.service.fundcore.filetransform.DefaultExecutor;
import cn.caijiajia.fundcore.service.fundcore.filetransform.Executor;
import cn.caijiajia.fundcore.service.fundcore.filetransform.exception.FileReTransParseException;
import cn.caijiajia.fundcore.service.fundcore.filetransform.executor.FileTransExecutor;
import cn.caijiajia.fundcore.service.fundcore.filetransform.extactor.FileSourceExtractor;
import cn.caijiajia.fundcore.service.fundcore.filetransform.notifier.*;
import org.springframework.beans.factory.FactoryBean;

public interface FileReTransParser {
   default Executor parserAll(FileReTransBo fileReTransBo){
       return new DefaultExecutor(this,fileReTransBo);
   };

    FileSourceExtractor parserExtractor(FileReTransBo fileReTransBo) throws FileReTransParseException;

    FileTransExecutor parserExecutor(FileReTransBo fileReTransBo) throws FileReTransParseException;

    /**
     *
     * @param fileReTransBo
     * @return 返回 传输结果通知器这个方法不允许返回{@link FileParserExceptionNotifier}
     */
    FileResultNotifier parserNotifier(FileReTransBo fileReTransBo) throws FileReTransParseException;

}
