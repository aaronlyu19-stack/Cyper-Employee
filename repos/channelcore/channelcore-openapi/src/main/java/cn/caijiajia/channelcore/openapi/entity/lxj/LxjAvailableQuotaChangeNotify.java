package cn.caijiajia.channelcore.openapi.entity.lxj;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 调额调价回调通知
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LxjAvailableQuotaChangeNotify implements Serializable {

    private static final long serialVersionUID = 5556999411186512744L;
    /**
     * 用户标识
     */
    private String userNo;
    /**
     * 传入的申请单号
     */
    private String creditReqNo;
    /**
     * 额度状态
     */
    private Integer status;
    /**
     * 授信额度
     */
    private BigDecimal creditAmt;
    /**
     * 可用额度
     */
    private BigDecimal availableAmt;
    /**
     * 最大可用额度
     */
    private BigDecimal maxAvailableAmt;
    /**
     * 最小可用额度
     */
    private BigDecimal minAvailableAmt;

    /**
     * 额度生效时间 yyyy-MM-dd HH:mm:ss
     */
    private String creditValidTime;
    /**
     * 额度失效时间 yyyy-MM-dd HH:mm:ss
     */
    private String creditExpireTime;

    /**
     * 还款方式
     */
    private String repayMethod;
    /**
     * 利率类型 IRR
     */
    private String rateType;
    /**
     * 利率单位 YEAR
     */
    private String rateUnit;
    /**
     * 利率 如0.15
     */
    private String rate;
    /**
     * 变更类型
     * 非必传。提额需要发营销短信的情况下传1
     */
    private Integer changeType;
    /**
     * 可借期数
     */
    private List<Integer> availableTerms;
}
