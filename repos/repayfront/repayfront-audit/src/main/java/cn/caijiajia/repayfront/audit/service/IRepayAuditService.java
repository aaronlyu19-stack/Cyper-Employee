package cn.caijiajia.repayfront.audit.service;

import cn.caijiajia.repayfront.audit.dto.repay.input.RepayAuditElementInfo;
import cn.caijiajia.repayfront.audit.dto.repay.input.RepayAuditResultInput;
import cn.caijiajia.repayfront.audit.dto.repay.output.RepayAuditResultOutput;
import cn.caijiajia.repayfront.audit.dto.repay.output.RepayAuditWhiteListGetOutput;
import cn.caijiajia.repayfront.audit.dto.repay.output.RepayElementPreSubmitOutput;
import cn.caijiajia.repayfront.audit.dto.repay.output.RepayElementSubmitOutput;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
public interface IRepayAuditService {

    boolean whiteListContained(String uid);

    RepayAuditWhiteListGetOutput whiteListContainedByUid(String uid,String whiteType);

    void whiteListUpdate(String uid, boolean contained, String operator,String whiteType);

    /**
     * 还款审核预提交
     *
     * @param uid 用户ID
     * @param bizSerial 业务流水号
     * @param repayFlowId 全链路追踪ID（可选，用于关联预审、审核、还款全流程）
     * @param repayAuditElementInfoList 还款审核要素信息列表
     * @return 预审核结果列表
     */
    List<RepayElementPreSubmitOutput> repayAuditPreSubmit(String uid, String bizSerial, String repayFlowId, List<RepayAuditElementInfo> repayAuditElementInfoList);

    /**
     * 还款审核提交
     *
     * @param uid 用户ID
     * @param bizSerial 业务流水号
     * @param repayFlowId 全链路追踪ID（可选，用于关联预审、审核、还款全流程）
     * @param repayAuditElementInfoList 还款审核要素信息列表
     * @return 审核结果列表
     */
    List<RepayElementSubmitOutput> repayAuditSubmit(String uid, String bizSerial, String repayFlowId, List<RepayAuditElementInfo> repayAuditElementInfoList);

    RepayAuditResultOutput repayAuditResult(RepayAuditResultInput input);

}
