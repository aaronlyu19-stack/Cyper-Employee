package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;

public interface SerialInpushGenerator<T extends CommonInfoPushBo> {
    String COMMON_SERIAL_KEY="serialNo";
    String generate(T commonInfoPushBo);
}
