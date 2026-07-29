package cn.caijiajia.repayfront.audit.service.middlewareproxy.repository;

import cn.caijiajia.repayfront.audit.dto.repay.ArticleMatchInfo;
import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.common.req.paging.RFBasePagingWithTimeReq;
import cn.caijiajia.repayfront.constants.RFInnerCode;
import cn.caijiajia.repayfront.middleware.sequence.ISequenceNumClient;
import cn.caijiajia.repayfront.repository.auditrecord.IAuditRecordRepository;
import cn.caijiajia.repayfront.repository.auditrecord.constants.*;
import cn.caijiajia.repayfront.repository.auditrecord.dto.AuditRecordUpdateForAuditReq;
import cn.caijiajia.repayfront.repository.auditrecord.po.AuditRecordPo;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2020/3/4
 */
@Repository
public class AuditRecordRepositoryProxy {

    @Autowired
    private IAuditRecordRepository auditRecordRepository;

    @Autowired
    private ISequenceNumClient sequenceNumClient;

    public AuditRecordPo insertForManualAudit(RepayPolicyUserInfo userInfo, ArticleMatchInfo articleMatchInfo, AuditStatus status) {
        AuditRecordPo po = createAuditRecordPo(userInfo);
        assembleCommon(po);
        po.setApproverType(ApproverType.CUSTOMER_SERVICE);
        po.setPolicyCode(articleMatchInfo.getPolicyCode());
        po.setPolicyCaptureInfo(JSON.toJSONString(articleMatchInfo.getSectionMatchedMap()));
        po.setPolicyMatchAction(articleMatchInfo.getPolicyMatchAction());
        po.setAuditStatus(status);
        po.setApproverId("");
        po.setApproverRemark("");

        auditRecordRepository.insertOne(po);
        return po;
    }

    /**
     * 无匹配的审核规则，审核自动通过
     */
    public AuditRecordPo insertForAutoDeal(RepayPolicyUserInfo userInfo, ArticleMatchInfo articleMatchInfo, AuditStatus status) {
        AuditRecordPo po = createAuditRecordPo(userInfo);
        assembleCommon(po);
        po.setApproverType(ApproverType.SYSTEM);
        po.setPolicyCode(articleMatchInfo.getPolicyCode());
        po.setPolicyCaptureInfo(JSON.toJSONString(articleMatchInfo));
        po.setPolicyMatchAction(articleMatchInfo.getPolicyMatchAction());
        po.setAuditStatus(status);
        po.setApproverId(RFInnerCode.REPAYFRONT);
        po.setApproverRemark("系统：" + status.getCaption());

        auditRecordRepository.insertOne(po);
        return po;
    }

    public Optional<AuditRecordPo> selectByAuditSubmitNo(String auditSubmitNo) {
        return auditRecordRepository.selectByAuditSubmitNo(auditSubmitNo);
    }

    public void updateForOverTime(String auditSubmitNo, AuditStatus status) {
        AuditRecordUpdateForAuditReq req = AuditRecordUpdateForAuditReq.builder()
            .auditSubmitNo(auditSubmitNo)
            .auditStatus(status)
            .auditStatusCode(AuditStatusCode.NORMAL)
            .approverType(ApproverType.SYSTEM)
            .approverId(RFInnerCode.REPAYFRONT)
            .approverRemark("系统：" + status.getCaption())
            .build();
        updateAuditResult(req);
    }

    public void updateForTimeOutError(String auditSubmitNo) {
        AuditRecordUpdateForAuditReq req = AuditRecordUpdateForAuditReq.builder()
            .auditSubmitNo(auditSubmitNo)
            .auditStatus(AuditStatus.REJECTED)
            .auditStatusCode(AuditStatusCode.AUDIT_TIMEOUT_REJECTED)
            .approverType(ApproverType.SYSTEM)
            .approverId(RFInnerCode.REPAYFRONT)
            .approverRemark("系统：" + AuditStatusCode.AUDIT_TIMEOUT_REJECTED.getCaption())
            .build();
        updateAuditResult(req);
    }

    public void updateAuditResult(AuditRecordUpdateForAuditReq req) {
        auditRecordRepository.updateForAudit(req);
    }

    public Optional<AuditRecordPo> selectOneUpToDate(String uid, String repayElementNo) {
        return auditRecordRepository.selectOneUpToDate(uid, repayElementNo);
    }

    public List<AuditRecordPo> selectByRepayElementNoOneDay(String uid, String repayElementNo, LocalDate submitTime) {
        return auditRecordRepository.selectByRepayElementNoOneDay(uid, repayElementNo, submitTime);
    }

    public PageInfo<AuditRecordPo> selectRange(AuditRecordPo po, RFBasePagingWithTimeReq pagingWithTimeReq) {
        return auditRecordRepository.selectRange(po, pagingWithTimeReq);
    }

    private AuditRecordPo createAuditRecordPo(RepayPolicyUserInfo userInfo) {
        AuditRecordPo po = new AuditRecordPo();
        po.setBizSerial(userInfo.getBizSerial());
        po.setRepayFlowId(userInfo.getRepayFlowId());
        po.setUid(userInfo.getUid());
        po.setRepayCategory(userInfo.getRepayElementInfo().getRepayAuditElementInfo().getRepayCategory());
        po.setRepayElementNo(userInfo.getRepayElementInfo().getRepayAuditElementInfo().getRepayElementNo());
        return po;
    }

    private void assembleCommon(AuditRecordPo po) {
        po.setAuditSubmitNo(sequenceNumClient.auditRecord());
        po.setApplicantType(ApplicantType.USER);
        po.setApplicantId("");
        po.setAuditBizType(AuditBizType.EARLY_SETTLE);
        po.setAuditStatusCode(AuditStatusCode.NORMAL);

        Date date = new Date();
        po.setAuditSubmitTime(date);
        po.setAuditFinishTime(date);
    }
}
