package cn.sunline.cls.own.batch.daily.s1000;

import static cn.sunline.common.constant.Constants.ORG;

import java.util.Date;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnAdjReg;
import cn.sunline.cls.param.enums.TxnAdjStatus;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.exchange.cls.TxnAdjItem;

/**
 * 加载批量调账文件
 * 
 * @author yuyang
 */
public class P1001LoadTxnAdj implements ItemProcessor<LineItem<TxnAdjItem>, ClsTxnAdjReg> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	
	@Override
	public ClsTxnAdjReg process(LineItem<TxnAdjItem> line) throws Exception {
		logger.debug("加载批量调账文件");
		TxnAdjItem item = line.getLineObject();
		
		try{
			ClsTxnAdjReg adjReg = new ClsTxnAdjReg();
			
			adjReg.setOrg(ORG);
			adjReg.setTxnAdjId(null);
			adjReg.setBillNo(item.billNo);
			adjReg.setTermNo(item.termNo);
			TxnCode txnCode = TxnCode.valueOf(item.txnCode);
			adjReg.setTxnCode(txnCode);
			adjReg.setTxnDesc(txnCode.getDesc());
			adjReg.setTxnAmt(item.txnAmt);
			adjReg.setTxnAdjStatus(TxnAdjStatus.S);
			adjReg.setApplyUserId("");
			adjReg.setApplyUserName("");
			adjReg.setApplyTime(new Date());
			adjReg.setApplyMemo("批量调账");
			adjReg.setIsNeedAudit(Indicator.N);
			adjReg.setAuditUserId(null);
			adjReg.setAuditUserName(null);
			adjReg.setAuditTime(null);
			adjReg.setAuditResult(null);
			adjReg.setAuditMemo(null);
			
			em.persist(em);
			
			return adjReg;
		}catch (Exception e) {
			logger.error("加载批量调账文件异常, 文件第{}行, 借据号{}", line.getLineNumber(), line.getLineObject().billNo);
			throw e;
		}
	}
}
