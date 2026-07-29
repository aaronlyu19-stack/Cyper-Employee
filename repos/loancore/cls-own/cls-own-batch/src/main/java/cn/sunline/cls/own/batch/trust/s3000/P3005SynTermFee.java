package cn.sunline.cls.own.batch.trust.s3000;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.own.batch.trust.s3000.proto.SynTermFeeItem;

/**
 * 装载期供费用文件
 *
 * @author yuyang
 */
public class P3005SynTermFee implements ItemProcessor<LineItem<List<ClsTermFee>>, List<SynTermFeeItem>> {
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@Value("#{env['OrgCode']}")
	private String OrgCode;

	@Override
	public List<SynTermFeeItem> process(LineItem<List<ClsTermFee>> line) throws Exception {
		List<ClsTermFee> clsTermFees = line.getLineObject();
		logger.debug("装载期供文件");
		List<SynTermFeeItem> list = new ArrayList<>();
		for (ClsTermFee clsTermfee : clsTermFees) {
			try {
				SynTermFeeItem item = new SynTermFeeItem();
				item.exSysTem = "Tr" + OrgCode;//对方机构号
				item.exBillNo = clsTermfee.getBillNo();
				item.termNo = clsTermfee.getTermNo();
				item.loanFeeCd = clsTermfee.getLoanFeeCd();
				item.loanFeeName = clsTermfee.getLoanFeeName();
				item.trFeeAmt = clsTermfee.getSchdFeeAmt();
				item.paidFeeAmt = clsTermfee.getPaidFeeAmt();
				list.add(item);
			} catch (Exception e) {
				logger.error("装载期供费用文件作业异常,借据号{}", clsTermfee.getBillNo());
				throw e;
			}
		}
		return list;
	}
}



