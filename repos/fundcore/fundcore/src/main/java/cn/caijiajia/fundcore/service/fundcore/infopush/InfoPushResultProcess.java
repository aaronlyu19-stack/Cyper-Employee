package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.bo.common.CommonPushInfoResult;

public interface InfoPushResultProcess<T extends CommonPushInfoResult,R> {

    R process(CommonInfoPushBo commonInfoPushBo,T commonPushInfoResult);
}