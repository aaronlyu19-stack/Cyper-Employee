package cn.sunline.cls.own.batch.daily.s6000;

import java.util.ArrayList;
import java.util.List;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import cn.sunline.cls.param.constants.ShuHeCommonConstans;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.helper.DateEvaluator;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.posting.AgeCodeManager;
import cn.sunline.cls.own.batch.common.DataProcUtils;
import cn.sunline.cls.param.enums.AgingChgMode;
/**
 * 提升账龄处理
 * 
 * @author yuyang
 */
public class P6020LoanAge implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private AgeCodeManager ageCodeManager;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private DateEvaluator dateEvaluator;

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
			if(logger.isDebugEnabled()) {
				logger.debug("提升账龄处理, billNo[{}]", info.getLoan().getBillNo());
			}
			billNos.add(info.getLoan().getId());
			try{
				boolean shouldProcessInd = batchFacility.shouldProcess(info.getLoan().getNextAgingDate());
				// 账龄提生日或者超放补建订单的，更新账龄
				if(shouldProcessInd
						|| (ShuHeCommonConstans.OVER_REBUILD.equals(info.getLoan().getExtOrderType())
						&& info.getLoan().getSetupDate().equals(info.getProcessDate()))){
					loanManager.statLoan(info);
					ageCodeManager.updateAgeCode(info, AgingChgMode.C);
					// 计算下个账龄提升日期
					if (shouldProcessInd) {
						info.getLoan().setNextAgingDate(dateEvaluator.getNextDate(info.getLoan().getNextAgingDate(), info.getLoan().getRepayMethod(), info.getProduct().cycleTypeMap.get(info.getLoan().getRepayMethod()), info.getLoan().getCycleInterval()));
					}
					procBillNos.add(info.getLoan().getId());
				}
				
			}catch (Exception e) {
				logger.error("提升账龄处理作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
		}
		if(loanCoreAppConfig.getDailyJobCfgBo().isP6020LoanAgeLogSwitch()){
			logger.info("P6020LoanAge数据处理,本次循环全部借据号为:{},处理 的loanId为:{}",
					DataProcUtils.append(billNos), DataProcUtils.append(procBillNos));
		}
		p6000EntityUtil.flushEntity();
		return line;
	}
}
