package cn.sunline.cls.base.facility.loan;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.sunline.cls.base.facility.context.JointContext;
import cn.sunline.cls.base.facility.manager.joint.IJointManager;
import cn.sunline.cls.base.facility.manager.joint.JointManagerFactory;
import cn.sunline.cls.base.facility.query.LedgerInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.ClsTermLog;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.api.pp.protocol.SubLoanReq;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/6/17 5:45 PM
 */
@Service
public class JointLoanService {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private LedgerInquirer ledgerInquirer;
    @PersistenceContext(unitName = "default")
    private EntityManager em;


    /**
     * 基于log流水拆分联合贷子借据变更流水
     * @param loanUnionId   logId
     * @param postLoan      变更后借据
     */
    public void generateJointLoanSubLoan(String loanUnionId, ClsLoan postLoan) {
        try {
            if (Indicator.Y != postLoan.getIsJointLoan()) {
                return;
            }
            ClsLoanLog loanLog = ledgerInquirer.queryClsLoanLogByLogUnionId(loanUnionId);
            generateJointLoanSubLoan(loanUnionId, postLoan, loanLog,null);
        } catch (Exception e) {
            log.warn("联合贷子借据拆分失败，bill_no:{},caller:{}", postLoan.getBillNo(), ParameterThreadLocal.getRequester(), e);
            throw e;
        }
    }


    /**
     * 基于log流水拆分联合贷子借据变更流水
     * @param loanUnionId   logId
     * @param postLoan      变更后借据
     * @param subLoanRechargeList    子借据回灌信息
     */
    public void generateJointLoanSubLoan(String loanUnionId, ClsLoan postLoan,List<SubLoanReq> subLoanRechargeList) {
        try {
            if (Indicator.Y != postLoan.getIsJointLoan()) {
                return;
            }
            ClsLoanLog loanLog = ledgerInquirer.queryClsLoanLogByLogUnionId(loanUnionId);
            generateJointLoanSubLoan(loanUnionId, postLoan, loanLog,subLoanRechargeList);
        } catch (Exception e) {
            log.warn("联合贷子借据拆分失败，bill_no:{},caller:{}", postLoan.getBillNo(), ParameterThreadLocal.getRequester(), e);
            throw e;
        }
    }

    /**
     * 基于log流水拆分联合贷子借据变更流水
     *
     * @param loanUnionId   logId
     * @param postLoan      变更后借据
     * @param loanLog       借据流水
     */
    public void generateJointLoanSubLoan(String loanUnionId, ClsLoan postLoan, ClsLoanLog loanLog,List<SubLoanReq> subLoanRechargeList) {
        if (Indicator.Y != postLoan.getIsJointLoan()) {
            return;
        }
        if (loanLog == null) {
            RespCode.E_999.exception(String.format("借据变更流水不存在，bill_no:%s,loanUnionId:%s", postLoan.getBillNo(), loanUnionId));
        }
        List<ClsTermLog> termLogList = ledgerInquirer.queryClsTermLogByLogUnionId(loanUnionId);
        JointContext jointLoanContext = new JointContext();
        jointLoanContext.setPostLoan(postLoan);
        jointLoanContext.setLoanLog(loanLog);
        jointLoanContext.setClsTermLogs(termLogList);
        jointLoanContext.setSubLoanRechargeList(subLoanRechargeList);
        IJointManager jointManager = JointManagerFactory.getJointManager(loanLog.getAdjustType());
        jointManager.jointLoanSplit(jointLoanContext);
    }

}
