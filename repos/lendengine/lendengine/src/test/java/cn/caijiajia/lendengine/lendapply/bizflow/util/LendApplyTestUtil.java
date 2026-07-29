package cn.caijiajia.lendengine.lendapply.bizflow.util;

import cn.caijiajia.lendengine.bo.BankGateWayResult;
import cn.caijiajia.lendengine.bo.TransResult;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.constant.VcodeSceneCode;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.audit.LeLoanAuditStatusEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceConvertUtils;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.dto.StageOrderBfAdaptInfo;
import cn.caijiajia.lendengine.lendapply.service.predicate.ILendBasePredicate;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.BlockScenePayload;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutputWithTrace;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.reselectbank.BankFailedRepeatDefender;
import cn.caijiajia.lendengine.lendapply.service.risk.dto.LeLendReAuditResp;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideOutput;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.dto.BankSelectedResult;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendapply.util.valextend.ValueExtend;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.safetyrpc.client.dto.LeLoanAuditResp;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.bo.LendInput;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.loan.NewConfirmOrderReq;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;
import cn.caijiajia.lendengine.service.querycard.CardQueryOutput;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.realrisk.common.resp.LoanAuditResp;
import cn.caijiajia.riskaccountengine.common.resp.BalanceResp;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.util.*;

/**
 * 借款提交工具类
 *
 * @author fuxiaofei
 * at 2022/6/24 3:32 下午
 */
public class LendApplyTestUtil {

