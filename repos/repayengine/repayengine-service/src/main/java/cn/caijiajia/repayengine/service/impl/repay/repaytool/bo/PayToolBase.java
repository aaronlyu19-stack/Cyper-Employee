package cn.caijiajia.repayengine.service.impl.repay.repaytool.bo;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import lombok.Data;

/**
 * @author liMingLiang
 * @date 2018/12/4
 */
@Data
class PayToolBase {

    /**
     * 支付方式
     */
    private PayType payType;

    /**
     * 支付金额
     */
    private Integer payAmount;

    /**
     * 原支付工具减去指定金额
     */
    protected void subtract(Integer amount) {
        int resultAmount = payAmount - amount;
        if (resultAmount < 0) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_PAY_TOOL_AMOUNT_ERROR, JSON.toJSONString(this) + " ,subtractAmount:" + resultAmount);
        }
        payAmount = resultAmount;
    }
}
