package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.loanutil.bo.CardBo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class CardDelegator {

    @Resource
    private CustomerSdkSupportService customerSdk;

    public CardBo getCardsByCardId(String cardId) {
        String uid = ParameterThreadLocal.getUid();
        // 客户中心sdk迁移
        String result = JSON.toJSONString(customerSdk.getCard(uid, cardId));
        if (StringUtils.isEmpty(result)) {
            return null;
        }
        return JSON.parseObject(JSONObject.parseObject(result).getString("card"), CardBo.class);
    }


    public CardBo getCardsByCardNo(String cardNo) {
        String uid = ParameterThreadLocal.getUid();
        // 客户中心sdk迁移
        String result = JSON.toJSONString(customerSdk.getCardByCardNo(uid, cardNo));
        if (StringUtils.isEmpty(result)) {
            return null;
        }
        return JSON.parseObject(JSONObject.parseObject(result).getString("card"), CardBo.class);
    }

}
