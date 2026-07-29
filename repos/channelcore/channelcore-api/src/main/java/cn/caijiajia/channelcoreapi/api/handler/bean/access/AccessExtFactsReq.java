package cn.caijiajia.channelcoreapi.api.handler.bean.access;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class AccessExtFactsReq implements Serializable {

    private static final long serialVersionUID = -4354767223190472737L;
    /**
     * lawId 内部进件流水号 进件撞库使用
     */
    private String lawId;

    /**
     * api_appen_audit_ppd_credit_score ppd授信分
     */
    @JSONField(name = "api_appen_audit_ppd_credit_score")
    private String auditPpdCreditScore;

    /**
     * api_appen_audit_bryc_pid 百融 pid
     */
    @JSONField(name = "api_appen_audit_bryc_pid")
    private String auditBrycPid;

    /**
     * agentId [百融]二级渠道id
     */
    private String agentId;

    /**
     * agentName [百融]二级渠道名称
     */
    private String agentName;

    /**
     * r_channelcore_r_audit_apply_vivo_blue_score_v4 vivo进件提交小蓝分组
     */
    @JSONField(name = "api_appen_audit_bryc_pid")
    private String auditApplyVivoBlueScoreV44;

    /**
     * r_channelcore_r_audit_loan_vivo_blue_score_v4 vivo借款提交小蓝分组
     */
    @JSONField(name = "r_channelcore_r_audit_loan_vivo_blue_score_v4")
    private String auditLoanVivoBlueScoreV4;

    /**
     * 快手意愿分
     */
    @JSONField(name ="api_appen_audit_ksloan_willingness_score")
    private String ksLoanWillingnessScore;

    /**
     * 快手质量分
     */
    @JSONField(name ="api_appen_audit_ksloan_quality_score")
    private String ksLoanQualityScore;

}
