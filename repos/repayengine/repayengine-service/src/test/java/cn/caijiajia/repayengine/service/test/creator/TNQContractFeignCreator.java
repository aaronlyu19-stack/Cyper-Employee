package cn.caijiajia.repayengine.service.test.creator;

import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.feignclient.constant.BnpTypeEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.repayengine.service.test.utils.DataStoreUtil;
import cn.caijiajia.standingbook.common.utils.CollectUtils;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.model.tnq.*;
import org.apache.commons.compress.utils.Lists;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/3/16 15:27
 **/
public class TNQContractFeignCreator {
    public static TNQContractRespFeign creator(TNQContractReqFeign tnqContractReqFeign) {
        TNQContractRespFeign tnqContractRespFeign = new TNQContractRespFeign();

        //所有的订单都Mock在同一个合同下面
        List<ContractInfoFeign> contrList = Lists.newArrayList();
        ContractInfoFeign contractInfoFeign = new ContractInfoFeign();

        contractInfoFeign.setUid(tnqContractReqFeign.getUid());
        contractInfoFeign.setContrNo("contractNo_xxx_xxx_xxx");
        List<LoanInfoItemFeign> loanList = Lists.newArrayList();


        tnqContractReqFeign.getBillNos().forEach(billNo -> {
            LoanInfoItemFeign loanInfoItemFeign = new LoanInfoItemFeign();
            List<LoanTermItemFeign> loanTermItemFeignList = Lists.newArrayList();
            OrdersInfo ordersInfo = DataStoreUtil.getOrdersInfoByStageOrderNo(billNo);

            loanInfoItemFeign.setBillNo(billNo);
            loanInfoItemFeign.setBank(ordersInfo.getBank());
            loanInfoItemFeign.setAssetId(ordersInfo.getAssetId());
            loanInfoItemFeign.setRiskIntRate(new BigDecimal("0.2399"));
            loanInfoItemFeign.setLoanStatus(LoanStatus.N);
            loanInfoItemFeign.setBusinessType(CollectUtils.isEmpty(tnqContractReqFeign.getBusinessTypes()) ? BusinessTypeEnum.BALANCE_TRANSFER.name() : tnqContractReqFeign.getBusinessTypes().get(0));
            loanInfoItemFeign.setInterestAprRate(ordersInfo.getCapitalIRR());
            loanInfoItemFeign.setInterestRate(ordersInfo.getCapitalIRR());
            loanInfoItemFeign.setInterestRatePeriod(RatePeriod.Y);
            loanInfoItemFeign.setLoanTerm(ordersInfo.getStage());
            ordersInfo.getPlanInfoList().forEach(planInfo -> {
                LoanTermItemFeign loanTermItemFeign = convert2LoanTermItemFeignFromPlanInfo(loanInfoItemFeign, ordersInfo, planInfo);
                loanTermItemFeignList.add(loanTermItemFeign);
            });
            loanInfoItemFeign.setTermList(loanTermItemFeignList);
            loanList.add(loanInfoItemFeign);
        });
        contractInfoFeign.setLoanList(loanList);
        contrList.add(contractInfoFeign);
        tnqContractRespFeign.setContrList(contrList);
        tnqContractRespFeign.setLoanCount(tnqContractRespFeign.getContrList().stream().map(ContractInfoFeign::getLoanList).flatMap(Collection::stream).count());
        tnqContractRespFeign.setRespCode("S_000");
        tnqContractRespFeign.setRespDesc("Mock 成功");
        return tnqContractRespFeign;
    }

    private static LoanTermItemFeign convert2LoanTermItemFeignFromPlanInfo(LoanInfoItemFeign loanInfoItemFeign, OrdersInfo ordersInfo, OrdersInfo.PlanInfo planInfo) {
        loanInfoItemFeign.setWithdrawDate(ordersInfo.getFirstInterestDate());
        LoanTermItemFeign loanTermItemFeign = new LoanTermItemFeign();
        loanTermItemFeign.setStmtNo("202104");
        loanTermItemFeign.setTermId(planInfo.getStagePlanNo());
        loanTermItemFeign.setTermNo(String.valueOf(planInfo.getStageNo()));
        loanTermItemFeign.setExceedStatus(planInfo.getExceedStatus());
        loanTermItemFeign.setPmtDueDate(planInfo.getRepaymentDate());
        loanTermItemFeign.setPaidOutDate(planInfo.getRepaidAt());
        loanTermItemFeign.setTermStatus(TermStatus.O);

        loanTermItemFeign.setHandleTagType(planInfo.getHandleTagType());
        loanTermItemFeign.setHandleTagTime(planInfo.getHandleTagTime());
        loanTermItemFeign.setHandleTagContent(planInfo.getHandleTagContent());

        loanTermItemFeign.setProcessTagType(planInfo.getProcessTagType());
        loanTermItemFeign.setProcessTagTime(planInfo.getProcessTagTime());
        loanTermItemFeign.setProcessTagContent(planInfo.getProcessTagContent());

        List<LoanBnpItemFeign> loanBnpItemFeignList = Lists.newArrayList();
        for (BnpTypeEnum bnpTypeEnum : BnpTypeEnum.values()) {//原始金额
            loanBnpItemFeignList.add(convert2LoanBnpItemFeign(planInfo, bnpTypeEnum));
        }
        loanTermItemFeign.setBnpList(loanBnpItemFeignList);

        return loanTermItemFeign;
    }

