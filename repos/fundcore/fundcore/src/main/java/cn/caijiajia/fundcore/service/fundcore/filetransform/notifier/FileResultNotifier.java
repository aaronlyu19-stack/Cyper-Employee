package cn.caijiajia.fundcore.service.fundcore.filetransform.notifier;

import cn.caijiajia.fundcore.bo.filetransform.FileReTransResultBo;

public interface FileResultNotifier<I> {
    Object notice(FileReTransResultBo<I> fileTransResultBo);
}
