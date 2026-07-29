package cn.caijiajia.hbloandeal.service.card.defaultDebitCard;


import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.DefaultDebitCardInfo;
import cn.caijiajia.hbloandeal.bo.card.DefaultDebitCardInfoQueryBo;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import static cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants.CUSTOMER_MISS_CODE;
import static cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants.CUSTOMER_MISS_MSG;

/**
 * 请求loan去查默认还款卡
 *
 * @author chencheng
 * @date 2018/3/19
 */
@Slf4j
@Service
public class HbDefaultDebitCardImpl extends AbstractDefaultDebitCard {

    @Autowired
    private LoanCustomerFeignClientProxy loanCustomerDelegator;

    @Resource
    private CustomerSdkSupportService customerSdk;

    @Override
    public DefaultDebitCardInfo queryDefaultDebitCard(DefaultDebitCardInfoQueryBo defaultDebitCardInfoQueryBo) {

        defaultDebitCardInfoQueryBo.setOuterAsset(false);
        log.info("去还呗查询默认卡开始：defaultDebitCardInfoQueryBo{}",JSONObject.toJSONString(defaultDebitCardInfoQueryBo));
        // 返回默认还款卡id
        CustomerResp customerResp = loanCustomerDelegator.getCustomerByUid(defaultDebitCardInfoQueryBo.getUid());

        if (customerResp == null) {
            throw new CjjClientException(CUSTOMER_MISS_CODE, CUSTOMER_MISS_MSG);
        }

        if (StringUtils.isNotEmpty(customerResp.getDefaultDebitCard())) {
            String defaultDebitCardId = customerResp.getDefaultDebitCard();
            String uid = StringUtil.isNullOrEmpty(defaultDebitCardInfoQueryBo.getUid())
                    ? ParameterThreadLocal.getUid() : defaultDebitCardInfoQueryBo.getUid();
            // 客户中心sdk迁移
            CardWrapper cardWrapper = customerSdk.getCard(uid, defaultDebitCardId);
            if (cardWrapper != null && cardWrapper.getCard() != null) {
                CardVo card = cardWrapper.getCard();
                String debitCardBankName = card.getBankName();
                DefaultDebitCardInfo defaultDebitCardInfo = new DefaultDebitCardInfo();
                String bankPicUrlStr = queryBankUrl(debitCardBankName);
                String debitCardNo = card.getCardNo();
                String cardNo4Last = getCardInfo(debitCardNo);

                defaultDebitCardInfo.setDebitCardName(debitCardBankName + cardNo4Last);
                defaultDebitCardInfo.setDebitCardLogo(bankPicUrlStr);
                defaultDebitCardInfo.setShortCardNo(getCardNoLast4(debitCardNo));
                defaultDebitCardInfo.setCardId(card.getCardId());
                defaultDebitCardInfo.setCardNo(debitCardNo);
                defaultDebitCardInfo.setBankName(debitCardBankName);
                defaultDebitCardInfo.setHbDefaultCard(true);
                return defaultDebitCardInfo;
            }
        }
        return null;
    }


}
