package cn.sunline.cls.own.batch.trust.s3000;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.batch.trust.s3000.proto.SynTermItem;

/**
 * 装载期供文件
 *
 * @author yuyang
 */
public class P3004SynOvdTerm implements ItemProcessor<LineItem<List<ClsTerm>>, List<SynTermItem>> {
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@Value("#{env['OrgCode']}")
	private String OrgCode;

	@Override
	public List<SynTermItem> process(LineItem<List<ClsTerm>> line) throws Exception {
		List<ClsTerm> clsTerms = line.getLineObject();
		logger.debug("装载逾期期供文件");
		List<SynTermItem> list = new ArrayList<>();
		for (ClsTerm term : clsTerms) {
			try {
				SynTermItem item = new SynTermItem();

				item.exSysTem = "Tr" + OrgCode;//对方机构号
				item.exBillNo = term.getBillNo();
				item.termNo = term.getTermNo();
				item.pmtDueDate = term.getPmtDueDate();
				item.graceDate = term.getGraceDate();
				item.termStatus = term.getTermStatus();
				item.dueBal = term.getDueBal();
//				item.loanRemainPrin = term.getLoanRemainPrin();
				item.schdPrin = term.getSchdPrin();
				item.schdInt = term.getTotInt().add(term.getAcruInt().setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_UP)).add(term.getAcruIntDelay().setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_UP));
				item.schdPen = term.getTotPen().add(term.getAcruPen().setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_UP)).add(term.getAcruPenPurpose().setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_UP))
						.add(term.getTotComp()).add(term.getAcruComp().setScale(Constants.RESULT_SCALE, BigDecimal.ROUND_HALF_UP))
						.add(term.getTotMulctFee());
				item.schdLateFee = term.getTotLateFee();
				item.schdLoanServFee = term.getSchdLoanServFee();
				item.schdTermServFee = term.getSchdTermServFee();
				item.schdTxnFee = term.getTotTxnFee();//应还手续费
				item.paidPrin = term.getPaidPrin();
				item.paidInt = term.getPaidInt();
				item.paidPen = term.getPaidPen();
				item.paidLateFee = term.getPaidLateFee();
				item.paidLoanServFee = term.getPaidLoanServFee();
				item.paidTermServFee = term.getPaidTermServFee();
				item.paidTxnFee = term.getPaidTxnFee();
				item.paidOutDate = term.getPaidOutDate();

				list.add(item);
			} catch (Exception e) {
				logger.error("装载期供文件作业异常,借据号{}", term.getBillNo());
				throw e;
			}
		}
		return list;
	}
}



