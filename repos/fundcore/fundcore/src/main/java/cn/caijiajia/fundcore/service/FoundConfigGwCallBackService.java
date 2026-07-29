package cn.caijiajia.fundcore.service;

import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

public abstract class FoundConfigGwCallBackService implements FileGwCallBackService {
    @Autowired
    protected Configs configs;
    @Autowired
    protected StagePlanService stagePlanService;
    @Override
    public Boolean canProcess(FileGwNotifyReq fileGwNotifyReq) {

        Map<String, List<String>> fileCallbackConfig = configs.getFileCallbackConfig();
        if(fileCallbackConfig==null){
            return false;
        }
        List <String> strings = configs.getFileCallbackConfig().get(getBank());
        if(CollectionUtils.isEmpty(strings)||!strings.contains(fileGwNotifyReq.getInterfaceId())){
            return false;
        }
        return true;
    }



    protected abstract String  getBank();
}
