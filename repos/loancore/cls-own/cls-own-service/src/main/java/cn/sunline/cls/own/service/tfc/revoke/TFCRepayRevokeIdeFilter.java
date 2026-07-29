package cn.sunline.cls.own.service.tfc.revoke;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import cn.sunline.cls.base.facility.arch.ClsTermArchContext;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import cn.sunline.cls.base.facility.trial.IncomeNegotiatePlanRevokeTrial;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsNegotiateFlow;
import cn.sunline.cls.param.enums.NegotiateStatus;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.facility.trial.IncomeOrderRevokeTrial;
import cn.sunline.cls.base.facility.trial.IncomePlanRevokeTrial;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfc.revoke.proto.TFCRepayRevokeReq;
import cn.sunline.cls.own.service.api.tfc.revoke.proto.TFCRepayRevokeResp;
import cn.sunline.common.KC.json;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.RespCode;

public class TFCRepayRevokeIdeFilter extends AbstractProcessFilter<ClsTxnContext<TFCRepayRevokeReq, TFCRepayRevokeResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private OrderManager orderManager;

    @Autowired
    private OrderInquirer orderInquirer;

    @Autowired
    private LoadService loadService;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private ClsTermArchContext clsTermArchContext;
	@Autowired
	private NegotiateInquirer negotiateInquirer;

    @Override
    public ExecuteStatus process(ClsTxnContext<TFCRepayRevokeReq, TFCRepayRevokeResp> context) {
		TFCRepayRevokeReq req = context.getReqInfo();
		TFCRepayRevokeResp resp = context.getRespInfo();
		resp.setRevokeBizOrderId(req.getRevokeBizOrderId());

		List<String> billNoList = new ArrayList<>();
		//请求体中的termId
		List<String> termIdList = new ArrayList<String>();
		List<IncomeOrderRevokeTrial> incomeOrderRevokeTrialList = req.getIncomeOrderRevokeTrial();
		for (IncomeOrderRevokeTrial incomeOrderRevokeTrial:incomeOrderRevokeTrialList) {
			String billNo = incomeOrderRevokeTrial.getBillNo();
			billNoList.add(billNo);
			for(IncomePlanRevokeTrial incomePlanRevokeTrial :incomeOrderRevokeTrial.getIncomePlanRevokeTrial()){
				termIdList.add(incomePlanRevokeTrial.getTermId());
			}
		}

		//幂等处理
		Boolean aBoolean = loadService.retrieveOrdersByOrigAndBizOrderId(req.getExtBizOrderId(), req.getRevokeBizOrderId());
		if (aBoolean) {
			resp.setBillNoList(billNoList);
			resp.setSuccessInd("S");
			resp.setRespCode(RespCode.S_000.name());
			resp.setRespDesc(RespCode.S_000.getDesc()+"[幂等交易]");
			context.setRespInfo(resp);
			logger.info("撤销幂等，撤销流水号{},入账流水号{}，不执行撤销入账",req.getRevokeBizOrderId(),req.getExtBizOrderId());
			return ExecuteStatus.STOP;
		}
		//查询是否有还款的在途订单
		orderManager.journeyOrderRepay(billNoList);

		//已撤销的的termId
		List<String> revokeTermIdList = new ArrayList<String>();

		//查询是否有入账信息
		List<ClsOrder> orderList = orderInquirer.findOrderListByExOrderId(req.getExtBizOrderId());
		if (orderList == null || orderList.size()<1) {
			logger.warn("无此入账流水编号为[{}]", req.getExtBizOrderId());
			RespCode.E_001.exception("无此入账流水编号");
			return ExecuteStatus.STOP;
		}else{
			context.setClsOrderList(orderList);
			//同一个入账流水，同一借据同一期不能重复撤销，不同期可再次撤销
			//查询撤销订单
			List<ClsOrder> revokeList = orderInquirer.findOrderListByOridOrderIdAndOrderStatus(req.getExtBizOrderId(),OrderStatus.C);
			for(ClsOrder revokeOrder:revokeList){
				IncomeOrderRevokeTrial incomePlanRevokeTrial=json.reSerializerNoType(revokeOrder.getRepayInfo(), IncomeOrderRevokeTrial.class);
				for(IncomePlanRevokeTrial IncomePlanRevokeTrial:incomePlanRevokeTrial.getIncomePlanRevokeTrial()){
					revokeTermIdList.add(IncomePlanRevokeTrial.getTermId());
				}
				
			}
			for(String termId :termIdList ){
				if(revokeTermIdList.contains(termId)){
					RespCode.E_001.exception("同一个入账流水，同一借据同一期不能重复撤销:"+termId);
				};
				
			}
		}
		// 增加订单归档校验
		List<String> billNos = orderList.stream().map(ClsOrder::getBillNo).distinct().collect(Collectors.toList());
		List<ClsLoan> loanByBillNos = loanInquirer.findLoanByBillNos(billNos);
		clsTermArchContext.checkLoanArch(loanByBillNos);

		// 增加协商还款校验
		final Map<String, ClsNegotiateFlow> clsNegotiateFlowMap = negotiateInquirer.queryClsNegotiateFlowMap(billNoList,NegotiateStatus.S);
		if (clsNegotiateFlowMap != null && !clsNegotiateFlowMap.isEmpty()) {
			for (IncomeOrderRevokeTrial incomeOrderRevokeTrial:incomeOrderRevokeTrialList) {
				String billNo = incomeOrderRevokeTrial.getBillNo();
				final ClsNegotiateFlow clsNegotiateFlow = clsNegotiateFlowMap.get(billNo);
				final List<IncomeNegotiatePlanRevokeTrial> incomeNegotiatePlanRevokeTrial = incomeOrderRevokeTrial.getIncomeNegotiatePlanRevokeTrial();
				if (clsNegotiateFlow != null && CollectionUtils.isEmpty(incomeNegotiatePlanRevokeTrial)) {
					RespCode.E_001.exception("协商还款订单无协商还款冲销分期计划" + billNo);
				}
				if (clsNegotiateFlow == null && CollectionUtils.isNotEmpty(incomeNegotiatePlanRevokeTrial)) {
					RespCode.E_001.exception("非协商还款订单存在协商还款冲销分期计划" + billNo);
				}
			}
		}

		return ExecuteStatus.CONTINUE;
    }
}
