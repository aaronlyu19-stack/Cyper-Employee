package cn.sunline.cls.own.batch.daily.s6001;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.manager.StmtManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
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
public class P6001StmtProc implements ItemProcessor<LineItem<ClsStmt>, ClsStmt> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private StmtManager stmtManager;
	@Autowired
	private BatchStatusFacility batchFacility;

	@Override
	public ClsStmt process(LineItem<ClsStmt> line) throws Exception {
		ClsStmt stmt = line.getLineObject();
		logger.debug("contrNo --------------- " + stmt.getLoanAcctNo());
		
		// 业务日期为账单日当天更新账单状态为已出账单
		if (batchFacility.shouldProcess(DateUtils.addDays(stmt.getStmtDate(), -1))) {
			stmt.setStmtStatus(StmtStatus.N);
		}
		
		List<ClsTerm> allTerms = loanInquirer.findTermByContrNo(stmt.getLoanAcctNo());
		for (ClsTerm term : allTerms) {
			stmtManager.updateStmtStatus(stmt, term);
		}
		return stmt;
	}
}