    private static final String TNQ_BILL_RESP_FEIGN_JSON = "{\"loanCount\":1,\"loanList\":[{\"applyTime\":1630398606000,\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"bankCardId\":\"9550f42f-31c7-482f-9326-96e74fabf65b\",\"billNo\":\"CH202108311062853\",\"businessType\":\"CASH\",\"calculatorVersion\":\"ALL_IRR\",\"channel\":\"HB\",\"createdAt\":1630398859000,\"currBal\":393510,\"cusOrderNo\":\"6905002818V59405\",\"cutOverDueStage\":\"M1\",\"depositBal\":0,\"exBizOrderId\":\"931d2895-87bf-4cac-ad8c-897ab1c558b5\",\"exceedStatus\":\"M1\",\"expireDate\":1661616000000,\"fundCostIntRate\":0.07100000,\"guaranteeFee\":239260,\"interestAprRate\":0.205485056452824,\"interestRate\":0.35990000,\"interestRatePeriod\":\"Y\",\"lastPaidDate\":1656432000000,\"lendStatus\":\"EXCEED\",\"loanPrin\":1450000,\"loanStatus\":\"O\",\"loanTerm\":12,\"nextCycleDate\":1658937600000,\"overDueAmt\":144663,\"overDueDate\":1656345600000,\"overDueDays\":1,\"overDueGuranteeFee\":20132,\"overDueInt\":2202,\"overDueLateFee\":0,\"overDueMulctFee\":0,\"overDuePen\":0,\"overDuePrin\":122329,\"overDueServFee\":0,\"overDueTerm\":1,\"overDueTxnFee\":0,\"penRate\":0.00098600,\"productCd\":\"CASH\",\"productGroupCd\":\"CASH_GROUP\",\"productName\":\"现金分期\",\"productSubCd\":\"CASH_12\",\"rebateRefundableAmt\":0,\"refund\":false,\"repayMethod\":\"AI\",\"repayRefundableAmt\":0,\"returnAmt\":0,\"returnCnt\":0,\"riskIntRate\":0.35990000,\"settleConfigs\":{\"couponEffectiveType\":\"\"},\"termList\":[{\"ageCd\":\"0\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"leftRebateAmt\":0,\"origSchdAmt\":116952,\"overDueAmt\":0,\"paidAmt\":116952,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":116952,\"schdTotAmt\":116952,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"leftRebateAmt\":0,\"origSchdAmt\":8006,\"overDueAmt\":0.00,\"paidAmt\":8006,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":8006,\"schdTotAmt\":8006,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":17806,\"overDueAmt\":0,\"paidAmt\":17806,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":17806,\"schdTotAmt\":17806,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1630398859000,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":142764,\"paidOutDate\":1632758400000,\"paidOutTime\":1632801483000,\"payFlag\":\"N\",\"pmtDueDate\":1632758400000,\"rebatedAmt\":0,\"returnDepositBal\":0,\"schdAmt\":142764,\"schdTotRebateAmt\":0,\"termId\":\"CH2021083110628531200\",\"termNo\":\"1\",\"termStatus\":\"S\",\"updatedAt\":1632801484000,\"wavAmt\":0},{\"ageCd\":\"0\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"leftRebateAmt\":0,\"origSchdAmt\":117644,\"overDueAmt\":0,\"paidAmt\":117644,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":117644,\"schdTotAmt\":117644,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"leftRebateAmt\":0,\"origSchdAmt\":7887,\"overDueAmt\":0.00,\"paidAmt\":7887,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":7887,\"schdTotAmt\":7887,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":20132,\"overDueAmt\":0,\"paidAmt\":20132,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":20132,\"schdTotAmt\":20132,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1630398859000,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M1\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"overDueDays\":1,\"paidAmt\":145663,\"paidOutDate\":1635436800000,\"paidOutTime\":1635470462000,\"payFlag\":\"N\",\"pmtDueDate\":1635350400000,\"rebatedAmt\":0,\"returnDepositBal\":0,\"schdAmt\":145663,\"schdTotRebateAmt\":0,\"termId\":\"CH2021083110628531201\",\"termNo\":\"2\",\"termStatus\":\"S\",\"updatedAt\":1635470463000,\"wavAmt\":0},{\"ageCd\":\"0\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"leftRebateAmt\":0,\"origSchdAmt\":118340,\"overDueAmt\":0,\"paidAmt\":118340,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":118340,\"schdTotAmt\":118340,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"leftRebateAmt\":0,\"origSchdAmt\":7191,\"overDueAmt\":0.00,\"paidAmt\":7191,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":7191,\"schdTotAmt\":7191,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":20132,\"overDueAmt\":0,\"paidAmt\":20132,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":20132,\"schdTotAmt\":20132,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1630398859000,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M1\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"overDueDays\":1,\"paidAmt\":145663,\"paidOutDate\":1638115200000,\"paidOutTime\":1638163084000,\"payFlag\":\"N\",\"pmtDueDate\":1638028800000,\"rebatedAmt\":0,\"returnDepositBal\":0,\"schdAmt\":145663,\"schdTotRebateAmt\":0,\"termId\":\"CH2021083110628531202\",\"termNo\":\"3\",\"termStatus\":\"S\",\"updatedAt\":1638163085000,\"wavAmt\":0},{\"ageCd\":\"0\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"leftRebateAmt\":0,\"origSchdAmt\":119040,\"overDueAmt\":0,\"paidAmt\":119040,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":119040,\"schdTotAmt\":119040,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"leftRebateAmt\":0,\"origSchdAmt\":6491,\"overDueAmt\":0.00,\"paidAmt\":6491,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":6491,\"schdTotAmt\":6491,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":20132,\"overDueAmt\":0,\"paidAmt\":20132,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":20132,\"schdTotAmt\":20132,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1630398859000,\"deductType\":\"AUTO_DEDUCT\",\"exceedStatus\":\"M0\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":145663,\"paidOutDate\":1640620800000,\"paidOutTime\":1640646905000,\"payFlag\":\"N\",\"pmtDueDate\":1640620800000,\"rebatedAmt\":0,\"returnDepositBal\":0,\"schdAmt\":145663,\"schdTotRebateAmt\":0,\"termId\":\"CH2021083110628531203\",\"termNo\":\"4\",\"termStatus\":\"S\",\"updatedAt\":1640646907000,\"wavAmt\":0},{\"ageCd\":\"0\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"leftRebateAmt\":0,\"origSchdAmt\":119744,\"overDueAmt\":0,\"paidAmt\":119744,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":119744,\"schdTotAmt\":119744,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"leftRebateAmt\":0,\"origSchdAmt\":5787,\"overDueAmt\":0.00,\"paidAmt\":5787,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":5787,\"schdTotAmt\":5787,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":20132,\"overDueAmt\":0,\"paidAmt\":20132,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":20132,\"schdTotAmt\":20132,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1630398859000,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":145663,\"paidOutDate\":1643299200000,\"paidOutTime\":1643341683000,\"payFlag\":\"N\",\"pmtDueDate\":1643299200000,\"rebatedAmt\":0,\"returnDepositBal\":0,\"schdAmt\":145663,\"schdTotRebateAmt\":0,\"termId\":\"CH2021083110628531204\",\"termNo\":\"5\",\"termStatus\":\"S\",\"updatedAt\":1643341683000,\"wavAmt\":0},{\"ageCd\":\"0\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"leftRebateAmt\":0,\"origSchdAmt\":120453,\"overDueAmt\":0,\"paidAmt\":120453,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":120453,\"schdTotAmt\":120453,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"leftRebateAmt\":0,\"origSchdAmt\":5078,\"overDueAmt\":0.00,\"paidAmt\":5078,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":5078,\"schdTotAmt\":5078,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":20132,\"overDueAmt\":0,\"paidAmt\":20132,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":20132,\"schdTotAmt\":20132,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1630398859000,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":145663,\"paidOutDate\":1645977600000,\"paidOutTime\":1646032864000,\"payFlag\":\"N\",\"pmtDueDate\":1645977600000,\"rebatedAmt\":0,\"returnDepositBal\":0,\"schdAmt\":145663,\"schdTotRebateAmt\":0,\"termId\":\"CH2021083110628531205\",\"termNo\":\"6\",\"termStatus\":\"S\",\"updatedAt\":1646032865000,\"wavAmt\":0},{\"ageCd\":\"0\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"leftRebateAmt\":0,\"origSchdAmt\":121165,\"overDueAmt\":0,\"paidAmt\":121165,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":121165,\"schdTotAmt\":121165,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"leftRebateAmt\":0,\"origSchdAmt\":4366,\"overDueAmt\":0.00,\"paidAmt\":4366,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":4366,\"schdTotAmt\":4366,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":20132,\"overDueAmt\":0,\"paidAmt\":20132,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":20132,\"schdTotAmt\":20132,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1630398859000,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":145663,\"paidOutDate\":1648396800000,\"paidOutTime\":1648450083000,\"payFlag\":\"N\",\"pmtDueDate\":1648396800000,\"rebatedAmt\":0,\"returnDepositBal\":0,\"schdAmt\":145663,\"schdTotRebateAmt\":0,\"termId\":\"CH2021083110628531206\",\"termNo\":\"7\",\"termStatus\":\"S\",\"updatedAt\":1648450084000,\"wavAmt\":0},{\"ageCd\":\"0\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"leftRebateAmt\":0,\"origSchdAmt\":121882,\"overDueAmt\":0,\"paidAmt\":121882,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":121882,\"schdTotAmt\":121882,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"leftRebateAmt\":0,\"origSchdAmt\":3649,\"overDueAmt\":0.00,\"paidAmt\":3649,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":3649,\"schdTotAmt\":3649,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":20132,\"overDueAmt\":0,\"paidAmt\":20132,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":20132,\"schdTotAmt\":20132,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1630398859000,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":145663,\"paidOutDate\":1651075200000,\"paidOutTime\":1651139342000,\"payFlag\":\"N\",\"pmtDueDate\":1651075200000,\"rebatedAmt\":0,\"returnDepositBal\":0,\"schdAmt\":145663,\"schdTotRebateAmt\":0,\"termId\":\"CH2021083110628531207\",\"termNo\":\"8\",\"termStatus\":\"S\",\"updatedAt\":1651139343000,\"wavAmt\":0},{\"ageCd\":\"0\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"leftRebateAmt\":0,\"origSchdAmt\":122604,\"overDueAmt\":0,\"paidAmt\":122604,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":122604,\"schdTotAmt\":122604,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"leftRebateAmt\":0,\"origSchdAmt\":2927,\"overDueAmt\":0.00,\"paidAmt\":2927,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":2927,\"schdTotAmt\":2927,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0.00,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":20132,\"overDueAmt\":0,\"paidAmt\":20132,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":20132,\"schdTotAmt\":20132,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1630398859000,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":145663,\"paidOutDate\":1653667200000,\"paidOutTime\":1653720006000,\"payFlag\":\"N\",\"pmtDueDate\":1653667200000,\"rebatedAmt\":0,\"returnDepositBal\":0,\"schdAmt\":145663,\"schdTotRebateAmt\":0,\"termId\":\"CH2021083110628531208\",\"termNo\":\"9\",\"termStatus\":\"S\",\"updatedAt\":1653720006000,\"wavAmt\":0},{\"ageCd\":\"1\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"leftRebateAmt\":0,\"origSchdAmt\":123329,\"overDueAmt\":122329,\"paidAmt\":1000,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":123329,\"schdTotAmt\":123329,\"schdTotRebateAmt\":0,\"unpaidAmt\":122329,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"leftRebateAmt\":0,\"origSchdAmt\":2202,\"overDueAmt\":2202,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":2202,\"schdTotAmt\":2202,\"schdTotRebateAmt\":0,\"unpaidAmt\":2202,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":20132,\"overDueAmt\":20132,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":20132,\"schdTotAmt\":20132,\"schdTotRebateAmt\":0,\"unpaidAmt\":20132,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1630398859000,\"deductType\":\"AUTO_DEDUCT\",\"exceedStatus\":\"M1\",\"leftRebateAmt\":0,\"overDueAmt\":144663,\"overDueDays\":1,\"paidAmt\":1000,\"payFlag\":\"Y\",\"pmtDueDate\":1656345600000,\"rebatedAmt\":0,\"returnDepositBal\":0,\"schdAmt\":145663.00,\"schdTotRebateAmt\":0,\"termId\":\"CH2021083110628531209\",\"termNo\":\"10\",\"termStatus\":\"O\",\"updatedAt\":1656473845000,\"wavAmt\":0},{\"ageCd\":\"0\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"leftRebateAmt\":0,\"origSchdAmt\":124059,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":124059,\"schdTotAmt\":124059,\"schdTotRebateAmt\":0,\"unpaidAmt\":124059,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"leftRebateAmt\":0,\"origSchdAmt\":1472,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":1472,\"schdTotAmt\":1472,\"schdTotRebateAmt\":0,\"unpaidAmt\":1472,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":20132,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":20132,\"schdTotAmt\":20132,\"schdTotRebateAmt\":0,\"unpaidAmt\":20132,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1630398859000,\"exceedStatus\":\"M0\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"payFlag\":\"N\",\"pmtDueDate\":1658937600000,\"rebatedAmt\":0,\"returnDepositBal\":0,\"schdAmt\":145663.00,\"schdTotRebateAmt\":0,\"termId\":\"CH2021083110628531210\",\"termNo\":\"11\",\"termStatus\":\"U\",\"updatedAt\":1630398859000,\"wavAmt\":0},{\"ageCd\":\"0\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"leftRebateAmt\":0,\"origSchdAmt\":124788,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":124788,\"schdTotAmt\":124788,\"schdTotRebateAmt\":0,\"unpaidAmt\":124788,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"leftRebateAmt\":0,\"origSchdAmt\":738,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":738,\"schdTotAmt\":738,\"schdTotRebateAmt\":0,\"unpaidAmt\":738,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":20134,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":20134,\"schdTotAmt\":20134,\"schdTotRebateAmt\":0,\"unpaidAmt\":20134,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"leftRebateAmt\":0,\"origSchdAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1630398859000,\"exceedStatus\":\"M0\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"payFlag\":\"N\",\"pmtDueDate\":1661616000000,\"rebatedAmt\":0,\"returnDepositBal\":0,\"schdAmt\":145660.00,\"schdTotRebateAmt\":0,\"termId\":\"CH2021083110628531211\",\"termNo\":\"12\",\"termStatus\":\"U\",\"updatedAt\":1630398859000,\"wavAmt\":0}],\"termNo\":11,\"totalRefundableAmt\":230244,\"uid\":\"9057a2d6-b4eb-42b2-b7db-db4d4c8d6f06\",\"unpaidAmt\":435986,\"upaidGuarnteeFee\":60398,\"updatedAt\":1656469760000,\"withdrawAmt\":1450000,\"withdrawDate\":1630339200000,\"xfrOutPrin\":248847}],\"respCode\":\"S_000\"}";
    private static LendengineFunctions lendengineFunctions = new LendengineFunctions();

