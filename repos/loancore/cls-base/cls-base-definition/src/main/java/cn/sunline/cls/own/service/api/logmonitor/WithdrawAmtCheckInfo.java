package cn.sunline.cls.own.service.api.logmonitor;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * <pre>
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/9
 */
@Getter
@Setter
public class WithdrawAmtCheckInfo extends LogMonitorBaseBo{
    /**
     * 借款金额
     */
    private BigDecimal withdrawAmt;
    /**
     * 在借金额
     */
    private BigDecimal lendingAmt;
    /**
     * 限制金额上限
     */
    private Integer withdrawAmtLimit;
    /**
     * 业务流水号
     */
    private String bizSerial;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 业务场景
     */
    private String bizCode;
}
