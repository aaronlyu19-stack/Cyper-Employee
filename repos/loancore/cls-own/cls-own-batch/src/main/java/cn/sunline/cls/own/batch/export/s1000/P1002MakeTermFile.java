package cn.sunline.cls.own.batch.export.s1000;

import java.util.ArrayList;
import java.util.List;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.batch.export.s1000.items.LoanTermExpItem;

/**
 * 催收卸数文件 - 期供
 *
 * @author chenpengyu 13526652680
 * 2017年6月9日 上午11:10:33
 */
public class P1002MakeTermFile implements ItemProcessor<I1000OverDueInfo, I1000OverDueInfo> {

	@Autowired
	private TermManager termManager;

	@Override
	public I1000OverDueInfo process(I1000OverDueInfo line) throws Exception {
		I1000OverDueInfo info = line;
		List<LoanTermExpItem> termItemList = new ArrayList<LoanTermExpItem>();

		for (ClsTerm term : info.getTermList()) {

			//如果是转出计划(首期)  不传
			if (term.getTermType().isXfrOut()) {
				continue;
			}

			LoanTermExpItem item = new LoanTermExpItem();

			item.setTermId(term.getId().toString());
			item.setCustId(term.getCustId().toString());
			item.setContrNo(term.getLoanAcctNo());
			item.setBillNo(term.getBillNo());
			item.setTermNo(term.getTermNo().toString());
			item.setPmtDueDate(term.getPmtDueDate());
			item.setSchdPrin(term.getSchdPrin());
			item.setSchdInt(term.getSchdInt());
			item.setSchdServFee(term.getSchdTermServFee());
			item.setSchdAmt(term.getSchdAmt());
			item.setCtdPrin(term.getCtdPrin());
			item.setCtdInt(term.getCtdInt());
			item.setCtdPen(term.getCtdPen());
			item.setCtdMulctFee(term.getCtdMulctFee());
			item.setCtdLateFee(term.getCtdLateFee());
			item.setCtdTxnFee(term.getCtdTxnFee());
			item.setCtdServFee(term.getCtdTermServFee());
			item.setPaidPrin(term.getPaidPrin());
			item.setPaidInt(term.getPaidInt());
			item.setPaidPen(term.getPaidPen());
			item.setPaidMulctFee(term.getPaidMulctFee());
			item.setPaidLateFee(term.getPaidLateFee());
			item.setPaidTxnFee(term.getPaidTxnFee());
			item.setPaidServFee(term.getPaidTermServFee());
			item.setPaidAmt(term.getPaidAmt());
			item.setWavInt(term.getWavInt());
			item.setWavPen(term.getWavPen());
			item.setWavMulctFee(term.getWavMulctFee());
			item.setWavLateFee(term.getWavLateFee());
			item.setWavTxnFee(term.getWavTxnFee());
			item.setWavAmt(term.getWavAmt());
			item.setTotInt(term.getTotInt());
			item.setTotPen(term.getTotPen());
			item.setTotMulctFee(term.getTotMulctFee());
			item.setTotLateFee(term.getTotLateFee());
			item.setTotTxnFee(term.getTotTxnFee());
			item.setCurrBal(termManager.getTermBalWithAcru(term, info.getBatchDate()));
			item.setTermStatus(term.getTermStatus().toString());
			item.setAgeCd(term.getAgeCd());
			item.setPaidOutDate(term.getPaidOutDate());

			termItemList.add(item);
		}

		info.setLoanTermItemList(termItemList);

		return info;
	}

}
