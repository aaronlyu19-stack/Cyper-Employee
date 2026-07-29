package cn.caijiajia.fundcore.service.fundcore.filetransform.executor;

import cn.caijiajia.fundcore.util.FundCoreUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

@Service
public class AbbreviationExecutorMapper extends CommonExecutorMapper implements InitializingBean{
    @Autowired
    private ApplicationContext applicationContext;

    @Override
    public void afterPropertiesSet() throws Exception {
        init();
        refresh();
    }

    @Override
    protected Map<String, Class <? extends FileTransExecutor>> createMap() {
        return new ConcurrentHashMap <>();
    }

    protected void refresh(){
        //配置好缩写的类型
        Map <String, FileTransExecutor> beansOfType = applicationContext.getBeansOfType(FileTransExecutor.class);
        beansOfType.forEach((s, fileTransExecutor) -> {
            String name=null;
            ExecutorRegister annotation = AnnotationUtils.findAnnotation(fileTransExecutor.getClass(), ExecutorRegister.class);
            if(annotation!=null){
                name=annotation.value();
            }else {
                name= FundCoreUtils.namedPrefix(fileTransExecutor, "FileTransExecutor");
            }
            if(StringUtils.isNotBlank(name)){
                name=name.toLowerCase();
                map.put(name,fileTransExecutor.getClass());
            }
        });
    }

    protected void init(){
        map.put("spel",SpringElFileTransExecutor.class);
        map.put("sbatch",StringBatchFilReTransExecutor.class);
        map.put("config",ConfigFileReTransExecutor.class);
    }
}
