package cn.sunline.cls.own.service.tfb.refundNotice;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsRefundFlow;
import cn.sunline.cls.infrastructure.shared.model.QClsRefundFlow;
import cn.sunline.cls.own.service.api.tfb.proto.TFBRefundNoticeReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBRefundNoticeResp;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 退款通知结果 校验
 * 
 * @author LHG
 *
 */
public class TFBRefundNoticeLoadCheckFilter
		extends AbstractProcessFilter<ClsTxnContext<TFBRefundNoticeReq, TFBRefundNoticeResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private LoanInquirer loanInquirer;

	@Autowired
	private OrderManager orderManager;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFBRefundNoticeReq, TFBRefundNoticeResp> context) {
		logger.info("退款通知结果校验退款流水号开始执行,refundSerNo:[{}]", context.getReqInfo().getRefundSerNo());
		TFBRefundNoticeReq req = context.getReqInfo();
		TFBRefundNoticeResp resp = context.getRespInfo();
		// 查询借据号判断是否存在
		ClsLoan loan = loanInquirer.findLoanByBillNo(req.getBillNo());
		List<String> billNoList = new ArrayList<>();
		billNoList.add(req.getBillNo());
		QClsRefundFlow qClsRefundFlow = QClsRefundFlow.clsRefundFlow;
		// 根据退款流水号查询退款流水是否存在
		List<ClsRefundFlow> refunds = new JPAQueryFactory(em).selectFrom(qClsRefundFlow)
				.where(qClsRefundFlow.refundSerNo.eq(req.getRefundSerNo())).fetch();
		if (!CollectionUtils.isEmpty(refunds)) {
//			throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "退款流水号已存在");
			resp.setSuccessInd(Indicator.Y);
			resp.setBillNo(req.getBillNo());
			resp.setRefundSerNo(req.getRefundSerNo());
			resp.setRespCode(RespCode.S_000.name());
			resp.setRespDesc(RespCode.S_000.getDesc()+"[幂等交易]");
			context.setRespInfo(resp);
			return ExecuteStatus.STOP;
		}
		//查询是否有还款的在途订单
//		orderManager.journeyOrderRepay(billNoList);//  20200722 退款交易去掉在途订单校验
		context.setClsLoan(loan);
		return ExecuteStatus.CONTINUE;
	}

}
