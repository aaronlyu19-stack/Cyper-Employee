package cn.sunline.cls.own.batch.daily.s6000;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.xfr.Transfer;
import cn.sunline.cls.base.facility.loan.xfr.TransferFactory;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.batch.common.DataProcUtils;
import cn.sunline.common.KC;

/**
 * 结息日期供结转
 * 
 * @author yuyang
 */
public class P6010LoanTransfer implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private TransferFactory transferFactory;
	@Autowired
	private LoanManager loanManager;

	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;
	@Autowired
	private P6000EntityUtil p6000EntityUtil;
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		List<Long> billNos = new ArrayList<>();
		List<Long> skipBillNos = new ArrayList<>();
		for (LoanInfo info : infos) {
			if(logger.isDebugEnabled()) {
				logger.debug("期供结转作业,billNo[{}],nextCycleDate[{}],expireDate[{}]", info.getLoan().getBillNo() 
						,KC.date.format(info.getLoan().getNextCycleDate(), KC.datetimePattern.DATE)
						,KC.date.format(info.getLoan().getExpireDate(), KC.datetimePattern.DATE));
			}
			
			try{
				ClsLoan loan = info.getLoan();
				billNos.add(info.getLoan().getId());
				// 下个结息日执行计划转移, 到期后不再转移
				if(!batchFacility.shouldProcess(loan.getNextCycleDate()) 
						|| KC.date.truncatedCompareTo(loan.getNextCycleDate(), loan.getExpireDate(), Calendar.DATE) >0){
					skipBillNos.add(loan.getId()); 
					continue;
				}
				
				logger.info("loan.id={},借据[{}]第[{}]期结转开始",
						info.getLoan().getId(), info.getLoan().getBillNo(), info.getLoan().getTermNo());
				
				// 正常转移
				Transfer transfer = transferFactory.defineXfr(loan.getRepayMethod().getXfrIn());
				transfer.cycleDayXfr(info, info.getCurrTerm());
				
				
				// 期数翻盘
				if(loan.getTermNo().intValue() != loan.getLoanTerm().intValue()){
					loan.setTermNo(loan.getTermNo() +1);
				}
				
				if(info.getCurrTerm() != null){
					info.setCurrTerm(info.getTermMap().get(loan.getTermNo()));
				}
				
				// 更新loan
				loanManager.statLoan(info);
			}catch (Exception e) {
				logger.error("期供结转作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
		}
		if(loanCoreAppConfig.getDailyJobCfgBo().isP6010LoanTransferLogSwitch()){
			logger.info("P6010LoanTransfer数据处理,本次循环全部借据id为:{},跳过的loanId为:{}",
					DataProcUtils.append(billNos),DataProcUtils.append(skipBillNos));	
		}
		p6000EntityUtil.flushEntity();
		return line;
	}
}
