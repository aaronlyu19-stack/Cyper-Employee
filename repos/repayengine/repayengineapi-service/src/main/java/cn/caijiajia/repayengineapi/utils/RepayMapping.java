package cn.caijiajia.repayengineapi.utils;

import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.loancore.common.resp.JointRepayIncomeLoanDetail;
import cn.caijiajia.loancore.common.resp.SubRepayTrialLoan;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.payment.common.resp.MerchInfoResp;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.payment.common.resp.UserPayResultResp;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.api.msg.PlanIncomeInfo;
import cn.caijiajia.repayengine.common.api.req.DeductBillReq;
import cn.caijiajia.repayengine.common.api.req.RepayRecordReq;
import cn.caijiajia.repayengine.common.api.req.SynRepaySubmitReq;
import cn.caijiajia.repayengine.common.api.resp.RepayRecordResp;
import cn.caijiajia.repayengine.common.api.resp.RepayResultResp;
import cn.caijiajia.repayengine.common.api.resp.RepayTrialApiResp;
import cn.caijiajia.repayengine.common.api.vo.RepayRecordVo;
import cn.caijiajia.repayengineapi.bo.*;
import cn.caijiajia.repayengineapi.integration.bo.*;
import cn.caijiajia.repayengineapi.repository.dto.TRepayApply;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 还款对象映射
 *
 * @author: wuqingwu
 * @create: 2025/05/28 20:19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {ComponentsEnum.class, TermComponentType.class},
        uses = RepayMapping.class)
public interface RepayMapping {

    RepayMapping INSTANCE = Mappers.getMapper(RepayMapping.class);


    CardBo convertCardBo(CardVo cardVo);

    @Mapping(target = "deductResult",source = "userPayResultResp.transResultStatus")
    PaymentResultRespBo convertPaymentResultRespBo(UserPayResultResp userPayResultResp);

    @Mapping(target = "deductResult",source = "userPayResultResp.result")
    @Mapping(target = "shareInfo",expression = "java(refreshShare(userPayResultResp.getMerchInfoResp()))")
    PaymentResultRespBo convertPaymentResultRespBo(TransLogResp userPayResultResp);

    default PaymentResultRespBo.ShareInfo refreshShare(MerchInfoResp merchInfoResp){
        if(merchInfoResp == null){
            return null;
        }
        List<PaymentResultRespBo.SubShareInfo> subShareInfos = convertsubShareInfos(merchInfoResp.getShareMerchShareList());
        return PaymentResultRespBo.ShareInfo.builder().merchantSubject(merchInfoResp.getMerchantSubject()).subShareInfos(subShareInfos).build();
    }

    List<PaymentResultRespBo.SubShareInfo> convertsubShareInfos(List<MerchInfoResp.ShareMerchShare> shareMerchShareList);

    DeductQueryResult convertDeductQueryResult(PaymentResultRespBo paymentResultRespBo);

    List<RepayTrialApiResp.SubOrder> convertSubOrders(List<RepayTrialRespBo.SubOrderResult> subOrderResultList);

    @Mapping(target = "orderRepayAmount",source = "subOrderResult.repayAmount")
    RepayTrialApiResp.SubOrder convertSubOrder(RepayTrialRespBo.SubOrderResult subOrderResult);


    List<RepayTrialRespBo.SubOrderResult> convertSubOrderResultList(List<SubRepayTrialLoan>  subRepayTrialLoan);
    @Mapping(target = "subOrderNo",source = "subRepayTrialLoan.subBillNo")
    RepayTrialRespBo.SubOrderResult convertSubOrderResult(SubRepayTrialLoan  subRepayTrialLoan);

    List<RepayResultResp.DeductBillVo> convertDeductBills(List<DeductBill> deductBills);

    @Mapping(target = "dedcutChannel",expression = "java(deductBill.fetchExtInfo().getDeductChannel())")
    @Mapping(target = "channelSerial",expression = "java(deductBill.fetchExtInfo().getChannelSerial())")
    @Mapping(target = "message",expression = "java(deductBill.fetchExtInfo().getMessage())")
    RepayResultResp.DeductBillVo convertDeductBill(DeductBill deductBill);

    List<PlanIncomeInfo> convertPlanIncomes(List<IncomePlanDetail> incomePlanDetails);
    @Mapping(target = "planComponentDetailList",expression = "java(refreshPlanInfo(incomePlanDetails.getPlanComponentInfoList()))")
    PlanIncomeInfo convertPlanIncome(IncomePlanDetail incomePlanDetails);

    default List<PlanIncomeInfo.PlanComponentDetail> refreshPlanInfo(List<PlanComponentInfo> planComponentInfoList){
        return convertPlanIncomeInfos(planComponentInfoList);
    }

    List<PlanIncomeInfo.PlanComponentDetail> convertPlanIncomeInfos(List<PlanComponentInfo> planComponentInfoList);

    List<IncomeSubOrderDetail> convertSubOrderDetails(List<JointRepayIncomeLoanDetail> jointRepayIncomeLoanDetails);
    @Mapping(target = "subOrderNo",source = "jointRepayIncomeLoanDetail.subBillNo")
    IncomeSubOrderDetail convertSubOrderDetail(JointRepayIncomeLoanDetail jointRepayIncomeLoanDetail);

    @Mapping(target = "repayApplyNo",source = "req.bizSerial")
    @Mapping(target = "repayLockSerial",source = "req.bizSerial")
    RepayApply convertRepayApply(SynRepaySubmitReq req);

    List<RepayStagePlan> convertStagePlans(List<SynRepaySubmitReq.StagePlanItem> stagePlanItemList);


    RepayRecordBo convertRepayRecordBo (RepayRecordReq req);

    @Mapping(target = "createAt", source = "createdAt")
    @Mapping(target = "updateAt", source = "updatedAt")
    RepayRecordVo convertRepayRecordVo(TRepayApply repayApply);

    @Mapping(target = "repayRecordVoList", source = "records")
    RepayRecordResp convertRepayRecordResp(PagingResult<RepayRecordVo> pagingResult);

    @Mapping(target = "realDeductAmount", source = "deductAmount")
    DeductBill convertDeductBill(DeductBillReq deductBillReq);
}
