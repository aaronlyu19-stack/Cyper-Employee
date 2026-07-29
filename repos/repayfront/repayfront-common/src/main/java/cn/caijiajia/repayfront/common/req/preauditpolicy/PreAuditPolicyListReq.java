package cn.caijiajia.repayfront.common.req.preauditpolicy;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * 预审规则列表查询请求
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Setter
@Getter
public class PreAuditPolicyListReq {

    /**
     * 规则状态：ONLINE-上线，OFFLINE-下线
     * 可选，不传则查询所有状态
     */
    private String status;

    /**
     * 规则类型：FIXED-固定规则，CUSTOM-可配置规则
     * 可选，不传则查询所有类型
     */
    private String ruleType;
}