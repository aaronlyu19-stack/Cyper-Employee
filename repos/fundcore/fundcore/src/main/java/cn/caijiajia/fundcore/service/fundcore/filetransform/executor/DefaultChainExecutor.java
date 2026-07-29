package cn.caijiajia.fundcore.service.fundcore.filetransform.executor;

import cn.caijiajia.fundcore.service.fundcore.converter.ConverterService;
import cn.caijiajia.fundcore.service.fundcore.filetransform.exception.FileReTransParseException;
import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import java.util.List;

public class DefaultChainExecutor<T>  extends ChainExecutor<T> {
    private ApplicationContext applicationContext;

    private ExecutorMapper executorMapper;

    @Autowired
    public DefaultChainExecutor(ConverterService converterService, ApplicationContext applicationContext) {
        super(converterService);
        this.applicationContext=applicationContext;
        executorMapper=applicationContext.getBean(ExecutorMapper.class);
    }

    /**
     *解析执行器的配置方式 格式类型为责任链路模式 字符串格式类型于这种
     * type[(context)]-type[(context)]
     * @param source
     * @throws FileReTransParseException 解析异常时抛出
     */
    @Override
    public void parser(String source) throws FileReTransParseException {
        //解析内容
        String separator="-";
        //单字节逐渐遍历性能更好 但是为了实现简单不使用这种方式
        List<String> split = Splitter.on(separator).splitToList(source);
        for (int i = 0; i < split.size(); i++) {
            String content = split.get(i);
            String context=content;
            if(content.contains("(")){
                int startIndex = content.indexOf("(");
                int endIndex=content.lastIndexOf(")");
                if(endIndex<0){
                    throw new FileReTransParseException("格式不正确类型名中不允许出现(格式的内容"+content);
                }
                context=content.substring(startIndex+1,endIndex);
                content=content.substring(0,startIndex);
            }
            Class <? extends FileTransExecutor> map = executorMapper.map(content);
            //配置这个对象
            if(map==null){
                throw new FileReTransParseException("不支持的类型配置请检查 语法内容"+content);
            }
            try {
                FileTransExecutor bean = applicationContext.getAutowireCapableBeanFactory().createBean(map);
                if(bean instanceof ContextFileTransExecutor){
                    parseFileTransExecutor(context,(ContextFileTransExecutor)bean);
                }
                addLast(bean);
                if(bean instanceof ChainExecutor){
                    //如果是这个是链路上下文说明后面的内容需要配这个上下文处理 这执行这个方法
                    source= Joiner.on(separator).join(split.subList(i+1,split.size()));
                    ((ChainExecutor)bean).parser(source);
                    break;
                }
            } catch (Exception e) {
                if(e instanceof FileReTransParseException){
                    throw  e;
                }else{
                    throw new FileReTransParseException("无法加载对于的类型配置 classname="+map.getSimpleName(),e);
                }
            }
        }
    }

    protected void parseFileTransExecutor(String context,ContextFileTransExecutor contextFileTransExecutor) throws FileReTransParseException {
        contextFileTransExecutor.record(context);
    }
}
