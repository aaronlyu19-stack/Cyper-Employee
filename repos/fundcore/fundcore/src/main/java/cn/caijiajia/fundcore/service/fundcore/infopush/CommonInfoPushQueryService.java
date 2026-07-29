package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.bo.common.CommonPushInfoResult;

public interface CommonInfoPushQueryService<T extends CommonInfoPushBo,R extends CommonPushInfoResult> {
    CommonPushInfoResult process(T commonInfoPushBo,R commonPushInfoResult);
    default CommonPushInfoResult process(T commonInfoPushBo){
        return process(commonInfoPushBo,null);
    };
}