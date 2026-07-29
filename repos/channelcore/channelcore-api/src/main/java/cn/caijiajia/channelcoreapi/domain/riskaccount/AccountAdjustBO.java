package cn.caijiajia.channelcoreapi.domain.riskaccount;

import cn.caijiajia.channelcoreapi.constants.credit.RiskAccountOperationEnum;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustStatus;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustType;
import cn.caijiajia.channelcoreapi.domain.BaseNotifyBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccountAdjustBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 额度账户调整业务对象
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
public class AccountAdjustBO extends BaseNotifyBO {

    /**
     * 调整流水号
     */
    private String adjustSerial;

    /**
     * 调整类型
     */
    private RiskAccountOperationEnum operation;

    /**
     * 调整原因
     */
    private String adjustReason;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 授信额度-调整后
     */
    private Integer creditLimit;

    /**
     * 可用额度-调整后
     */
    private Integer availableLimit;

    /**
     * 调整额度,调增为正,调减为负
     */
    private Integer adjustLimit;

    /**
     * 授信额度-调整前
     */
    private Integer beforeCreditLimit;

    /**
     * 可用额度-调整前
     */
    private Integer beforeAvailableLimit;

    /**
     * 年化利率
     */
    private BigDecimal annualFeeRate;
    /**
     * 年化利率前值
     */
    private BigDecimal beforeAnnualFeeRate;

    /**
     * 调整状态
     */
    private AccountAdjustStatus adjustStatus;

    /**
     * 调整类型
     */
    private AccountAdjustType adjustType;

    /**
     * 调整申请场景
     */
    private String applyScene;

    /**
     * 额度账户调整扩展字段
     */
    private Map<String, Object> accountAdjustExtendFacts;

    /**
     * 资信数据
     */
    private Map<String, Object> creditCoreData;

    /**
     * 风险账户调整业务对象
     */
    private RiskAccountAdjustBO riskAccountAdjustBO;
}