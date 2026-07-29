package cn.sunline.cls.own.batch.daily.s6000patch;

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
import cn.sunline.cls.param.def.loan.fee.LateFeeDef;

/**
 * 滞纳金收取作业
 * 宽限日收取滞纳金
 *
 * @author yuyang
 */
@Component
public class P6036PatchGenerateLateFee implements ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private FeeAcruManager feeAcruManager;
	@Autowired
	private TermManager termManager;
	@Autowired
	private IntAcruManager intAcruManager;

	@Override
	public LineItem<LoanInfo> process(LineItem<LoanInfo> line) throws Exception {
		LoanInfo info = line.getLineObject();
		if(logger.isDebugEnabled()) {
			logger.debug("滞纳金收取, billNo[{}]", info.getLoan().getBillNo());
		}
		
		try {
			if (!info.getProduct().isLateFee.getBooleanValue()) return line;
			
			ClsTerm lastTermO = termManager.findLastTermO(info);
			if (lastTermO == null) return line;
			
			// 手工停息费或者产品上配置了停计罚息
			if (!intAcruManager.isAcruPenOrFee(info, lastTermO)) {
				logger.warn("借据[{}],期供ID[{}]对应的期供处理类型为[{}],或者产品配置的停计息费.不计算违约金",
						info.getLoan().getBillNo(), lastTermO.getTermId(), lastTermO.getTermDealType());
				return line;
			}
			
			if (info.getLoan().getExpireDate().compareTo(info.getProcessDate()) > 0) {
				if (!batchFacility.shouldProcess(lastTermO.getGraceDate())) return line;
			} else {
				if (KcDateUtils.getDayOfMonth(lastTermO.getGraceDate()) != KcDateUtils.getDayOfMonth(info.getProcessDate()))
					return line;
			}
			
			LateFeeDef lateFeeDef = info.getProductSub().lateFeeDef;
		    if (lateFeeDef == null) return line;
			if (!feeAcruManager.isLateFee(info.getLoan(), info.getProduct(), lateFeeDef)) return line;
			
			// 计算滞纳金
			feeAcruManager.acruLateFee(info, lateFeeDef, lastTermO);
			
		} catch (Exception e) {
			logger.error("滞纳金收取作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
			throw e;
		}
		return line;
	}

}
