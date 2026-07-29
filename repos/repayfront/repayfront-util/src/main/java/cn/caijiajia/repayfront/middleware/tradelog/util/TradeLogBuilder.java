package cn.caijiajia.repayfront.middleware.tradelog.util;

import cn.caijiajia.repayfront.constants.RFInnerCode;
import cn.caijiajia.repayfront.middleware.tradelog.constants.TradeLogBizCode;
import cn.caijiajia.tradecommon.tradelog.bo.log.TradeLog;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

/**
 * @author liMingLiang
 * @date 2020/3/11
 */
public class TradeLogBuilder {

    private TradeLogBuilder() {
    }

    public static TradeLog buildForObject(TradeLogBizCode bizCode, String bizNo, String actionType, String actionTypeDesc, String operator, Object before, Object after) {

        if (before == null) {
            before = new JSONObject();
        }

        if (after == null) {
            after = new JSONObject();
        }

        return build(bizCode, bizNo, actionType, actionTypeDesc, operator, JSON.toJSONString(before), JSON.toJSONString(after));
    }

    public static TradeLog build(TradeLogBizCode bizCode, String bizNo, String actionType, String actionTypeDesc, String operator, String before, String after) {
        return TradeLog.builder()
            .bizType(bizCode.getCaption())
            .bizNo(bizNo)
            .action(actionType)
            .actionDesc(actionTypeDesc)
            .systemCode(RFInnerCode.REPAYFRONT)
            .createdBy(operator)
            .updatedBy(operator)
            .before(before)
            .after(after)
            .remark("")
            .build();
    }
}
