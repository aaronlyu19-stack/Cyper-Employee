package cn.sunline.cls.own.service.tfc.withdrawvoid;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.arch.ClsTermArchContext;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import cn.sunline.common.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.service.api.tfc.withdrawvoid.proto.BillNoList;
import cn.sunline.cls.own.service.api.tfc.withdrawvoid.proto.TFCWithdrawVoidReq;
import cn.sunline.cls.own.service.api.tfc.withdrawvoid.proto.TFCWithdrawVoidResp;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.enums.SuccessType;
/**
 * 退汇幂等交易处理
 * @author LHG
 *
 */
public class TFCWithdrawVoidIdeFilter extends AbstractProcessFilter<ClsTxnContext<TFCWithdrawVoidReq, TFCWithdrawVoidResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());
    @PersistenceContext(unitName = "default")
	private EntityManager em;

    @Autowired
	private LoanInquirer loanInquirer;
    
    @Autowired
	private ParamManager paramService;
    
    @Autowired
    private SystemStatusService systemStatusService;

    @Autowired
    private OrderManager orderManager;
    @Autowired
    private ClsTermArchContext clsTermArchContext;
    @Autowired
    private NegotiateInquirer negotiateInquirer;

    @Override
    public ExecuteStatus process(ClsTxnContext<TFCWithdrawVoidReq, TFCWithdrawVoidResp> context) {
        TFCWithdrawVoidReq req = context.getReqInfo();
        TFCWithdrawVoidResp resp = context.getRespInfo();
        List<BillNoList> billNoListreq = req.getBillNoList();
        LoanInfo info = context.getLoanInfo();

        List<ClsLoan> loans = new ArrayList<>();
        Map<String, String> paramMap = new HashMap<>();
        List<String> billNoList = new ArrayList<>();
        for (BillNoList list : billNoListreq) {
        	list.setSuccessInd(SuccessType.Y.name());
        	ClsLoan loan = loanInquirer.findLoanByBillNo(list.getBillNo());
			if(Objects.isNull(loan)){
				RespCode.E_001.exception(list.getBillNo()+"借据信息不存在");
			}
			if (loan.getLoanStatus().equals(LoanStatus.R)) {
				logger.warn("借据{}已做过退汇,直接跳过", list.getBillNo());
				continue;
			}
			if (loan.getLoanStatus().equals(LoanStatus.S)) {
				list.setSuccessInd(SuccessType.N.name());
				logger.warn("借据{}已结清,如需退汇请先做还款撤销处理", list.getBillNo());
				continue;
			}
			if (loan.getPaidAmt() != null && KcNumberUtils.gtZero(loan.getPaidAmt())) {
				list.setSuccessInd(SuccessType.N.name());
				logger.warn("借据{}存在还款数据,如需退汇请先做还款撤销处理", list.getBillNo());
				continue;
			}
			clsTermArchContext.checkLoanArch(loan);
            // 增加协商还款校验
            negotiateInquirer.checkOrderNegotiateFlow(loan.getBillNo());
			
			paramService.loadProduct(loan.getProductCd(),info);
 			paramService.loadProductSub(loan.getProductSubCd(), info);
 			paramMap.put(loan.getBillNo(), list.getExTxnSeq());
			loans.add(loan);
            billNoList.add(list.getBillNo());
        }

        //查询是否有还款的在途订单
        orderManager.journeyOrderRepay(billNoList);

        info.setClsLoanList(loans);
        info.setParamMap(paramMap);
        info.setProcessDate(systemStatusService.getSystemStatus().getBizDate());
        info.setBatch(false);
        
        List<BillNoList> billNoLists = new ArrayList<>();
        billNoLists.addAll(billNoListreq);
        resp.setBillNoList(billNoLists);
        context.setRespInfo(resp);
        
        return ExecuteStatus.CONTINUE;
    }
}
