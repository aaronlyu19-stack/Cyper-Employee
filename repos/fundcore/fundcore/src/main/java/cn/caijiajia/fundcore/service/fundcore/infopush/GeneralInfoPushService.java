package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.bo.common.CommonPushInfoResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GeneralInfoPushService implements InfoPushService  {
    private List<InfoPushHelper> infoPushHelperList;

    @Autowired
    public void init(List<InfoPushService> list){
        infoPushHelperList=list.stream().filter(service->service!=this).map(InfoPushHelper::handle).collect(Collectors.toList());
    }

    @Override
    public CommonPushInfoResult handle(CommonInfoPushBo commonInfoPushBo) {
        for (InfoPushHelper infoPushHelper : infoPushHelperList) {
            if(infoPushHelper.resolvableType.isInstance(commonInfoPushBo)){
                return infoPushHelper.infoPushService.handle(commonInfoPushBo);
            }
        }
        return null;
    }



    private static class InfoPushHelper {
        private ResolvableType resolvableType;
        private InfoPushService infoPushService;
        private InfoPushHelper(ResolvableType resolvableType,InfoPushService infoPushService){
            this.resolvableType=resolvableType;
            this.infoPushService=infoPushService;
        }
        static InfoPushHelper handle(InfoPushService infoPushService){
            ResolvableType resolvableType=ResolvableType.forType(infoPushService.getClass()).as(InfoPushService.class).getGeneric(0);
            return new InfoPushHelper(resolvableType,infoPushService);
        }
    }
}