    public static CustomerInfoRes getCustomerInfo(String uid, String customerNo, String mobile) {
        CustomerInfoRes customerInfoRes = new CustomerInfoRes();
        customerInfoRes.setCustomerNo(customerNo);
        customerInfoRes.setMobile(mobile);
        customerInfoRes.setUid(uid);
        customerInfoRes.setIdentificationNo("310001199601030023");
        return customerInfoRes;
    }

    public static String getProduct(BizTypeCode bizType) {
        return lendengineFunctions.mappingProduct(bizType);
    }

    public static ProductEnum revertMappingProduct(String product) {
        return lendengineFunctions.revertMappingProduct(product);
    }

    public static LendConfirmReq getConfirmReq() {
        String reqJosn = "{\"assetBank\":\"FMBANK\",\"assetProductId\":\"FMBANK_ZSPH_36\",\"bizSerial\":\"709491dc-c4f2-43d9-9d6a-3254d9f77825\",\"bizType\":\"CASH\",\"couponId\":\"\",\"extField\":{\"assetBank\":\"FMBANK\",\"routeVersion\":\"V3\",\"loanLifeToken\":\"709491dc-c4f2-43d9-9d6a-3254d9f77825\",\"job\":\"不便分类的其他从业人员\",\"remoteAddr\":\"218.70.205.211\"},\"lendAmount\":500000,\"lendCardId\":\"1dee05c0-6a66-4cfa-ac29-84cc5d7aafe4\",\"lendPurpose\":\"1\",\"lendSource\":\"HB\",\"lendType\":\"LOAN\",\"newRouteFlag\":false,\"productCd\":\"CASH\",\"repayCardId\":\"1dee05c0-6a66-4cfa-ac29-84cc5d7aafe4\",\"skipVcode\":true,\"stage\":12,\"uid\":\"b1baf768-2828-4b45-9d3a-6a9d80a41940\"}";
        LendConfirmReq confirmReq = JSON.parseObject(reqJosn, LendConfirmReq.class);
        return confirmReq;
    }

