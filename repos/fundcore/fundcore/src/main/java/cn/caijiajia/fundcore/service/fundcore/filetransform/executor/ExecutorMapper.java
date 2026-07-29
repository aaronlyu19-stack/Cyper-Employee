package cn.caijiajia.fundcore.service.fundcore.filetransform.executor;

public interface ExecutorMapper {
    Class<? extends FileTransExecutor> map(String name);
}
