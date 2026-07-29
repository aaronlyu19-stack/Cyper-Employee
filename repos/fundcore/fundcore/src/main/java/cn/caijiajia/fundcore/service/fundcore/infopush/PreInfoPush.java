package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;

public interface PreInfoPush<T extends CommonInfoPushBo> {
    //不应该是boolean值应该是hi一个用于处理预先还款信息结果
    PreInfoPushResultProcess preInfoPush(T t);

}
