package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import com.alibaba.fastjson.JSONObject;

public interface FullGwCommonReqHandle<T extends CommonInfoPushBo> {
    Object fullCommonPushReq(T t, JSONObject extendData);

}
