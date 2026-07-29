package cn.caijiajia.accountingoperation.integration;

import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.defaultcard.DefaultDebitCardQueryReq;
import cn.caijiajia.cardengine.common.resp.DefaultCreditCardResp;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.DefaultCustomerCardFeignClient;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/8 11:23
 */
@Slf4j
@Service
public class CardEngineProxy {

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;
    @Autowired
    private DefaultCustomerCardFeignClient defaultCustomerCardFeignClient;

    /**
     * 获取 默认卡
     *
     * @param uid
     * @return
     */
    public DefaultDebitCardResp fetchDefaultDebitCard(String uid) {

            DefaultDebitCardQueryReq defaultDebitCardQueryReq = DefaultDebitCardQueryReq.builder()
                    .systemNo(SystemNoCode.HB)
                    .bizType(BizTypeCode.BALANCE_TRANSFER)
                    .build();
            defaultDebitCardQueryReq.setUid(uid);
            defaultDebitCardQueryReq.setRequestSource("autodeduct");
            try {
                Map<String, String> params = BeanUtils.describe(defaultDebitCardQueryReq).entrySet().stream()
                        .filter(stringStringEntry -> !"class".equals(stringStringEntry.getKey()) && StringUtils.isNotEmpty(stringStringEntry.getValue()))
                        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
                return signDebitCardFeignClient.fetchDefaultDebitCard(params);
            } catch (Exception e) {
                log.error(String.format("invoke cardEngine  exception fetchDefaultDebitCard#SignDebitCardFeignClient by req %s", defaultDebitCardQueryReq.toString()), e);
            }
            return null;

    }


    /**
     * 获取用户默认信用卡
     *
     * @param uid
     * @return
     */
    public DefaultCreditCardResp fetchDefaultCreditCard(String uid) {
        return null;
    }
}
