package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.bo.common.CommonPushInfoResult;

public interface InfoPushService<T extends CommonInfoPushBo> {
    CommonPushInfoResult handle(T t);
}
