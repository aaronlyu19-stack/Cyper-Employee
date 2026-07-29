package cn.caijiajia.fundcore.service.fundcore.filetransform.executor;

import java.util.HashMap;
import java.util.Map;

public class CommonExecutorMapper implements ExecutorMapper {
    protected Map <String, Class <? extends FileTransExecutor>> map ;


    public CommonExecutorMapper(){
        map=createMap();
    }

    @Override
    public Class <? extends FileTransExecutor> map(String name) {
        return map.get(name);
    }

    protected Map<String,Class <? extends FileTransExecutor>> createMap(){
        return new HashMap <>();
    }

}
