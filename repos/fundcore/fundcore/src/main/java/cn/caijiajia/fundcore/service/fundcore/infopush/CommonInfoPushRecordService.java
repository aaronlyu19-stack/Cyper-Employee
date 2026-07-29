package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Primary
@Service
public class CommonInfoPushRecordService  implements InfoPushRecordService{
    private List<InfoPushRecordHelper> recordHelpers;

    @Autowired
    public void setInfoPushRecord(List<InfoPushRecordService> infoPushRecords){
        recordHelpers=infoPushRecords.stream().filter(service->service!=this).map(InfoPushRecordHelper::handle).collect(Collectors.toList());
    }

    @Override
    public InfoPushRecordIdentifier init(CommonInfoPushBo commonInfoPushBo) {
        for (InfoPushRecordHelper recordHelper : recordHelpers) {
            if(recordHelper.resolvableType.isInstance(commonInfoPushBo)){
                InfoPushRecordIdentifier init = recordHelper.infoPushService.init(commonInfoPushBo);
                if(init!=null){
                    return init;
                }
            }
        }
        return null;
    }

    @Override
    public InfoPushRecord done(InfoPushRecordIdentifier infoPushRecordIdentifier, CommonInfoPushBo commonInfoPushBo) {
        for (InfoPushRecordHelper recordHelper : recordHelpers) {
            if(recordHelper.resolvableType.isInstance(commonInfoPushBo)){
                InfoPushRecord done = recordHelper.infoPushService.done(infoPushRecordIdentifier, commonInfoPushBo);
                if(done!=null){
                    return done;
                }
            }
        }
        throw new CjjServerException(1001,"无法处理对应传送记录流水号="+infoPushRecordIdentifier.serial());
    }

    private static class InfoPushRecordHelper {
        private ResolvableType resolvableType;
        private InfoPushRecordService infoPushService;
        private InfoPushRecordHelper(ResolvableType resolvableType,InfoPushRecordService infoPushService){
            this.resolvableType=resolvableType;
            this.infoPushService=infoPushService;
        }
        static InfoPushRecordHelper handle(InfoPushRecordService infoPushService){
            ResolvableType resolvableType=ResolvableType.forType(infoPushService.getClass()).as(InfoPushRecordService.class).getGeneric(0);
            return new InfoPushRecordHelper(resolvableType,infoPushService);
        }
    }
}
