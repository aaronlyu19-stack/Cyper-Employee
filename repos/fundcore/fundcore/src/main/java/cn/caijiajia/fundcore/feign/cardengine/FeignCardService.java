package cn.caijiajia.fundcore.feign.cardengine;

import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.fundcore.feign.cardengine.req.DefaultDebitCardReq;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;

/**
 * 从外部服务获取卡信息
 *
 * @author GengZhuozhuo
 * @date 2019-11-04
 */
@Slf4j
@Service
public class FeignCardService {

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;

    /**
     * 从cardengine查用户默认还款卡
     *
     * @param defaultDebitCardReq
     * @return
     */
    public DefaultDebitCardResp fetchDefaultDebitCard(DefaultDebitCardReq defaultDebitCardReq) {

        HashMap<String, String> reqParam = Maps.newHashMap();
        // 系统号
        reqParam.put("systemNo", defaultDebitCardReq.getSystemNo().name());
        // 业务类型
        reqParam.put("bizType", defaultDebitCardReq.getBizType().name());
        // 资金方
        reqParam.put("assetBank", defaultDebitCardReq.getAssetBank().name());
        // 放款产品ID
        reqParam.put("assetProductId", defaultDebitCardReq.getAssetProductId());
        reqParam.put("uid", defaultDebitCardReq.getUid());
        // 请求来源
        reqParam.put("requestSource", defaultDebitCardReq.getRequestSource());

        return signDebitCardFeignClient.fetchDefaultDebitCard(reqParam);
    }

}
