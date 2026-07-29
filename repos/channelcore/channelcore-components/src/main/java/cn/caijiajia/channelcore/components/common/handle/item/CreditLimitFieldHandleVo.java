package cn.caijiajia.channelcore.components.common.handle.item;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 额度查询字段映射
 *
 * @author wangtaotao
 */
@Getter
@Setter
public class CreditLimitFieldHandleVo {

    /**
     * 申请请求流水号
     */
    private String applyNo;
    /**
     * 账户状态
     */
    private String accountStatus;
    /**
     * 可用额度
     */
    private BigDecimal availableAmount;
    /**
     * 起借金额
     */
    private BigDecimal startLoanAmount;
    /**
     * 利率
     */
    private List<CreditLimitResponse.FeeRateResp> feeRateInfoList;

    private Float annualFeeRate;
}
