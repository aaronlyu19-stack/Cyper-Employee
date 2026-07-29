package cn.sunline.cls.own.batch.daily.s6000;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.own.batch.common.DataProcUtils;

/**
 * 借据统计
 * 
 * @author yuyang
 */
public class P6060StatLoan implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private LoanManager loanManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;
	@Autowired
	private P6000EntityUtil p6000EntityUtil;

	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		List<Long> billNos = new ArrayList<>();
		for (LoanInfo info : infos) {
			if(info.getLoan() == null){
				continue;
			}
			if(logger.isDebugEnabled()) {
				logger.debug("借据统计处理, billNo[{}]", info.getLoan().getBillNo());
			}
			
			try{
				loanManager.statLoan(info);
			}catch (Exception e) {
				logger.error("借据统计作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
			billNos.add(info.getLoan().getId());
		}
		if(loanCoreAppConfig.getDailyJobCfgBo().isP6060StatLoanLogSwitch()){
			logger.info("P6060StatLoan数据处理,loanId为:{}", DataProcUtils.append(billNos));
		}
		p6000EntityUtil.flushEntity();
		return line;
	}
}
