package cn.sunline.cls.own.service.tfm.recalcstmt;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.base.facility.util.KcDateUtils;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repay.proto.CustRepayStmtReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMRecalcStmtReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMRecalcStmtResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.LoanType;
import cn.sunline.common.constant.DateTimePatternConstant;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Author: Qin Ling
 * @Description:  数据加载及业务校验
 * @Date:Create：in 2020/4/20 11:23
 */
public class TFMRecalcStmtLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFMRecalcStmtReq, TFMRecalcStmtResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoadService loadService;

    @Autowired
    private ParamManager paramService;

    @Autowired
    private OrderInquirer orderInquirer;
    @Override
    public ExecuteStatus process(ClsTxnContext<TFMRecalcStmtReq, TFMRecalcStmtResp> context) {
        LoanInfo loanInfo = context.getLoanInfo();
        TFMRecalcStmtReq req = context.getReqInfo();
        //合同号
        String contrNo = req.getContrNo();
        //账期
        String stmtNo = req.getStmtNo();
        //产品代码
        String productCd = req.getProductCd();
        //子产品代码
        String productSubCd = req.getProductSubCd();
        //加载账单信息,并判断时间是否满足
        ClsStmt clsStmt = loadService.retrieveClsStmt(loanInfo, contrNo, stmtNo);
        //到期还款日
        Date pmtDueDate = clsStmt.getPmtDueDate();
        //获取当前日期
        Date processDate = context.getProcessDate();
        if(DateUtils.compareDate(processDate,pmtDueDate)){
            logger.error("交易流水号为[{}]的分期时间[{}]在还款日[{}]之后，不允许账单分期",
                    req.getExTxnSeq(), KcDateUtils.safeFormat(processDate, DateTimePatternConstant.DATETIME24_BACKSLASH),
                    KcDateUtils.safeFormat(pmtDueDate, DateTimePatternConstant.DATETIME24_BACKSLASH));
            RespCode.E_010.exception("分期时间在还款日之后，不允许账单分期");
            return ExecuteStatus.STOP;
        }

        //加载产品信息并校验是否为重分期产品
        paramService.loadProdParam(productCd, productSubCd,loanInfo);
        ProductSub productSub = loanInfo.getProductSub();
        //是否属于重分期产品后面加产品属性
//        LoanType loanType = product.loanType;
       /* if (LoanType.S != loanType){
            RespCode.E_010.exception("该产品不是重分期产品，不允许账单分期");
        }*/

        //加载合同下的借据,并判断是否有逾期
        List<ClsLoan> clsLoans = loadService.retrieveClsLoanByContrNo(contrNo);
        for (ClsLoan clsLoan: clsLoans) {
            if(clsLoan.getLoanStatus().isOverDue()){
                logger.error("借据号为[{}]存在逾期，不允许账单分期",clsLoan.getBillNo());
                RespCode.E_010.exception("历史账单或当前账单中存在逾期，不允许账单分期");
            }
        }


        //加载可以账期重分期的期供，并返回
        List<ClsTerm> clsTerms = loadService.retrieveStmtTerm(loanInfo, contrNo, stmtNo);
        if (clsTerms.size() == 0){
            RespCode.E_010.exception("当前没有可重分期的账单");
        }
        //累加待分期期供的金额是否满足账单分期的上下限
        BigDecimal recalcAmt = BigDecimal.ZERO;
        for (ClsTerm clsTerm:clsTerms) {
            recalcAmt.add(clsTerm.getSchdAmt());
        }
        //产品上限
       Integer cycleIntervalMax = productSub.cycleIntervalMax;
        //产品下限
       Integer cycleIntervalMin = productSub.cycleIntervalMin;
       BigDecimal bigCycleIntervalMax = new BigDecimal(cycleIntervalMax);
       BigDecimal bigCycleIntervalMin = new BigDecimal(cycleIntervalMin);
       if(recalcAmt.compareTo(bigCycleIntervalMax) > 0 || recalcAmt.compareTo(bigCycleIntervalMin) < 0){
           RespCode.E_010.exception("累加待分期期供的金额不满足账单分期的上下限，不可进行账单重分期");
        }
        return ExecuteStatus.CONTINUE;
    }
}
