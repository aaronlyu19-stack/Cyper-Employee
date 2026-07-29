package cn.sunline.cls.own.batch.daily.s6000pre;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.batch.common.DataProcUtils;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.common.DateUtils;
import cn.sunline.common.enums.Indicator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 日切预处理标记
 * 
 * @author moruihai
 */
public class P6010PreDailyTag implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BatchStatusFacility batchFacility;

	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;

	@Autowired
	private P6000EntityUtil p6000EntityUtil;
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		List<Long> billNos = new ArrayList<>();
		Date bizDate = batchFacility.getSystemStatus().getBizDate();
		for (LoanInfo info : infos) {
			try{
				ClsLoan loan = info.getLoan();
				loan.setCutDayTag(Indicator.Y.name());
				Map<Integer, ClsTerm> termMap =  info.getTermMap();
				billNos.add(info.getLoan().getId());
				if(LoanStatus.N.equals(loan.getLoanStatus())){
					//判断是否跳过执行
					if(loanStatusWithNJumpTaged(termMap, bizDate)){
						loan.setCutDayTag(Indicator.N.name());
					}
				}


			}catch (Exception e) {
				logger.error("日切预处理标记异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
		}
		if(loanCoreAppConfig.getDailyJobCfgBo().isP6010PreDailyTagSwitch()){
			logger.info("P6010PreDailyTag数据处理,本次循环全部借据id为:{}",
					DataProcUtils.append(billNos));
		}

		p6000EntityUtil.preCutDayFlushEntity();
		
		return line;
	}

	/**
	 * 判断cls_loan 状态N时是否需要跳过日切打标
	 * @param termMap
	 * @param bizDate
	 * @return
	 */
	private boolean loanStatusWithNJumpTaged(Map<Integer, ClsTerm> termMap, Date bizDate){
		for (Map.Entry<Integer, ClsTerm> entry : termMap.entrySet()) {
			ClsTerm clsTerm = entry.getValue();
			if(DateUtils.truncatedDateCompareTo(clsTerm.getPmtDueDate(),bizDate) == 0 || bizDate.compareTo(clsTerm.getUpdatedAt())<=0
					|| (clsTerm.getPaidOutTime() != null && bizDate.compareTo(clsTerm.getPaidOutTime()) <=0)){
				return false;
			}
		}
		return true;
	}
}
