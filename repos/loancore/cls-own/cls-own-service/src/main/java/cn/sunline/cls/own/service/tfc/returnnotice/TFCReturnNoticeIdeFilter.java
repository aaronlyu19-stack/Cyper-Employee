package cn.sunline.cls.own.service.tfc.returnnotice;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.common.enums.Indicator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsReturnFlow;
import cn.sunline.cls.infrastructure.shared.model.QClsReturnFlow;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.TFCReturnNoticeReq;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.TFCReturnNoticeResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.enums.SuccessType;

/**
 * 退货通知 幂等处理
 * @author LHG
 *
 */
public class TFCReturnNoticeIdeFilter extends AbstractProcessFilter<ClsTxnContext<TFCReturnNoticeReq, TFCReturnNoticeResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private LoanInquirer loanInquirer;

	@Autowired
	private OrderManager orderManager;
	@Override
	public ExecuteStatus process(ClsTxnContext<TFCReturnNoticeReq, TFCReturnNoticeResp> context) {
		TFCReturnNoticeReq req = context.getReqInfo();
		TFCReturnNoticeResp resp = context.getRespInfo();

		//查询借据号判断是否存在借据信息
		ClsLoan loan =  loanInquirer.findLoanByBillNo(req.getBillNo());
		if(loan == null){
			RespCode.E_999.exception("该借据号:"+req.getBillNo()+"无对应借据信息");
		}
		context.getLoanInfo().setLoan(loan);
		// 查询退货交易流水号是否已经存在
		QClsReturnFlow qClsReturnFlow = QClsReturnFlow.clsReturnFlow;
		List<ClsReturnFlow> refunds = new JPAQueryFactory(em).selectFrom(qClsReturnFlow).where(qClsReturnFlow.refundSerNo.eq(req.getRefundSerNo())).fetch();
		if(!CollectionUtils.isEmpty(refunds)){
			logger.warn("交易流水号:{}重复",req.getRefundSerNo());
//			RespCode.E_001.exception("交易流水号重复");
			resp.setBillNo(req.getBillNo());
			resp.setContrNo(loan.getLoanAcctNo());
			resp.setRespCode(RespCode.S_000.name());
			resp.setRespDesc(RespCode.S_000.getDesc()+"[幂等交易]");
			resp.setSuccessInd(SuccessType.Y.name());
			return ExecuteStatus.STOP;
		}
		
		return ExecuteStatus.CONTINUE;
	}

}

