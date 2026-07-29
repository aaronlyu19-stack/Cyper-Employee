package cn.sunline.cls.own.batch.trust.s3000;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.batch.trust.s3000.proto.SynLoanItem;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.common.enums.Indicator;

/**
 * 装载借据文件
 *
 * @author yuyang
 */
public class P3001SynLoan implements ItemProcessor<LineItem<ClsLoan>, List<SynLoanItem>> {
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@Value("#{env['OrgCode']}")
	private String OrgCode;

	@Override
	public List<SynLoanItem> process(LineItem<ClsLoan> line) throws Exception {
		ClsLoan clsLoan = line.getLineObject();
		logger.debug("装载借据文件");
		List<SynLoanItem> list = new ArrayList<>();
		/*for(ClsLoan clsLoan : clsLoans){*/
		try {
			SynLoanItem item = new SynLoanItem();
			item.exSysTem = "Tr" + OrgCode;//对方机构号？
			item.exBillNo = clsLoan.getBillNo();
			item.exBizOrderId = "Tr" + clsLoan.getExBizOrderId();
			item.exOrderId = clsLoan.getExBizOrderId();//支付订单号？
			item.custId = clsLoan.getCustId();
			item.contrNo = "Tr" + clsLoan.getLoanAcctNo();
			item.productCd = "Tr" + clsLoan.getProductCd();
			item.loanTerm = clsLoan.getLoanTerm();
			item.loanPrin = clsLoan.getLoanPrin();
			item.repayMethod = clsLoan.getRepayMethod();
			item.lendingDate = clsLoan.getLendingDate();
			item.lendingAmt = clsLoan.getLendingAmt();
			item.cycleDay = clsLoan.getCycleDay();
			item.expireDate = clsLoan.getExpireDate();
			item.intRatePeriod = clsLoan.getIntRatePeriod();
			item.intRate = clsLoan.getIntRate();
			item.penRadix = clsLoan.getPenRadix();
			item.penRatePeriod = clsLoan.getPenRatePeriod();
			item.penRate = clsLoan.getPenRate();
			item.loanStatus = clsLoan.getLoanStatus();
			item.isCompen = clsLoan.getLoanStatus() == LoanStatus.C ? Indicator.Y : Indicator.N;
			list.add(item);

		} catch (Exception e) {
			logger.error("装载借据文件作业异常,借据号{}", clsLoan.getBillNo());
			throw e;
		}
		//}
		return list;
	}

}



