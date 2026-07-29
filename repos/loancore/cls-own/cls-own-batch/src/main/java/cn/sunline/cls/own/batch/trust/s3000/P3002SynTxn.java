package cn.sunline.cls.own.batch.trust.s3000;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.own.batch.trust.s3000.proto.SynTxnItem;


/**
 * 装载交易流水文件
 *
 * @author yuyang
 */
public class P3002SynTxn implements ItemProcessor<LineItem<ClsTxn>, List<SynTxnItem>> {
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@Value("#{env['OrgCode']}")
	private String OrgCode;

	@Override
	public List<SynTxnItem> process(LineItem<ClsTxn> line) {
		ClsTxn clsTxn = line.getLineObject();
		logger.debug("装载交易流水文件");
		List<SynTxnItem> list = new ArrayList<>();
		try {
			SynTxnItem item = new SynTxnItem();
			item.exSysTem = "Tr" + OrgCode;//对方机构号
			item.exTxnSeq = clsTxn.getTxnSeq().toString();
			item.exBillNo = clsTxn.getBillNo();
//			item.termNo = clsTxn.getTermNo();
			item.txnCode = clsTxn.getTxnCode();
			item.txnStmtDesc = clsTxn.getTxnStmtDesc();
			item.txnAmt = clsTxn.getPostAmt();
			item.txnTime = clsTxn.getTxnDate();
			list.add(item);
		} catch (Exception e) {
			logger.error("装载交易流水文件作业异常,借据号{}", clsTxn.getBillNo());
			throw e;
		}
		return list;
	}
}	