    private static LoanBnpItemFeign convert2LoanBnpItemFeign(OrdersInfo.PlanInfo planInfo, BnpTypeEnum bnpTypeEnum) {
        LoanBnpItemFeign loanBnpItemFeign = new LoanBnpItemFeign();
        switch (bnpTypeEnum) {
            case PRINCIPAL:
                loanBnpItemFeign.setBnpName(BnpTypeEnum.PRINCIPAL.getBnpName());
                loanBnpItemFeign.setBnpType(BnpTypeEnum.PRINCIPAL.getBnpType());
                loanBnpItemFeign.setPaidAmt(planInfo.getPaidPrincipal());
                loanBnpItemFeign.setUnpaidAmt(planInfo.getLeftPrincipal());
                loanBnpItemFeign.setSchdAmt(planInfo.getPrincipal());
                loanBnpItemFeign.setSchdTotAmt(planInfo.getPrincipal());
                break;
            case INTEREST:
                loanBnpItemFeign.setBnpName(BnpTypeEnum.TXN_FEE.getBnpName());
                loanBnpItemFeign.setBnpType(BnpTypeEnum.TXN_FEE.getBnpType());
                loanBnpItemFeign.setPaidAmt(planInfo.getPaidFee());
                loanBnpItemFeign.setUnpaidAmt(planInfo.getLeftFee());
                loanBnpItemFeign.setSchdAmt(planInfo.getFee());
                loanBnpItemFeign.setSchdTotAmt(planInfo.getFee());
                break;
            case PENALTY:
                loanBnpItemFeign.setBnpName(BnpTypeEnum.PENALTY.getBnpName());
                loanBnpItemFeign.setBnpType(BnpTypeEnum.PENALTY.getBnpType());
                loanBnpItemFeign.setPaidAmt(planInfo.getPaidInterest());
                loanBnpItemFeign.setUnpaidAmt(planInfo.getLeftInterest());
                loanBnpItemFeign.setSchdAmt(planInfo.getPrincipal());
                loanBnpItemFeign.setSchdTotAmt(planInfo.getPrincipal());
                break;
            case LATE_FEE:
                loanBnpItemFeign.setBnpName(BnpTypeEnum.LATE_FEE.getBnpName());
                loanBnpItemFeign.setBnpType(BnpTypeEnum.LATE_FEE.getBnpType());
                loanBnpItemFeign.setPaidAmt(planInfo.getPaidLateFee());
                loanBnpItemFeign.setUnpaidAmt(planInfo.getLeftLateFee());
                loanBnpItemFeign.setSchdAmt(planInfo.getLateFee());
                loanBnpItemFeign.setSchdTotAmt(planInfo.getLateFee());
                break;
            case GUARANTEE_FEE:
                loanBnpItemFeign.setBnpName(BnpTypeEnum.GUARANTEE_FEE.getBnpName());
                loanBnpItemFeign.setBnpType(BnpTypeEnum.GUARANTEE_FEE.getBnpType());
                loanBnpItemFeign.setPaidAmt(planInfo.getPaidWarrantyFee());
                loanBnpItemFeign.setUnpaidAmt(planInfo.getLeftWarrantyFee());
                loanBnpItemFeign.setSchdAmt(planInfo.getWarrantyFee());
                loanBnpItemFeign.setSchdTotAmt(planInfo.getWarrantyFee());
                break;
            case COMPOUND:
                loanBnpItemFeign.setBnpName(BnpTypeEnum.COMPOUND.getBnpName());
                loanBnpItemFeign.setBnpType(BnpTypeEnum.COMPOUND.getBnpType());
                loanBnpItemFeign.setPaidAmt(planInfo.getCompoundInterest());
                loanBnpItemFeign.setUnpaidAmt(planInfo.getLeftCompoundInterest());
                loanBnpItemFeign.setSchdAmt(planInfo.getCompoundInterest());
                loanBnpItemFeign.setSchdTotAmt(planInfo.getCompoundInterest());
                break;
            case ADV_SETTLE_FEE:
                loanBnpItemFeign.setBnpName(BnpTypeEnum.ADV_SETTLE_FEE.getBnpName());
                loanBnpItemFeign.setBnpType(BnpTypeEnum.ADV_SETTLE_FEE.getBnpType());
                loanBnpItemFeign.setPaidAmt(planInfo.getPaidPrepaymentFee());
                loanBnpItemFeign.setUnpaidAmt(planInfo.getLeftPrepaymentFee());
                loanBnpItemFeign.setSchdAmt(planInfo.getPrepaymentFee());
                loanBnpItemFeign.setSchdTotAmt(planInfo.getPrepaymentFee());
                break;
            default:
                loanBnpItemFeign.setBnpName(bnpTypeEnum.getBnpName());
                loanBnpItemFeign.setBnpType(bnpTypeEnum.getBnpType());
                loanBnpItemFeign.setPaidAmt(0);
                loanBnpItemFeign.setUnpaidAmt(0);
                loanBnpItemFeign.setSchdAmt(0);
                loanBnpItemFeign.setSchdTotAmt(0);
                break;
        }
        return loanBnpItemFeign;
    }
}
