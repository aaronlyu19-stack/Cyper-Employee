package cn.sunline.cls.own.batch.export.s1000;

import java.util.ArrayList;
import java.util.List;

import org.springframework.batch.item.ItemProcessor;

import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.own.batch.export.s1000.items.LoanTxnExpItem;

/**
 * 催收卸数文件 - 交易流水
 * @author chenpengyu 13526652680
 * 2017年6月8日 下午5:35:30
 */
public class P1004MakeTxnFile implements ItemProcessor<I1000OverDueInfo, I1000OverDueInfo> {
	
	@Override
	public I1000OverDueInfo process(I1000OverDueInfo line) throws Exception {
		I1000OverDueInfo info = line;
		
		List<ClsTxn> txnList = info.getTxnList();
		
		if(txnList != null && txnList.size() > 0) {
			
			List<LoanTxnExpItem> txnItemList = new ArrayList<LoanTxnExpItem>();
			
			for (ClsTxn txn : txnList) {
				
				LoanTxnExpItem item = new LoanTxnExpItem();
				
				item.setTxnSeq(txn.getTxnSeq().toString());
				item.setCustId(txn.getCustId().toString());
				item.setContrNo(txn.getLoanAcctNo());
				item.setBillNo(txn.getBillNo());
//				item.setTermNo(txn.getTermNo().toString());
				item.setTxnCode(txn.getTxnCode().toString());
				item.setTxnStmtDesc(txn.getTxnStmtDesc());
				item.setDbCrInd(txn.getDbCrInd().toString());
				item.setTxnAmt(txn.getTxnAmt());
				item.setTxnDate(txn.getTxnDate());
				item.setPostAmt(txn.getPostAmt());
				item.setPostDate(txn.getPostDate());
				
				txnItemList.add(item);
				
			}
			
			info.setLoanTxnItemList(txnItemList);
		}
		
		return info;
	}

}
