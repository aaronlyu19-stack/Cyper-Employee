package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;

public interface InfoPushRecordService<T extends CommonInfoPushBo> {
     InfoPushRecordIdentifier init(T t);

     InfoPushRecord done(InfoPushRecordIdentifier infoPushRecordIdentifier,T commonInfoPushBo);

}
