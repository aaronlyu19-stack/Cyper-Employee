package cn.sunline.cls.own.batch.daily.s6000patch;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;

/**
 * 借据统计
 * 
 * @author yuyang
 */
public class P6060PatchStatLoan implements ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private LoanManager loanManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Override
	public LineItem<LoanInfo> process(LineItem<LoanInfo> line) throws Exception {
		LoanInfo info = line.getLineObject();
		if(logger.isDebugEnabled()) {
			logger.debug("借据统计处理, billNo[{}]", info.getLoan().getBillNo());
		}
		
		try{
			loanManager.statLoan(info);
		}catch (Exception e) {
			logger.error("借据统计作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
			throw e;
		}
		return line;
	}
}
