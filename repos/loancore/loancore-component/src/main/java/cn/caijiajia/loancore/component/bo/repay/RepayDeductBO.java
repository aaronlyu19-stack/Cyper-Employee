package cn.caijiajia.loancore.component.bo.repay;

import cn.caijiajia.loancore.common.type.DeductWayEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

/**
 * <pre>
 * 还款入账扣款单明细
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Getter
@Setter
@ToString
public class RepayDeductBO {

    /**
     * 扣款方式
     */
    private DeductWayEnum deductWayEnum;

    /**
     * 扣款渠道
     */
    private String deductChannel;

    /**
     * 扣款流水号
     */
    private String deductBizSerialNo;

    /**
     * 扣款商户号
     */
    private String deductMerchantNo;

    /**
     * 扣款成功时间
     */
    private Date deductSuccessTime;

    /**
     * 扣款金额
     */
    private Integer deductAmount;

    /**
     * 扣款单剩余金额
     */
    private Integer leftDeductAmount;
    /**
     * 扣款分账金额
     */
    private Integer deductShareAmount;
    /**
     * 扣款分账方
     */
    private String deductShareSubject;
    /**
     * 扣款顺序
     */
    private int order;

    public void valid() {
        if (deductWayEnum == null) {
            throw new IllegalArgumentException("扣款方式不能为空");
        }
        if (deductChannel == null) {
            throw new IllegalArgumentException("扣款渠道不能为空");
        }
        if (deductBizSerialNo == null) {
            throw new IllegalArgumentException("扣款流水号不能为空");
        }
        if (deductAmount == null) {
            throw new IllegalArgumentException("扣款金额不能为空");
        }
        if (order < 0) {
            throw new IllegalArgumentException("扣款顺序不能小于0");
        }

    }
}
