package cn.sunline.cls.own.batch.daily.s6000;

import java.util.ArrayList;
import java.util.List;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.interest.IntAcruManager;
import cn.sunline.cls.own.batch.common.DataProcUtils;
/**
 * 当日利息累计
 * 
 * @author liruilin
 */
public class P6027InterestAcruToday implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());	
	
	@Autowired
	private IntAcruManager intAcruManager;

	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;
	@Autowired
	private P6000EntityUtil p6000EntityUtil;
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		List<Long> billNos = new ArrayList<>();
		for (LoanInfo info : infos) {
			if(logger.isDebugEnabled()) {
				logger.debug("当日利息累计处理, billNo[{}]", info.getLoan().getBillNo());
			}
			try{
				// 利息补记
				intAcruManager.acruAllInt(info, 1);
			}catch (Exception e) {
				logger.error("当日计息作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
			billNos.add(info.getLoan().getId());
		}
		if(loanCoreAppConfig.getDailyJobCfgBo().isP6027InterestAcruTodayLogSwitch()){
			logger.info("P6027InterestAcruToday数据处理,loanId为:{}", DataProcUtils.append(billNos));
		}
		p6000EntityUtil.flushEntity();
		return line;
	}
}
