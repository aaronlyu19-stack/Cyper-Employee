package cn.caijiajia.accountingoperation.common.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @description: 线下还款短信
 * @author: maxinyu
 * @createDate: 2023-05-18 11:15 上午
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineRepayReserveMsg {

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 预约场景码-分客服/贷后/APP端
     * loancore APP/OP(客服/贷后)
     */
    private String sceneCode;

    /**
     * 短信类型:msg_suc-预约成功,msg_lose-预约失效
     */
    private String msgType;

    /**
     * 预约成功还款金额-元
     */
    private BigDecimal repayAmount;

    /**
     * 预约单号-线下还款单号后四位XXXX
     */
    private String reserveNo;

    /**
     * 唯一标识,幂等
     */
    private String bizSerial;


}
