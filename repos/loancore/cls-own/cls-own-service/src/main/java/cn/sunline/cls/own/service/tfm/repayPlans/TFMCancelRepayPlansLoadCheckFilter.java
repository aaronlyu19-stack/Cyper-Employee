package cn.sunline.cls.own.service.tfm.repayPlans;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.arch.ClsTermArchContext;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.common.StringUtils;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCancelRepayPlansReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCancelRepayPlansResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.beans.factory.annotation.Autowired;

/** 
 * 还款解锁分期数据校验
 * 
 * @author tanghaitao
 */
public class TFMCancelRepayPlansLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFMCancelRepayPlansReq,TFMCancelRepayPlansResp>>{
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private LoadService loadService;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private ClsTermArchContext clsTermArchContext;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFMCancelRepayPlansReq,TFMCancelRepayPlansResp> context) {
		TFMCancelRepayPlansReq req = context.getReqInfo();
		TFMCancelRepayPlansResp resp = context.getRespInfo();
		logger.debug("校验订单表是否存在该还款流水号的数据：{}",req.getOrigExtBizOrderId());
		String origExtBizOrderId = req.getOrigExtBizOrderId();
		//根据还款流水号查订单表
		QClsOrder qOrder = QClsOrder.clsOrder;
		if(Objects.isNull(origExtBizOrderId) || "".equals(origExtBizOrderId)){
			RespCode.E_999.exception("还款流水号不能为空");
		}
		List<ClsOrder> clsOrders = loadService.retrieveOrderByOrigOrderId(context,origExtBizOrderId, true);

		if(CollectionUtils.isNotEmpty(clsOrders) && clsOrders.get(0).getOrderStatus() == OrderStatus.S){
			logger.info("重复解锁，还款流水号：{}",origExtBizOrderId);
			resp.setRespCode(RespCode.S_000.name());
			resp.setRespDesc(RespCode.S_000.getDesc() +"[幂等交易]");
			return ExecuteStatus.STOP;
		}

		clsOrders = new JPAQueryFactory(em).selectFrom(qOrder)
				.where(qOrder.origOrderId.eq(origExtBizOrderId),qOrder.orderStatus.eq(OrderStatus.J)).fetch();

		if(clsOrders.isEmpty()){
			logger.info("不存在该还款流水的订单表数据：{}",origExtBizOrderId);
			resp.setRespCode(RespCode.E_042.name());
			resp.setRespDesc(RespCode.E_042.getDesc());
			return ExecuteStatus.STOP;
		}
		context.setOrderList(clsOrders);

		// 增加订单归档校验
		List<String> billNos = clsOrders.stream().map(ClsOrder::getBillNo).distinct().collect(Collectors.toList());
		List<ClsLoan> loanByBillNos = loanInquirer.findLoanByBillNos(billNos);
		clsTermArchContext.checkLoanArch(loanByBillNos);
		return ExecuteStatus.CONTINUE;
	}
}