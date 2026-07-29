package cn.sunline.cls.base.facility.manager;


import cn.sunline.cls.base.facility.context.TxnInfo;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.migrate.LoanLogSpecFiled;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 台账相关管理
 *
 * @author wangtaotao
 */
@Component
public class LedgerBusinessManager {

    @Autowired
    private LedgerCommonUtil standingBookCom;
    @Autowired
    private JointLoanService jointLoanService;

    /**
     * 处理台账
     *
     * @param loanAdjustId
     * @param logUnionId
     * @param txnInfo
     * @return
     */
    public void dealAdjustLog(String loanAdjustId, String logUnionId, TxnInfo txnInfo) {
        final ClsLoan postLoan = txnInfo.getLoan();
        final ClsLoan preLoan = txnInfo.getPreClsLoan();
        final Map<String, ClsTerm> postClsTermMap = txnInfo.getClsTermMap();
        final Map<String, ClsTerm> preClsTermMap = txnInfo.getPreClsTermMap();
        final Map<String, ClsTermExt> preTermExtMap = txnInfo.getPreTermExtMap();
        final Map<String, ClsTermExt> postTermExtMap = txnInfo.getClsTermExtMap();
        List<Integer> termNos = Lists.newArrayList();
        for (Map.Entry<String, ClsTerm> entry : preClsTermMap.entrySet()) {
            final String termId = entry.getKey();
            // 调用台账逻辑处理，获取调整后的数据
            ClsTerm postTerm = postClsTermMap.get(termId);
            ClsTermExt postTermExt = postTermExtMap.get(termId);
            standingBookCom.generateTermLog(preClsTermMap.get(termId), postTerm, AdjustType.ADJUST, loanAdjustId, null, logUnionId, preTermExtMap.get(termId), postTermExt);
            termNos.add(postTerm.getTermNo());
        }
        // 调用台账逻辑处理，获取调整后的数据
        LoanLogSpecFiled logSpecFiled = new LoanLogSpecFiled();
        Optional.ofNullable(postLoan.getSubComponentType()).filter(s -> s.contains(BucketConstants.GUARANTEE_FEE)).ifPresent(s -> logSpecFiled.setUseDoubleGuarantee(true));
        standingBookCom.generateLoanLog(preLoan, postLoan, null, AdjustType.ADJUST, loanAdjustId, logSpecFiled, logUnionId, null, termNos);
        // 联合贷拆分子借据
        jointLoanService.generateJointLoanSubLoan(logUnionId, postLoan);
    }
}
