package cn.sunline.cls.own.batch.penAcru;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @Author: Qin Ling
 * @Description: 数禾还款撤销罚息补记结果通知台账
 * @Date:Create：in 2020/9/26 14:57
 */
public class P5000PenAcruNotice implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LedgerCommonUtil standingBookCom;
	@Autowired
	private JointLoanService jointLoanService;

    @Autowired
    private LoanInquirer loanInquirer;

    @Autowired
    private TermManager termManager;

	@Autowired
	private P6000EntityUtil p6000EntityUtil;

    @Override
    public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
        List<LoanInfo> infos = line.getLineObject();
        for (LoanInfo info : infos) {
			if(info.getLoan() == null){
				continue;
			}
        	try{
        		ClsLoan preClsLoan = info.getPreClsLoan();
        		Map<Integer, ClsTerm> preTermMap = info.getPreTermMap();
        		if(!Objects.isNull(preClsLoan)){
        			String loanAdjustId= UUID.randomUUID().toString();
					List<Integer> termNos = Lists.newArrayList();
        			ClsLoan loan = loanInquirer.findLoanByBillNo(preClsLoan.getBillNo());

        			Collection<ClsTerm> values = preTermMap.values();
        			values.forEach(preTerm -> {
        				//获取补记后的term，防止从info中拿不到更新的值，从数据库重新查一遍
        				ClsTerm postTerm = termManager.findClsTermByBillNoAndTermId(preTerm.getBillNo(), preTerm.getTermId());
        				//调台账处理逻辑
        				standingBookCom.generateTermLog(preTerm, postTerm, AdjustType.INTEREST_AND_LATE_FEE, loanAdjustId,null,loanAdjustId);
						termNos.add(preTerm.getTermNo());
        			});
					standingBookCom.generateLoanLog(preClsLoan,loan,null, AdjustType.INTEREST_AND_LATE_FEE, loanAdjustId,null,loanAdjustId,null,termNos);
					// 联合贷拆分子借据
					jointLoanService.generateJointLoanSubLoan(loanAdjustId, loan);
        		}
        	}catch (Exception e) {
        		logger.error("还款撤销罚息补记结果通知台账保存log表异常, 合同号{}, 借据号{}", info.getLoan().getLoanAcctNo(), info.getLoan().getBillNo());
        		throw e;
        	}
        }

		p6000EntityUtil.p5000PenAcruNoticeFlushEntity();
        return line;
    }
}
