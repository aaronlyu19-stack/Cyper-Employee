package cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.credit.RiskAccountOperationEnum;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustType;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 额度调价结果申请请求
 *
 * @author wangtaotao
 * @date 2025/10/01 16:37
 */
@Getter
@Setter
@Accessors(chain = true)
public class AccountAdjustApplyReq extends BaseReq {

    private static final long serialVersionUID = -122958559805645685L;
    /**
     * 渠道申请流水号
     */
    @NotEmpty(message = "渠道申请流水号不能为空")
    private String adjustSerial;
    /**
     * 调整申请场景
     */
    @NotNull(message = "调整申请场景不能为空")
    private String applyScene;
    /**
     * 调整类型
     */
    @NotNull(message = "调整类型不能为空")
    private AccountAdjustType adjustType;
    /**
     * 调整原因
     */
    private String adjustReason;
    /**
     * 授信额度-调整后
     */
    private Integer creditLimit;
    /**
     * 授信额度-调整前
     */
    private Integer beforeCreditLimit;
    /**
     * 年化利率
     */
    private BigDecimal annualFeeRate;
    /**
     * 年化利率前值
     */
    private BigDecimal beforeAnnualFeeRate;
    /**
     * 额度账户调整扩展字段
     */
    private Map<String, Object> accountAdjustExtendFacts;
    /**
     * 资信数据
     */
    private Map<String, Object> creditCoreData;
}
