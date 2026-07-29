package cn.caijiajia.fundcore.service.fundcore.filetransform.executor;

import cn.caijiajia.fundcore.bo.filetransform.FileReTransResultBo;

public interface FileTransExecutor<T> {
    FileReTransResultBo exec(T e);
}
