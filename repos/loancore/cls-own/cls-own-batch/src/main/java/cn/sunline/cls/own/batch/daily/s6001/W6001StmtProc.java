package cn.sunline.cls.own.batch.daily.s6001;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.manager.StmtManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.StmtStatus;
import cn.sunline.common.DateUtils;

/**
 * 账单制账单处理
 * 1.账单日当天的处理：修改当期账单为已出账
 * 2.还款日当天处理：如果未还款修改当期账单为已逾期
 * 
 * @author yuyang
 */
public class W6001StmtProc implements ItemWriter<ClsStmt> {
	
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private StmtManager stmtManager;
	@Autowired
	private BatchStatusFacility batchFacility;

	@Autowired
	private P6000EntityUtil p6000EntityUtil;

	@Override
	public void write(List<? extends ClsStmt> items) throws Exception {
		Set<String> accnos = new HashSet<String>();
		Map<String, ClsStmt> stmts = new HashMap<String, ClsStmt>(KcNumberUtils.preventDilatation(items.size()));
		for(ClsStmt stmt : items) {
			// 业务日期为账单日当天更新账单状态为已出账单
			if (batchFacility.shouldProcess(DateUtils.addDays(stmt.getStmtDate(), -1))) {
				stmt.setStmtStatus(StmtStatus.N);
			}
			accnos.add(stmt.getLoanAcctNo());
			stmts.put(stmt.getStmtNo() + stmt.getLoanAcctNo(), stmt);
		}
		
		List<ClsTerm> allTerms = loanInquirer.findLendingTermByContrNos(accnos);
		for (ClsTerm term : allTerms) {
			stmtManager.updateStmtStatus(stmts.get(term.getStmtNo() + term.getLoanAcctNo()), term);
		}

		p6000EntityUtil.w6001StmtProcFlushEntity();
	}
	
}
