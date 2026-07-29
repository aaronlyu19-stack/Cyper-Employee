package cn.caijiajia.payment.common.bo.mgr.operationlog;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OperationLogDo {

    public static final String SYSTEM_CODE = "payment";

    public static final String TRANS_INFO_IMPORT_RULE_CONFIG_BIZ_TYPE = "transInfoImportRuleConfig";
    public static final String TRANS_INFO_IMPORT_RULE_CONFIG_ADD_ACTION_DESC = "新增导入规则配置";
    public static final String TRANS_INFO_IMPORT_RULE_CONFIG_UPDATE_ACTION_DESC = "更新导入规则配置";

    private Long id;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 业务编号
     */
    private String bizNo;

    /**
     * 动作
     */
    private String action;

    /**
     * 动作描述
     */
    private String actionDesc;

    /**
     * 扩展字段
     */
    private String remark;

    /**
     * 系统编码
     */
    private String systemCode;

    /**
     * 规则创建人
     */
    private String createdBy;

    /**
     * 规则更新人
     */
    private String updatedBy;

    /**
     * 规则创建时间
     */
    private Date createdAt;

    /**
     * 规则更新时间
     */
    private Date updatedAt;

    /**
     * 账号导入规则操作日志明细
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class AccountTransInfoImportRuleConfigOperationLogDetail {
        /**
         * BPM单号
         */
        private String bpmOrderNo;

        /**
         * bpm跳转链接
         */
        private String bpmOrderNoUrl;

        /**
         * BPM创建时间
         */
        private Date bpmCreatedAt;

        /**
         * BPM创建人
         */
        private String bpmCreatedBy;

        /**
         * BPM更新时间
         */
        private Date bpmUpdateAt;

        /**
         * BPM更新人
         */
        private String bpmUpdateBy;

        /**
         * BPM审核状态
         */
        private String bpmAuditStatus;
    }
}