    public static LendApplyCommitInput createInput(LendConfirmReq req, BfLendApplyFlowEntranceEnum bfLendApplyFlowEntranceEnum) {
        LendInput input = LendInput.builder()
                .bizSerial(req.getBizSerial())
                .lendCardId(req.getLendCardId())
                .assetBank(req.getAssetBank())
                .assetProductId(req.getAssetProductId())
                .couponId(req.getCouponId())
                .lendAmount(req.getLendAmount())
                .stage(req.getStage())
                .lendType(EnumUtils.getIfPresent(LendTypeCode.class, req.getLendType()).orElse(null))
                .vcode(req.getVcode())
                .vcodeSeqNo(req.getVcodeSeqNo())
                .skipVcode(req.getSkipVcode() == null ? (req.getVcodeScene() != null && !VcodeSceneCode.isNone(req.getVcodeScene())) : req.getSkipVcode())
                .uid(req.getUid())
                .productCd(req.getProductCd())
                .bizType(BizTypeCode.valueOf(req.getBizType()))
                .bizTypeTag(req.getBizTypeTag())
                .lendSource(LendSourceService.forName(LEGraySwitchUtil.convertLendSource(req.getLendSource(), req.getUid(), null)))
                .lendPurpose(req.getLendPurpose())
                .lendAccountType(req.getLendAccountType())
                .extField(req.getExtField())
                .repayCardId(req.getRepayCardId())
                .orderType(req.getOrderType())
                .newRouteFlag(req.isNewRouteFlag())
                // version 3
                .routeVersion(LendRouteV3Utils.getRouteVersion(req))
                .merchantNo(req.getMerchantNo())
                .product(req.getProduct())
                .build();

        LendApplyCommitInput lendApplyCommitInput = LendApplyEntranceConvertUtils.convert(input);
        lendApplyCommitInput.setBfLendApplyFlowEntranceEnum(bfLendApplyFlowEntranceEnum);
        lendApplyCommitInput.setProductCd(req.getProductCd());
        lendApplyCommitInput.setLendType(TradeUtils.nvl(input.getLendType(), LendTypeCode.LOAN));
        return lendApplyCommitInput;
    }

