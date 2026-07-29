package cn.caijiajia.fundcore.service.fundcore.filetransform.executor;

import cn.caijiajia.fundcore.bo.filetransform.FileReTransResultBo;
import cn.caijiajia.fundcore.service.fundcore.converter.ConverterService;
import cn.caijiajia.fundcore.service.fundcore.filetransform.exception.FileReTransParseException;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SpringHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.expression.ExpressionException;

public class ConfigFileReTransExecutor extends DefaultChainExecutor implements ContextFileTransExecutor{
    private ApplicationContext applicationContext;
    private ConverterService converterService;
    @Autowired
    private SpringHelper springHelper;

    private String nextContext;

    private Boolean isFirst=true;
    @Autowired
    public ConfigFileReTransExecutor(ConverterService converterService, ApplicationContext applicationContext) {
        super(converterService, applicationContext);
        this.applicationContext=applicationContext;
        this.converterService=converterService;
    }

    /**
     * 支持基于配置bean获取配置 也就是spel格式,
     * 至于为了去spel是因为这个格式比较容易实现 如果配置了config他回替换掉接下的第一个配置的上下文内容为config的内容
     * @param context
     * @throws FileReTransParseException
     */
    @Override
    public void record(String context) throws FileReTransParseException {
        try {
            Object request = springHelper.request(context, null);
            if(request instanceof String){
                nextContext=(String)request;
            }else {
                nextContext=converterService.getConversionService().convert(request,String.class);
            }
        } catch (ExpressionException e) {
            throw new FileReTransParseException("配置config错误"+context,e);
        }
    }

    @Override
    public FileReTransResultBo exec(Object e) {
        return super.exec(e);
    }

    @Override
    protected void parseFileTransExecutor(String context, ContextFileTransExecutor contextFileTransExecutor) throws FileReTransParseException {
        if(isFirst){
            contextFileTransExecutor.record(nextContext);
            isFirst=false;
        }else {
            super.parseFileTransExecutor(context,contextFileTransExecutor);
        }
    }
}
