package cn.sunline.cls.own.batch.daily.s6000;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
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
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.helper.DateEvaluator;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.common.KC;

/**
 * 结转日处理
 * 
 * @author yuyang
 */
public class P6050CycleDay implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private DateEvaluator dateEvaluator;
	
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
		List<Long> procBillNos = new ArrayList<>();
		
		for (LoanInfo info : infos) {
			logger.debug("结转日处理");
			logger.debug("billNo --------------- " + info.getLoan().getBillNo());
			
			try{
				ClsLoan loan = info.getLoan();
				billNos.add(info.getLoan().getId());
				// 判断是否结转日
				if(!batchFacility.shouldProcess(info.getLoan().getNextCycleDate())) continue;;
				if(KC.date.truncatedDateCompareTo(loan.getNextCycleDate(), loan.getExpireDate()) >0) continue;;
				logger.debug("结转日处理开始");
				
				// 重置当期还款金额
				loan.setCtdPaidAmt(BigDecimal.ZERO);
				
				// 设置上个结转日 上个约扣日
				loan.setLastCycleDate(loan.getNextCycleDate());
				
				if(KC.date.truncatedDateCompareTo(loan.getNextCycleDate(), loan.getExpireDate()) == 0){
					logger.debug("最后一期，最后一个账单日，下个结转日不跳转");
					continue;
				}
				
				// 设置下个结转日
				if (info.getCurrTerm() != null) {
					loan.setNextCycleDate(info.getCurrTerm().getPmtDueDate());
					logger.info("更新loan上下个结息日期NextCycleDate={}",loan.getNextCycleDate());
				}
//			loan.setNextCycleDate(DateUtils.getNextCycleDate(loan.getNextCycleDate(), info.getProduct(), info.getLoan().getRepayMethod(), loan.getCycleInterval()));
				
				// 存在提前还当期、未来 会提前结转，提前结转nextCycleDate不变、nextPmtDate改变
				Date pmtDueDate = dateEvaluator.getPmtDueDate(loan.getNextCycleDate(), info.getProduct());
				if(KC.date.truncatedDateCompareTo(pmtDueDate, loan.getPmtDueDate()) > 0){
					
					
					// 设置到期还款日
					loan.setPmtDueDate(dateEvaluator.getPmtDueDate(loan.getNextCycleDate(), info.getProduct()));
					
					
					// 设置宽限日
					if(!loan.getLoanStatus().isOverDue()){
						// 设置约定还款日
						loan.setLastDdDate(loan.getDdDate());
						loan.setDdDate(dateEvaluator.getDdDate(loan.getPmtDueDate(), info.getProduct()));
						loan.setGraceDate(dateEvaluator.getGraceDate(loan.getPmtDueDate(), info.getProduct()));
					}
				}
				
				procBillNos.add(info.getLoan().getId());
			}catch (Exception e) {
				logger.error("结转日处理作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
		}
		if(loanCoreAppConfig.getDailyJobCfgBo().isP6050CycleDayLogSwitch()){
			logger.info("P6050CycleDay数据处理,本次循环全部借据号为:{},处理 的loanId为:{}",
					KC.json.serializerNoType(billNos), KC.json.serializerNoType(procBillNos));
		}
		p6000EntityUtil.flushEntity();
		return line;
	}
	
}
