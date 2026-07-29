package cn.sunline.cls.base.facility.common;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.migrate.LoanLogSpecFiled;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @program: cls-parent
 * @description: 还款相关公用类
 * @author: moruihai
 * @create: 2021-09-17 15:06
 **/

@Service
public class RepayCommonService {

    @Autowired
    private LedgerCommonUtil standingBookCom;
    @Autowired
    private JointLoanService jointLoanService;


    /**
     * 判断日切前后是否有逾期状态变更
     * @param termMap
     * @param preTermMap
     * @return
     */
    public boolean hasTermOverDueStageChange(Map<Integer, ClsTerm> termMap, Map<Integer, ClsTerm> preTermMap){
        for (Map.Entry<Integer, ClsTerm> entry : termMap.entrySet()) {
            ClsTerm term = entry.getValue();
            ClsTerm preClsTerm = preTermMap.get(entry.getKey());
            if(Objects.isNull(term) || Objects.isNull(preClsTerm)){
                continue;
            }
            if(!term.getOverDueStage().equals(preClsTerm.getOverDueStage())){
                return true;
            }
        }
        return false;
    }

    public void generateShiftExceedStatus(LoanInfo info, ClsLoan loan){
        Map<Integer, ClsTerm> termMap = info.getTermMap();// 获取该借据下所有期供所有的期供
        Map<Integer, ClsTerm> preTermMap = info.getPreTermMap();
        if (!loan.getLoanStatus().isEnd() && loan.getCutOverDueStage() != null && (!loan.getCutOverDueStage().equals(loan.getOverDueStage()) || hasTermOverDueStageChange(termMap, preTermMap))) {
            // 调台账之前更新loan表的日切逾期状态
            loan.setCutOverDueStage(loan.getOverDueStage());
            String loanAdjustId = UUID.randomUUID().toString();
            LoanLogSpecFiled filed = new LoanLogSpecFiled();
            Optional.ofNullable(loan.getSubComponentType()).filter(s -> s.contains(BucketConstants.GUARANTEE_FEE)).ifPresent(s -> filed.setUseDoubleGuarantee(true));
            List<Integer> termNos = Lists.newArrayList();
            // 在判断哪些分期的逾期阶段发生了变化，需一起传给台账系统
            for (Map.Entry<Integer, ClsTerm> entry : termMap.entrySet()) {
                ClsTerm term = entry.getValue();
                // 只要是未结清的期供都传给台账系统
                ClsTerm preClsterm = preTermMap.get(entry.getKey());
                Pair<ClsTermExt, ClsTermExt> pair =  fetchPreAndAfterClsTermExt(info.getTermExtMap(), info.getPreTermExtMap(), term.getTermId());

                if (!term.getTermStatus().isEnd()) {
                    standingBookCom.generateTermLog(preClsterm, term, AdjustType.SHIFT_EXCEED_STATUS, loanAdjustId,
                            null, loanAdjustId,pair.getLeft(), pair.getRight());
                    termNos.add(term.getTermNo());
                }
            }
            standingBookCom.generateLoanLog(info.getPreClsLoan(), loan, null, AdjustType.SHIFT_EXCEED_STATUS,
                    loanAdjustId, filed, loanAdjustId,null,termNos);
            // 联合贷拆分子借据
            jointLoanService.generateJointLoanSubLoan(loanAdjustId, loan);
        } else {
            // 最后赋值更新每日日终逾期状态
            loan.setCutOverDueStage(loan.getOverDueStage());
        }
    }

    /**
     * 获取cls_term_ext 前后值
     * @param clsTermExtMap
     * @param preClsTermExtMap
     * @param termId
     * @return
     */
    public Pair<ClsTermExt, ClsTermExt> fetchPreAndAfterClsTermExt(Map<String, ClsTermExt> clsTermExtMap, Map<String, ClsTermExt> preClsTermExtMap, String termId){

        ClsTermExt preTermExt = null;
        ClsTermExt termExt = null;
        if(clsTermExtMap != null && clsTermExtMap.get(termId) != null){
            preTermExt = preClsTermExtMap.get(termId);
            termExt = clsTermExtMap.get(termId);
        }
        return Pair.of(preTermExt, termExt);

    }
}
