package cn.caijiajia.repayfront.service.predicates.check;

import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.repayfront.client.delegate.CardEngineFeignClient;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.client.delegate.CardEngineFeignDelegator;
import cn.caijiajia.repayfront.configuration.ConfigsFunction;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.util.Logger;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Predicate;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Created by zengxiaojie on 2019/07/07.
 * check默认扣款卡，一次还款包含不同订单，对应不同的默认扣款卡不可以还款
 */
@Slf4j
@Component
public class CheckDefaultDebitCardPredicate implements Predicate<List<RepayOrderBo>> {

    @Autowired
    private CardEngineFeignDelegator cardEngineFeign;

    @Autowired
    private CardEngineFeignClient cardEngineFeignClient;

    @Autowired
    private ConfigsFunction configsFunction;

    private static final Logger logger = Logger.of(log);

    @Override
    public boolean apply(@Nullable List<RepayOrderBo> repayOrderBos) {

        // 获取传入多订单中所有的银行
        Set<String> banks = repayOrderBos.stream().map(RepayOrderBo::getAssetBank).collect(Collectors.toSet());
        if (!(banks.size() > 1)) {
            return true;
        }

        // 调用查卡服务，是否一张卡
        Set<String> cardNoSets = repayOrderBos.stream().map(repayOrderBo -> {
            Map<String, Object> paramsMap = Maps.newHashMap();
            paramsMap.put("uid", repayOrderBo.getUid());
            paramsMap.put("requestSource", Constants.STRING_UPPER_REPAYFRONT);
            paramsMap.put("systemNo", SystemNoCode.HB);
            paramsMap.put("assetBank", BankEnum.valueOf(repayOrderBo.getAssetBank()));
            paramsMap.put("assetProductId", repayOrderBo.getAssetId());
            paramsMap.put("bizType", mappingBizType(repayOrderBo.getBusinessType()));

            DefaultDebitCardResp debitCardResp;
            try {
                if(configsFunction.checkQueryDefaultCardGrayUid(repayOrderBo.getUid())){
                    debitCardResp = cardEngineFeignClient.getDefaultDebitCard(paramsMap);
                } else {
                    debitCardResp = cardEngineFeign.getDefaultDebitCard(paramsMap);
                }
            } catch (Exception e) {
                debitCardResp = null;
                logger.warn(e, String.format("cardEngineFeign getDefaultDebitCard call failed: Cannot get the debit card by req: %s", JSON.toJSONString(paramsMap)));
            }

            if (debitCardResp != null) {
                return debitCardResp.getCardNo();
            }

            return null;
        }).filter(cardNo -> cardNo != null).collect(Collectors.toSet());

        if (cardNoSets.size() == 0) {
            logger.info("card engine filter card no is null. ");
            throw new RepayFrontBizException(ErrorResponseConstants.REPAY_MORE_DEFAULT_CARD);
        }

        if (cardNoSets.size() > 1) {
            logger.info("该笔还款包含多家放款渠道，各自的默认扣款卡不一致，不能打包还款，" + JSONObject.toJSONString(repayOrderBos) + " cardNoSet:" + cardNoSets.toString());
            throw new RepayFrontBizException(ErrorResponseConstants.REPAY_MORE_DEFAULT_CARD);
        }

        return true;
    }

    private BizTypeCode mappingBizType(String businessType) {
        BizTypeCode bizTypeCode;
        switch (BusinessTypeEnum.valueOf(businessType)) {

            case CASH:
            case TT_CASH:
                bizTypeCode = BizTypeCode.CASH;
                break;
            case HUGE_LOAN:
            case HUGE_LOAN_OFFLINE:
            case ENJOY_PAY:
            case BUSINESS_LOAN:
                bizTypeCode = BizTypeCode.valueOf(businessType);
                break;

            default:
                bizTypeCode = BizTypeCode.BALANCE_TRANSFER;
        }

        return bizTypeCode;
    }



}
