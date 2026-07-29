package cn.caijiajia.payment.bo.allinpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Date 2019/3/19
 * @Time 下午6:46
 * @Author LiLongsheng
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AllinPayContractMoveDataLogBo {

    /**
     * 账户号
     */
    private String cardNo;
    /**
     * 合约号
     */
    private String contractNo;
    /**
     * 银行编码
     */
    private String bankCode;
    /**
     * 银行名称
     */
    private String bankName;
    /**
     * 状态
     */
    private String status;
    /**
     * 开始时间
     */
    private String contractStartTime;
    /**
     * 消息
     */
    private String message;
}
