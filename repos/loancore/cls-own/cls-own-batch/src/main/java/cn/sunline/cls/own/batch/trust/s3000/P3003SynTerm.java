package cn.sunline.cls.own.batch.trust.s3000;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.batch.trust.s3000.proto.SynTermItem;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.enums.Indicator;

/**
 * 装载期供文件
 *
 * @author yuyang
 */
public class P3003SynTerm implements ItemProcessor<LineItem<List<ClsTerm>>, List<SynTermItem>> {
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@Value("#{env['OrgCode']}")
	private String OrgCode;

	@Override
	public List<SynTermItem> process(LineItem<List<ClsTerm>> line) throws Exception {
		List<ClsTerm> clsTerms = line.getLineObject();
		logger.debug("装载期供文件");
		List<SynTermItem> list = new ArrayList<>();
		for (ClsTerm clsTerm : clsTerms) {
			if (!clsTerm.getAgeCd().equals("0")) return list;
			try {
				SynTermItem item = new SynTermItem();
				item.exSysTem = "Tr" + OrgCode;//对方机构号
				item.exBillNo = clsTerm.getBillNo();
				item.termNo = clsTerm.getTermNo();
				item.pmtDueDate = clsTerm.getPmtDueDate();
				item.graceDate = clsTerm.getGraceDate();
				item.termStatus = clsTerm.getTermStatus();
				item.isCompen = clsTerm.getTermStatus() == TermStatus.C ? Indicator.Y : Indicator.N;
				item.dueBal = clsTerm.getDueBal();
//				item.loanRemainPrin = clsTerm.getLoanRemainPrin();
				item.schdPrin = clsTerm.getSchdPrin();
				item.schdInt = clsTerm.getSchdInt();
				item.schdPen = clsTerm.getTotPen();//?罚息
				//item.schdLateFee=clsTerm.getTotLateFee();//?滞纳金
				//ctd_late_fee
				item.schdLateFee = clsTerm.getCtdLateFee();//当期滞纳金
				item.schdLoanServFee = clsTerm.getSchdLoanServFee();
				item.schdTermServFee = clsTerm.getSchdTermServFee();
				item.schdTxnFee = clsTerm.getTotTxnFee();//应还手续费?
				item.paidPrin = clsTerm.getPaidPrin();
				item.paidInt = clsTerm.getPaidInt();
				item.paidPen = clsTerm.getPaidPen();
				item.paidLateFee = clsTerm.getPaidLateFee();
				item.paidLoanServFee = clsTerm.getPaidLoanServFee();
				item.paidTermServFee = clsTerm.getPaidTermServFee();
				item.paidTxnFee = clsTerm.getPaidTxnFee();
				item.paidOutDate = clsTerm.getPaidOutDate();
				list.add(item);
			} catch (Exception e) {
				logger.error("装载期供文件作业异常,借据号{}", clsTerm.getBillNo());
				throw e;
			}
		}
		return list;
	}
}