package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import org.springframework.core.ResolvableType;

public abstract class AbstractInfoPushRecordService<T extends CommonInfoPushBo,R extends InfoPushRecordIdentifier> implements InfoPushRecordService<T> {
    private  ResolvableType identifier;
    {
        identifier=ResolvableType.forType(this.getClass()).as(AbstractInfoPushRecordService.class).getGeneric(1);
    }

    @Override
    public abstract R init(T t) ;

    @Override
    public InfoPushRecord done(InfoPushRecordIdentifier infoPushRecordIdentifier, T commonInfoPushBo) {
        if(identifier.isInstance(infoPushRecordIdentifier)){
            return done0((R)infoPushRecordIdentifier,commonInfoPushBo);
        }
        return null;
    }

    protected abstract InfoPushRecord done0(R r, T t);
}
