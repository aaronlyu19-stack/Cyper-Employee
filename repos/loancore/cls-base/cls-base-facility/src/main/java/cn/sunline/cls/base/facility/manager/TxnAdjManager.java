package cn.sunline.cls.base.facility.manager;

import java.util.List;

import cn.sunline.cls.infrastructure.server.repos.RClsTxnAdjReg;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnAdjReg;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegReq;
import cn.sunline.cls.own.service.api.tfb.proto.TxnAdj;
import cn.sunline.cls.param.enums.AuditResult;
import cn.sunline.cls.param.enums.TxnAdjStatus;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;

/**
 * 调账
 *
 * @author chenpengyu 13526652680
 * 2017年5月25日 下午5:45:20
 */
@Service
public class TxnAdjManager {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private RClsTxnAdjReg rClsTxnAdjReg;
    @Autowired
    private SystemStatusService globalManagementService;

    /**
     * 判断某借据某期是否可以调账
     *
     * @return
     * @author chenpengyu 13526652680
     * 2017年5月25日 下午5:47:33
     */
    public Boolean isCanAdj(String billNo, int termNo) {
        logger.debug("判断是否可以调账,billNo:[{}], termNo:[{}]", billNo, termNo);
        List<ClsTerm> termList = loanInquirer.findTermByBillNo(billNo);

        for (ClsTerm term : termList) {
            if (term.getTermNo() > termNo && term.getTermStatus().isEnd()) {
                //存在当期之后已经结清的期供 不允许跨期调账
                return false;
            }
        }
        return true;
    }

    /**
     * 初始化调账记录
     *
     * @param req
     * @param billNo
     * @param txnadj
     * @param clsTerm
     * @return
     */
    public ClsTxnAdjReg initClsTxnAdjReg(TFBTxnAdjRegReq req, String billNo, TxnAdj txnadj, ClsTerm clsTerm) {
        ClsTxnAdjReg clsTxnAdjReg = new ClsTxnAdjReg();
        clsTxnAdjReg.setUid(clsTerm.getUid());
        clsTxnAdjReg.setOrg(KC.threadLocal.getCurrentOrg());
        clsTxnAdjReg.setTxnAdjId(req.getExTxnSeq());
        clsTxnAdjReg.setBillNo(billNo);
        clsTxnAdjReg.setTermNo(clsTerm.getTermNo());
        clsTxnAdjReg.setApplyMemo(txnadj.getAuditMemo());
        clsTxnAdjReg.setApplyTime(globalManagementService.getSystemStatus().getBizDateTime());
        clsTxnAdjReg.setAuditResult(AuditResult.U);
        clsTxnAdjReg.setTxnAdjStatus(TxnAdjStatus.S);
        clsTxnAdjReg.setIsNeedAudit(Indicator.N);
        clsTxnAdjReg.setTxnCode(TxnCode.valueOf(txnadj.getTxnCode()));
        clsTxnAdjReg.setTxnDesc(clsTxnAdjReg.getTxnCode().getDesc());
        clsTxnAdjReg.setTxnAmt(txnadj.getTxnAmt().negate());
        clsTxnAdjReg.setApplyUserId(KC.threadLocal.getUserId());
        clsTxnAdjReg.setApplyUserName("");
        clsTxnAdjReg.setBnpType(clsTxnAdjReg.getTxnCode().getLogicModule().getBucketType());
        clsTxnAdjReg.setAuditTime(globalManagementService.getSystemStatus().getBizDate());
        clsTxnAdjReg.setAuditUserId("");
        clsTxnAdjReg.setAuditUserName("");
        clsTxnAdjReg.setAuditMemo(txnadj.getAuditMemo());
        try {
            rClsTxnAdjReg.save(clsTxnAdjReg);
        } catch (Exception e) {
            throw new ProcessException("调账申请异常" + e.getMessage());
        }
        return clsTxnAdjReg;
    }

    /**
     * 更新调账记录
     *
     * @param clsTxnAdjReg
     */
    public void updateClsTxnAdjReg(ClsTxnAdjReg clsTxnAdjReg) {
        rClsTxnAdjReg.save(clsTxnAdjReg);
    }

}
