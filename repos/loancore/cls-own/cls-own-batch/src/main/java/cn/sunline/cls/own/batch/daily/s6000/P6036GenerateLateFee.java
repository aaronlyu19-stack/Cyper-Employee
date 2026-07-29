package cn.sunline.cls.own.batch.daily.s6000;

import java.util.ArrayList;
import java.util.List;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.fee.FeeAcruManager;
import cn.sunline.cls.base.facility.loan.interest.IntAcruManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.util.KcDateUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.batch.common.DataProcUtils;
import cn.sunline.cls.param.def.loan.fee.LateFeeDef;

/**
 * 滞纳金收取作业
 * 宽限日收取滞纳金
 *
 * @author yuyang
 */
@Component
public class P6036GenerateLateFee implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private FeeAcruManager feeAcruManager;
	@Autowired
	private TermManager termManager;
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
		List<Long> procBillNos = new ArrayList<>();
		for (LoanInfo info : infos) {
			if(logger.isDebugEnabled()) {
				logger.debug("滞纳金收取, billNo[{}]", info.getLoan().getBillNo());
			}
			billNos.add(info.getLoan().getId());
			try {
				if (!info.getProduct().isLateFee.getBooleanValue()) continue;
				
				ClsTerm lastTermO = termManager.findLastTermO(info);
				if (lastTermO == null) continue;
				
				// 手工停息费或者产品上配置了停计罚息
				if (!intAcruManager.isAcruPenOrFee(info, lastTermO)) {
					logger.debug("借据[{}],期供ID[{}]对应的期供处理类型为[{}],或者产品配置的停计息费.不计算违约金",
							info.getLoan().getBillNo(), lastTermO.getTermId(), lastTermO.getTermDealType());
					continue;
				}
				
				if (info.getLoan().getExpireDate().compareTo(info.getProcessDate()) > 0) {
					if (!batchFacility.shouldProcess(lastTermO.getGraceDate())) continue;
				} else {
					if (KcDateUtils.getDayOfMonth(lastTermO.getGraceDate()) != KcDateUtils.getDayOfMonth(info.getProcessDate()))
						continue;
				}
				
				LateFeeDef lateFeeDef = info.getProductSub().lateFeeDef;
			    if (lateFeeDef == null) continue;
				if (!feeAcruManager.isLateFee(info.getLoan(), info.getProduct(), lateFeeDef)) continue;
				
				// 计算滞纳金
				feeAcruManager.acruLateFee(info, lateFeeDef, lastTermO);
				procBillNos.add(info.getLoan().getId());
			} catch (Exception e) {
				logger.error("滞纳金收取作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
		}
		if(loanCoreAppConfig.getDailyJobCfgBo().isP6036GenerateLateFeeLogSwitch()){
			logger.info("P6036GenerateLateFee数据处理,本次循环全部借据号为:{},处理 的loanId为:{}",
					DataProcUtils.append(billNos), DataProcUtils.append(procBillNos));
		}
		p6000EntityUtil.flushEntity();
		return line;
	}

}
