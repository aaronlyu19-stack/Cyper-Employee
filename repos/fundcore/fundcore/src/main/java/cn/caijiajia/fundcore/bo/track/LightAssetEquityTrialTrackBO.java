package cn.caijiajia.fundcore.bo.track;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 轻资产权益试算埋点BO
 *
 * @author huchen
 * @date 2025/07/14
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LightAssetEquityTrialTrackBO {
    /**
     * 用户ID
     */
    private String uid;
    /**
     * 请求流水号
     */
    private String reqSerial;
    /**
     * 资方
     */
    private String bank;
    /**
     * 是否搭建权益
     */
    private String hasEquity;
    /**
     * 权益金额
     */
    private String equityAmount;
    /**
     * 权益介绍详情H5
     */
    private String equityIntroductionUrl;
    /**
     * 权益协议链接
     */
    private String equityContractUrl;
    /**
     * 权益协议名称
     */
    private String equityContractName;
    /**
     *  是否有权益计划
     */
    private String hasEquityPlan;
    /**
     * 权益面值 单位：分
     */
    private Integer equityParValue;
    /**
     * 权益个数
     */
    private Integer equityNumber;
    /**
     * 权益供应商简称
     */
    private String equitySupplierAbbreviation;
    /**
     * 供应商全称
     */
    private String equitySupplierFullName;
    /**
     * 权益供应商客服电话
     */
    private String equitySupplierCustomerServiceLine;

    /**
     * 资金模式
     * {@link cn.caijiajia.fundcore.enums.LightAssetLoanFundModeEnum}
     */
    private String loanFundMode;
}
