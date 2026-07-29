package cn.caijiajia.fundcore.service.fundcore.filetransform.executor;

import cn.caijiajia.fundcore.service.fundcore.converter.ConverterService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import java.util.List;
@Slf4j
public class StringBatchFilReTransExecutor extends BaseBatchFileReTransExecutor<String,String> {
    private String separator="\n";
    @Autowired
    public StringBatchFilReTransExecutor(ConverterService converterService, ApplicationContext applicationContext) {
        super(converterService, applicationContext);
    }

    /**
     *
     * @param e
     * @return
     */
    @Override
    protected List<String> parseSource(String e) {
//        log.info("文件重传批量处理文件内容={}",e);
        return Splitter.on(separator).splitToList(e);
    }

    @Override
    protected void recordJson(JSONObject jsonObject) {
        separator= StringUtils.defaultIfBlank(jsonObject.getString("separator"),separator);
    }

    @Override
    protected void recordFiled(String[] fileds) {
        if(fileds!=null&&fileds.length==1){
            separator= StringUtils.defaultIfBlank(fileds[0],separator);
        }
    }
}
