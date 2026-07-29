package cn.sunline.cls.base.service.tfb.ppsyn;

import cn.sunline.cls.base.facility.arch.ClsTermArchContext;
import cn.sunline.common.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.ContractManager;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 支付结果同步 数据加载校验
 *
 * @author liruilin
 */
public class TFBPPSynLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<PushReq, PushResp>> {
    @Autowired
    private ParamManager paramService;
    @Autowired
    private LoadService loadService;
    @Autowired
	private ContractManager contractManager;
    @Autowired
    private ClsTermArchContext clsTermArchContext;


    @Override
    public ExecuteStatus process(ClsTxnContext<PushReq, PushResp> context) {
        PushReq req = context.getReqInfo();
        LoanInfo info = context.getLoanInfo();
        //重新加载order
        ClsOrder order = loadService.loadOrder(context, info.getOrder().getOrderId());
        if (req.getTransAmt() == null) {
            req.setTransAmt(order.getOrderAmt());
        }
        if (order.getOrderType().isRepay()) {
            // 加载借据
            ClsLoan loan = loadService.retrieveLoan(context, order.getBillNo());
            if (loan == null) {
                RespCode.E_001.exception("借据不存在[" + order.getBillNo() + "]");
            }
            clsTermArchContext.checkLoanArch(loan);
            // 加载产品参数
            paramService.loadProduct(loan.getProductCd(), info);
            paramService.loadProductGroup(loan.getProductGroupCd(), info);
            paramService.loadProductSub(loan.getProductSubCd(), info);
        } else {
            ClsLoanReg loanReg = loadService.loadLoanRegByExBizOrderId(context, order.getExtBizOrderId());
            if (loanReg == null) {
                RespCode.E_001.exception("借据登记表不存在[" + order.getBillNo() + "]");
            }
            
            ClsLoanDef loanDef = loadService.loadLoanDefByLoanRegId(context, loanReg.getLoanRegId());
            if (loanDef == null) {
                RespCode.E_001.exception("借据定义表不存在[" + order.getBillNo() + "]");
            }
            
            ClsLoanAcct contract = contractManager.findContrByContrNo(loanReg.getLoanAcctNo());
    		context.getLoanInfo().setContr(contract);
            // 加载产品参数
            paramService.loadProduct(loanReg.getProductCd(), info);
            paramService.loadProductGroup(loanReg.getProductGroupCd(), info);
            paramService.loadProductSub(loanReg.getProductSubCd(), info);
            //赋值营销金额
            if(req.getMarketingAmt() != null){
                info.setInstantDiscountUse(req.getMarketingAmt().intValue());
            }

        }

        return ExecuteStatus.CONTINUE;
    }
}
