package cn.caijiajia.fundcore.service.fundcore.filetransform.executor;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.filetransform.FileReTransResultBo;
import cn.caijiajia.fundcore.service.fundcore.converter.ConverterService;
import cn.caijiajia.fundcore.service.fundcore.filetransform.exception.FileReTransParseException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ResolvableType;
import org.springframework.core.convert.ConversionService;
@RequiredArgsConstructor
public abstract class ChainExecutor<T> implements FileTransExecutor<T> {
    private final ConverterService converterService;

    private volatile ChainExecutorContext head;

    @Override
    public FileReTransResultBo exec(T e) {
        if(head==null){
            throw new CjjClientException(1001,"还未有可以支持的文件传输类型");
        }
        return exec0(e);
    }

    protected FileReTransResultBo exec0(Object e){
        return head.exec(e);
    }


    public synchronized void  addFist(FileTransExecutor fileTransExecutor){
        ChainExecutorContext chainExecutorContext = new ChainExecutorContext();
        chainExecutorContext.fileTransExecutor=fileTransExecutor;
        if(head!=null){
            chainExecutorContext.next=head;
        }
        head=chainExecutorContext;
    }

    public synchronized void addLast(FileTransExecutor fileTransExecutor){
        ChainExecutorContext chainExecutorContext = new ChainExecutorContext();
        chainExecutorContext.fileTransExecutor=fileTransExecutor;
        ChainExecutorContext currentContext = findCurrentContext();
        if(currentContext==null){
            head=chainExecutorContext;
        }else {
            currentContext.next=chainExecutorContext;
        }
    }

    public abstract void parser(String source) throws FileReTransParseException;



    private synchronized ChainExecutorContext findCurrentContext(){
        if(head!=null){
            ChainExecutorContext current=head;
            while (current.next!=null) {
                current=current.next;
            }
            return current;
        }else {
            return null;
        }
    }
    @SuppressWarnings("all")
    private class ChainExecutorContext implements FileTransExecutor{
        private FileTransExecutor fileTransExecutor;

        private ChainExecutorContext next;

        @Override
        public FileReTransResultBo exec(Object e) {
            ResolvableType generic = ResolvableType.forType(fileTransExecutor.getClass()).as(FileTransExecutor.class).getGeneric(0);
            FileReTransResultBo result=null;
            if(e==null||generic.isAssignableFrom(ResolvableType.forType(e.getClass()))){
                result=fileTransExecutor.exec(e);
            }else {
                //尝试转换一波
                ConversionService conversionService = ChainExecutor.this.converterService.getConversionService();
                if(conversionService.canConvert(e.getClass(),generic.resolve())){
                    result=fileTransExecutor.exec(conversionService.convert(e,generic.resolve()));
                }else {
                    throw new CjjClientException(1001,"配置参数错误 不支持允许这个链路的运行方式");
                }
            }
            if(next!=null){
                return next.exec(result.getResult());
            }
            if(result instanceof FileReTransResultBo){
                return (FileReTransResultBo)result;
            }
            FileReTransResultBo fileTransResultBo = new FileReTransResultBo();
            fileTransResultBo.setExecStatus(true);
            fileTransResultBo.setResult(result);
            return fileTransResultBo;
        }
    }
}
