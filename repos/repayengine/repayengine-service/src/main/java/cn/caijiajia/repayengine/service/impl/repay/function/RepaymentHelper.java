package cn.caijiajia.repayengine.service.impl.repay.function;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.repayengine.client.feign.CardClient;
import cn.caijiajia.repayengine.common.constant.FunSwitchCode;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.service.common.DecisionRouteService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author huchaofeng
 * @date 2017/5/16
 */
@Component
@Slf4j
public class RepaymentHelper {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private Configs configs;

    @Autowired
    private DecisionRouteService decisionRouteService;

    @Autowired
    private CardClient cardClient;

    @Autowired
    private ConfigFunctions configFunctions;

    public List<Integer> getSplitAmountV2(String uid, String cardNo, int amount, Map<String, Object> preResult) {
        if (!configFunctions.isSwitchOn(FunSwitchCode.PAYMENT_SPLIT_AMOUNT, uid)) {
            return getSplitAmount(uid, cardNo, amount, preResult);
        }
        String code = MapUtils.getString(preResult, "code");
        Integer maxAmount = MapUtils.getInteger(preResult, "amount");
        return doSplitAmount(code, maxAmount, amount);
    }

    @VisibleForTesting
    static List<Integer> doSplitAmount(String code, Integer maxAmount, int amount) {
        if (StringUtils.equals("have", code)) {
            return Lists.newArrayList(amount);
        }
        if (!StringUtils.equals("none", code) || maxAmount == null || maxAmount <= 0) {
            RE_LOG.suppressWarn(null, LogPayLoad.of(String.format("金额拆分时，入参有误，请确认业务逻辑是否正确，code:%s，maxAmount:%s", code, maxAmount), null));
            return Lists.newArrayList(amount);
        }
        if (amount <= 0) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_AMOUNT_FAILURE, amount + "");
        }

        List<Integer> amountList = Lists.newArrayList();
        while (amount > 0) {
            if (amount - maxAmount >= 0) {
                amountList.add(maxAmount);
            } else {
                amountList.add(amount);
            }
            amount -= maxAmount;
        }
        return amountList;
    }

    /**
     * 通过路由获取拆分还款金额
     */
    @Deprecated
    private List<Integer> getSplitAmount(String uid, String cardNo, Integer amount, Map<String, Object> preResult) {
        RE_LOG.warn(null, "不应该进入该流程节点-getSplitAmount");
        JSONObject splitAmountRule = new JSONObject(configs.getSplitAmountRule());
        Map<String, Object> map = Maps.newHashMap();
        if (cardNo != null) {
            CardWrapper cardWrapper = cardClient.getCardByCardNo(uid,cardNo);
            if (cardWrapper != null && cardWrapper.getCard() != null) {
                map.put("bankName", cardWrapper.getCard().getBankName());
            }
        }

        if (MapUtils.isEmpty(map)) {
            log.warn("开卡行为空，请确认业务逻辑是否正确，cardNo:{}", cardNo);
        }

        map.put("deductAmount", amount);
        map.put("code", preResult.get("code"));
        map.put("maxAmount", TradeUtils.nvl(preResult.get("amount"), 0));
        map.put("uid", uid);
        String amountSplit = decisionRouteService.getDecisionResult(map,splitAmountRule);
        if (StringUtils.isNotEmpty(amountSplit)) {
            return JSONObject.parseArray(amountSplit, Integer.TYPE);
        }
        return Lists.newArrayList();
    }
}
