package cn.sunline.cls.base.facility.manager;

import cn.sunline.cls.base.facility.context.TxnInfo;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 交易相关管理器
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/11/30
 */
@Service
public class TxnInfoManager {

    @Autowired
    private LoanInquirer loanInquirer;

    /**
     * 构建交易上下文对象
     *
     * @param billNo
     * @param termIds
     * @return
     */
    public TxnInfo buildTxnInfo(String billNo, List<String> termIds) {
        TxnInfo txnInfo = new TxnInfo();
        if (StringUtils.isNotBlank(billNo)) {
            ClsLoan loan = loanInquirer.findLoanByBillNo(billNo);
            ClsLoan preLoan = new ClsLoan();
            preLoan.fillValueFromBO(loan.toBO());
            txnInfo.setLoan(loan);
            txnInfo.setPreClsLoan(preLoan);

            if (CollectionUtils.isNotEmpty(termIds)) {
                Map<String, ClsTerm> terms = new HashMap<>(termIds.size());
                Map<String, ClsTerm> preTerms = new HashMap<>(termIds.size());
                List<ClsTerm> clsTerms = loanInquirer.findTermByBillNoAndTermId(Lists.newArrayList(billNo), termIds);
                if (CollectionUtils.isNotEmpty(clsTerms)) {
                    clsTerms.forEach(term -> {
                        ClsTerm preTerm = new ClsTerm();
                        preTerm.fillValueFromBO(term.toBO());
                        terms.put(term.getTermId(), term);
                        preTerms.put(term.getTermId(), preTerm);
                    });
                }
                txnInfo.setClsTermMap(terms);
                txnInfo.setPreClsTermMap(preTerms);
                final List<ClsTermExt> clsTermExts = loanInquirer.findClsTermExtByBillNo(billNo, termIds);
                Map<String, ClsTermExt> termExtMap = new HashMap<>(termIds.size());
                Map<String, ClsTermExt> preTermExtMap = new HashMap<>(termIds.size());
                if (CollectionUtils.isNotEmpty(clsTermExts)) {
                    clsTermExts.forEach(termExt -> {
                        ClsTermExt preTermExt = new ClsTermExt();
                        preTermExt.fillValueFromBO(termExt.toBO());
                        termExtMap.put(termExt.getTermId(), termExt);
                        preTermExtMap.put(termExt.getTermId(), preTermExt);
                    });
                }
                txnInfo.setClsTermExtMap(termExtMap);
                txnInfo.setPreTermExtMap(preTermExtMap);
            }
        }
        return txnInfo;
    }

}