    public static UserLimitAccount userLimitAccount(UserAccTypeCode userAccTypeCode) {
        UserLimitAccount userLimitAccount = new UserLimitAccount();
        userLimitAccount.setLimit(10000000);
        userLimitAccount.setAvailableLimit(10000000);
        userLimitAccount.setActualAccountType(userAccTypeCode.name());
        userLimitAccount.setBusinessType("CASH");
        return userLimitAccount;
    }

    public static BalanceResp getBalanceResp() {
        BalanceResp balanceResp = new BalanceResp();
        balanceResp.setAvailableLimit(10000000);
        balanceResp.setLimit(10000000);
        return balanceResp;
    }

    public static CardBo getCardBo() {
        CardBo cardBo = new CardBo();
        cardBo.setCardId(UUID.randomUUID().toString());
        return cardBo;
    }

    public static LeLoanAuditResp getLeLoanAuditResp(LoanAuditStatusEnum loanAuditStatus) {
        LoanAuditResp loanAuditResp = new LoanAuditResp();
        loanAuditResp.setLoanAuditStatus(loanAuditStatus);
        return LeLoanAuditResp.of(loanAuditResp);
    }

    public static LeLendReAuditResp getLeLendReAuditResp(LoanAuditStatusEnum loanAuditStatus) {
        LeLendReAuditResp leLendReAuditResp = new LeLendReAuditResp();
        leLendReAuditResp.setStatus(ValueExtend.of(LeLoanAuditStatusEnum.PASS));
        return leLendReAuditResp;
    }

