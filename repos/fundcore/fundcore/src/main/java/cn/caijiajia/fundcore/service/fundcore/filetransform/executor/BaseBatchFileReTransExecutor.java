package cn.caijiajia.fundcore.service.fundcore.filetransform.executor;

import cn.caijiajia.fundcore.bo.filetransform.FileReTransResultBo;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.BatchExecuteService;
import cn.caijiajia.fundcore.service.fundcore.converter.ConverterService;
import cn.caijiajia.fundcore.service.fundcore.filetransform.exception.FileReTransParseException;
import cn.caijiajia.fundcore.util.FundCoreUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import java.util.List;
@Slf4j
public abstract class BaseBatchFileReTransExecutor<T,R> extends DefaultChainExecutor<T> implements ContextFileTransExecutor<T> {
    @Autowired
    private BatchExecuteService executorService;

    private Integer threadNum=20;

    private Integer maxProcess=1000;


    public BaseBatchFileReTransExecutor(ConverterService converterService, ApplicationContext applicationContext) {
        super(converterService, applicationContext);
    }

    /**
     * 批量文件的上下文支持json | ,等分隔属性 如果分隔属性值不存在必须为"" 否则回出现异常
     * @param context
     */
    @Override
    public void record(String context) throws FileReTransParseException {
        if(StringUtils.isBlank(context)){
            return;
        }
        if(context.startsWith("{")&&context.endsWith("}")){
            try {
                JSONObject jsonObject = JSONObject.parseObject(context);
                threadNum= ObjectUtils.defaultIfNull(jsonObject.getInteger("threadNum"),threadNum);
                maxProcess= ObjectUtils.defaultIfNull(jsonObject.getInteger("maxProcess"),maxProcess);
            } catch (Exception e) {
                throw new FileReTransParseException("配置解析异常",e);
            }
        }
    }

    protected void recordJson(JSONObject jsonObject){
        return;
    }

    protected void recordFiled(String[] fileds){
        return;
    }

    @Override
    public FileReTransResultBo exec(T e) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        List <R> rs = parseSource((T) e);
        if(CollectionUtils.isEmpty(rs)){
            log.warn("批量执行语法内容为空 执行内容={}",e);
        }else {
            log.info("批量执行内容={}",rs);
        }
        Boolean execute = executorService.execute(rs, r -> {
            FundCoreUtils.warpDb(()->BaseBatchFileReTransExecutor.super.exec0(r),bank).run();
            return true;
        }, threadNum, maxProcess);
        FileReTransResultBo fileTransResultBo = new FileReTransResultBo();
        fileTransResultBo.setExecStatus(execute);
        fileTransResultBo.setDescribe(execute?null:"跑批错误");
        return fileTransResultBo;
    }

    protected abstract List<R> parseSource(T e);
}
