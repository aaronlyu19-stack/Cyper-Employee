package cn.caijiajia.payment.domain.dto;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/12/6
 */
@Data
public class PayChannelMerchantStatistics {

    /**
     * 支付渠道
     */
    @NotNull(message = "thirdPartyChannel 不能为空")
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 交易类型
     */
    @NotNull(message = "transType 不能为空")
    private TransType transType;

    /**
     * 商户号
     */
    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    /**
     * 交易日期
     */
    @NotNull(message = "merchantDate 不能为空")
    private Date merchantDate;

    /**
     * 交易结果
     */
    @NotNull(message = "transResult 不能为空")
    private TransResultStatus transResult;

    /**
     * 交易数量
     */
    private Long transCount;

    /**
     * 交易金额「单位分」
     */
    private Long transAmountSum;

    /**
     * 处理开始的业务日期
     */
    private Date startDate;

    /**
     * 处理日期
     */
    private Date dealDate;
}