    public static UserInfo getUserInfo(String uid) {
        UserInfo userInfo = new UserInfo();
        userInfo.setUid(uid);
        userInfo.setMobile("13231232123");
        return userInfo;
    }

    public static CustomerInfoRes getCustomerInfoRes(String uid) {
        CustomerInfoRes customerInfoRes = new CustomerInfoRes();
        customerInfoRes.setUid(uid);
        return customerInfoRes;
    }

    public static CardQueryOutput getCardQueryOutput() {
        CardQueryOutput cardQueryOutput = new CardQueryOutput();
        return cardQueryOutput;
    }

    public static LeLoanTrialResp getLeLoanTrialResp() {
        LeLoanTrialResp resp = new LeLoanTrialResp();
        TrialStagePlanForTrialResp trialStagePlanForTrialResp = new TrialStagePlanForTrialResp();
        trialStagePlanForTrialResp.setAdjustInterest(0);
        trialStagePlanForTrialResp.setPrincipal(7976);
        trialStagePlanForTrialResp.setOriginalPrincipal(7976);
        trialStagePlanForTrialResp.setCouponPrincipal(0);
        trialStagePlanForTrialResp.setSchdTotRebatePrincipal(0);
        trialStagePlanForTrialResp.setAdjustPrincipal(0);
        trialStagePlanForTrialResp.setInterest(792);
        trialStagePlanForTrialResp.setOriginalInterest(792);
        trialStagePlanForTrialResp.setCouponInterest(0);
        trialStagePlanForTrialResp.setSchdTotRebateInterest(0);
        trialStagePlanForTrialResp.setAdjustInterest(0);
        trialStagePlanForTrialResp.setWarrantyFee(620);
        trialStagePlanForTrialResp.setCouponWarrantyFee(0);
        trialStagePlanForTrialResp.setAdjustWarrantyFee(67);
        trialStagePlanForTrialResp.setTotalAmount(9388);
        trialStagePlanForTrialResp.setStageNo(1);
        trialStagePlanForTrialResp.setRepaymentDate(new Date());
        resp.setTrialStagePlanForTrialRespList(Arrays.asList(trialStagePlanForTrialResp));
        resp.setActualFeeRate(new BigDecimal(0.2399));
        return resp;
    }

