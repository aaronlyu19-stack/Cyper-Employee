package cn.caijiajia.fundcore.service.fundcore.filetransform.executor;

import cn.caijiajia.fundcore.service.fundcore.filetransform.exception.FileReTransParseException;

public interface ContextFileTransExecutor<T> extends FileTransExecutor<T> {

      void record(String context) throws FileReTransParseException;
}
