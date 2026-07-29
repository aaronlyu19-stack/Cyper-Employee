package cn.caijiajia.repayfront.audit.service;

import cn.caijiajia.repayfront.audit.dto.preauditpolicy.PreAuditPolicyBatchUpdateDTO;
import cn.caijiajia.repayfront.audit.dto.preauditpolicy.PreAuditPolicyDTO;
import cn.caijiajia.repayfront.audit.dto.preauditpolicy.PreAuditPolicyQueryDTO;

import java.util.List;

/**
 * 预审规则服务接口
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
public interface IPreAuditPolicyService {

    /**
     * 查询预审规则列表
     *
     * @param request 查询请求
     * @return 规则列表
     */
    List<PreAuditPolicyDTO> getPolicyList(PreAuditPolicyQueryDTO request);

    /**
     * 批量更新预审规则
     *
     * @param request 更新请求
     * @return 更新结果（true-全部成功，false-有失败）
     */
    boolean batchUpdatePolicy(PreAuditPolicyBatchUpdateDTO request);
}