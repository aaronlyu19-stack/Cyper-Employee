package cn.sunline.cls.own.service.tfb.txnadj;

import java.util.List;
import java.util.Objects;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.own.service.api.tfb.proto.TxnAdj;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnAdjReg;
import cn.sunline.cls.infrastructure.shared.model.QClsTxnAdjReg;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

import com.querydsl.jpa.impl.JPAQueryFactory;

/**
 * 调账 幂等校验
 *
 * @author gongyuchen
 */
public class TFBTxnAdjRegIdeFilter extends AbstractProcessFilter<ClsTxnContext<TFBTxnAdjRegReq, TFBTxnAdjRegResp>> {

	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private LoadService loadService;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	QClsTxnAdjReg qClsTxnAdjReg = QClsTxnAdjReg.clsTxnAdjReg;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFBTxnAdjRegReq, TFBTxnAdjRegResp> context) {
		TFBTxnAdjRegReq req = context.getReqInfo();
		TFBTxnAdjRegResp resp = context.getRespInfo();
		//调账结构体为空时直接返回为调账成功；兼容会产生无变化的无用台账信息
		List<TxnAdj> txnAdjList = req.getTxnAdjList();
		if(!Objects.isNull(txnAdjList) && txnAdjList.size() == 0){
			resp.setStatus("S");
			resp.setRespDesc(RespCode.S_000.getDesc()+"[调账结构体为空]");
			logger.warn("调账流水[{}]的调账结构体为空，直接返回调账成功",req.getExTxnSeq());
			return ExecuteStatus.STOP;
		}

		logger.debug("调账幂等开始……");
		List<ClsTxnAdjReg> clsTxnAdjRegList= new JPAQueryFactory(em).selectFrom(qClsTxnAdjReg).
				where(qClsTxnAdjReg.txnAdjId.eq(req.getExTxnSeq())).fetch();
		if(clsTxnAdjRegList !=null && clsTxnAdjRegList.size()>0){
			logger.warn("调账幂等，借据号[{}]外部流水号为[{}]，不执行调账 ", req.getBillNo(), req.getExTxnSeq());
//			context.getRespInfo().setRespDesc("调账幂等");
			resp.setRespCode(RespCode.S_000.name());
			resp.setStatus("S");
			resp.setRespDesc(RespCode.S_000.getDesc()+"[幂等交易]");
			return ExecuteStatus.STOP;
		}
		
		logger.debug("调账幂等结束……");
		
		return ExecuteStatus.CONTINUE;
	}
	
}
