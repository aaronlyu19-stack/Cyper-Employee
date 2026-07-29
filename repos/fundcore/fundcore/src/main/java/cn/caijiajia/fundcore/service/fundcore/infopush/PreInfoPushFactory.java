package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;

public interface PreInfoPushFactory {

    PreInfoPush getPreInfoPush(CommonInfoPushBo commonInfoPushBo);
}
