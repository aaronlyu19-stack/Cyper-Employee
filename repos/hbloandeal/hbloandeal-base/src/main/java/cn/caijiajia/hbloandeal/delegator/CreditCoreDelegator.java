package cn.caijiajia.hbloandeal.delegator;


import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

import static cn.caijiajia.hbapplycollector.common.constants.ErrorResponseConstants.TC_PHOTO_TAKE_ERROR_CODE;
import static cn.caijiajia.hbapplycollector.common.constants.ErrorResponseConstants.TC_PHOTO_TAKE_ERROR_MSG;

/**
 * Created by zhangrong on 17/2/8.
 */
@Component
@Slf4j
public class CreditCoreDelegator {

    @Autowired
    private Configs configs;

    @Autowired
    private CreditcoreFeignClient creditcoreFeignClient;

    /**
     * 商汤人脸数据验签
     *
     * @param uid
     * @param protoBufSign
     * @param livenessData
     */
    public void verifySignSt(String uid, String protoBufSign, String livenessData) {
        boolean graySwitch = CommonConstants.ONE.equals(configs.getFaceRecognitionStUpgrade());
        boolean isSignEmpty = StringUtils.isEmpty(protoBufSign);
        if (!graySwitch || isSignEmpty) {
            return;
        }
        Map<String, String> params = Maps.newHashMap();
        params.put(CommonConstants.SIGNATURE, protoBufSign);
        params.put(CommonConstants.DATA_DIGEST, livenessData);
        CreditDataCollectReq<Object> verifySigReq = CreditDataCollectReq.builder()
                .uid(uid)
                .cacheDay(CommonConstants.CACHE_DAY)
                .creditName(CommonConstants.SIGNATURE_VERIFICATION)
                .param(params)
                .build();
        try {
            CreditDataCollectResp creditDataCollectResp = creditcoreFeignClient.dataCollect(verifySigReq);
            if (creditDataCollectResp == null || !CreditCollectStatusEnum.SUCCESS.equals(creditDataCollectResp.getCollectStatus())) {
                log.error("商汤人脸图片数据签签失败,request:{},response:{}", JSON.toJSONString(verifySigReq), JSON.toJSONString(creditDataCollectResp));
                throw new CjjClientException(TC_PHOTO_TAKE_ERROR_CODE, TC_PHOTO_TAKE_ERROR_MSG);
            }
        } catch (Exception e) {
            log.error("商汤人脸图片数据签签失败,request:{}", JSON.toJSONString(verifySigReq), e);
            throw new CjjClientException(TC_PHOTO_TAKE_ERROR_CODE, TC_PHOTO_TAKE_ERROR_MSG);
        }

    }


}
