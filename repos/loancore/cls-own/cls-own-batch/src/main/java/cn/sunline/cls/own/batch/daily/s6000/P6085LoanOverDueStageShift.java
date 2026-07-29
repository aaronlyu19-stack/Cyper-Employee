package cn.sunline.cls.own.batch.daily.s6000;

import java.util.ArrayList;
import java.util.List;
import cn.sunline.cls.base.facility.common.RepayCommonService;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.batch.common.DataProcUtils;

/**
 * 逾期结转调外部系统
 * 
 * @author huyc
 */
public class P6085LoanOverDueStageShift implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;

	@Autowired
	private RepayCommonService repayCommonService;
	@Autowired
	private P6000EntityUtil p6000EntityUtil;

	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		List<Long> billNos = new ArrayList<>();
		List<Long> procBillNos = new ArrayList<>();
		long times = System.currentTimeMillis();
		for (LoanInfo info : infos) {
			try{
				ClsLoan loan = info.getLoan();
				billNos.add(info.getLoan().getId());
				if (logger.isDebugEnabled()) {
					logger.debug("逾期结转调外部系统处理");
					logger.debug("billNo --------------- " + info.getLoan().getBillNo());
				}
				// 先判断当日日终批量结束时借据的逾期状态和上一日日终借据逾期状态是否相等
				repayCommonService.generateShiftExceedStatus( info, loan);
				procBillNos.add(info.getLoan().getId());

			}catch (Exception e) {
				logger.error("逾期结转保存termLog异常, 合同号{}, 借据号{}", info.getLoan().getLoanAcctNo(), info.getLoan().getBillNo());
				throw e;
			}
		}
		if(loanCoreAppConfig.getDailyJobCfgBo().isP6085LoanOverDueStageShiftLogSwitch()){
			logger.info("P6085LoanOverDueStageShift数据处理,本次循环全部借据号为:{},处理 的loanId为:{},耗时:[{}]",
					DataProcUtils.append(billNos), DataProcUtils.append(procBillNos), System.currentTimeMillis() - times);
		}
		p6000EntityUtil.flushEntity();
		return line;
	}

}