    public static Map<String, Object> queryTradeStatus() {
        TransResult transResult = new TransResult();
        transResult.setResult(TransResultStatus.SUCCESS);
        transResult.setBindCardNo("adfasg");
        transResult.setMerchSerial("709491dc-c4f2-43d9-9d6a-3254d9f77825");
        transResult.setBizDate(new Date());
        return JSONObject.parseObject(JSONObject.toJSONString(transResult)).getInnerMap();
    }

    public static Map<String, Object> queryTradeStatusCutLine() {
        TransResult transResult = new TransResult();
        transResult.setResult(TransResultStatus.FAILED);
        transResult.setBindCardNo("adfasg");
        transResult.setMerchSerial("709491dc-c4f2-43d9-9d6a-3254d9f77825");
        transResult.setBizDate(new Date());
        Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(transResult)).getInnerMap();
        map.put("auditStatus", "PASS");
        map.put("auditReason", "审核通过");
        return map;
    }

    public static SimpleLendApplyReselectBankDecideOutput getReselectBank() {
        SimpleLendApplyReselectBankDecideOutput output = new SimpleLendApplyReselectBankDecideOutput();
        output.setStopPolling(false);
        return output;
    }

    public static BankSelectedResult getBankSelectedResult() {
        return BankSelectedResult.builder().bank("CCICBANK").assetId("CCICBANK").build();
    }

    public static SimpleLendApplyPredicateOutputWithTrace getSimpleLendApplyPredicateOutputWithTrace() {
        SimpleLendApplyPredicateOutput predicateOutput = new SimpleLendApplyPredicateOutput();
        predicateOutput.setValid(true);
        predicateOutput.setBlockScenePayload(null);
        ILendBasePredicate<?, ?> lendBasePredicate = new BankFailedRepeatDefender();
        return SimpleLendApplyPredicateOutputWithTrace.of(predicateOutput, lendBasePredicate);
    }

    public static LendRecord getLendRecord(LendApplyBo lendApplyBo) {
        LendRecord lendRecord = new LendRecord();
        BeanUtils.copyProperties(lendApplyBo, lendRecord);
        lendRecord.setLendSnapshot(JSONObject.toJSONString(lendApplyBo));
        return lendRecord;
    }

    public static NewConfirmOrderReq getNewConfirmOrderReq() {
        return new NewConfirmOrderReq();
    }

    public static StageOrderBfAdaptInfo getStageOrderBfAdaptInfo() {
        return new StageOrderBfAdaptInfo();
    }

    public static TNQBillRespFeign getTNQBillRespFeign() {
        TNQBillRespFeign tnqBillRespFeign = new TNQBillRespFeign();
        tnqBillRespFeign.setLoanList(new ArrayList<>());
        return tnqBillRespFeign;
    }

    public static TnqBillRespFeignV2 getTnqBillRespFeignV2() {
        TnqBillRespFeignV2 tnqBillRespFeignV2 = JSON.parseObject(TNQ_BILL_RESP_FEIGN_JSON, TnqBillRespFeignV2.class);
        return tnqBillRespFeignV2;
    }

}
