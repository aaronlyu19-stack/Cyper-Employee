package cn.caijiajia.accountingoperation.negotiateRepay;

import cn.caijiajia.accountingoperation.common.constants.NegotiateFlowStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.NegotiateRepaymentResultEnum;
import cn.caijiajia.accountingoperation.common.exception.BizException;
import cn.caijiajia.accountingoperation.common.req.negotiateRepayment.NegotiateRepaymentTrialReq;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.domain.AccountNegotiateFlow;
import cn.caijiajia.accountingoperation.service.impl.negotiateRepayment.NegotiateRepayServiceImpl;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.feecalculator.common.v2.req.negotiate.NegotiateTrialReq;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.junit.Test;
import org.mockito.Mock;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/22 16:39
 */
public class NegotiateRepayCommonTest {


    @Test
    public void negotiateFlowStatusTest() {
        AccountNegotiateFlow accountNegotiateFlow = new AccountNegotiateFlow();
        NegotiateFlowStatusEnum statusEnum = NegotiateFlowStatusEnum.getEnumByBizName(accountNegotiateFlow.getStatus());
        if (Objects.isNull(statusEnum))
            throw new BizException(NegotiateRepaymentResultEnum.SYSTEM_ERROR);
        if (statusEnum.equals(NegotiateFlowStatusEnum.APPLIED))
            throw new BizException(NegotiateRepaymentResultEnum.SUCCESS);
        throw new BizException(NegotiateRepaymentResultEnum.VALIDATE_ERROR.getCode(), "协商还款申请幂等校验试失败");

    }

    @Test
    public void StringJoinTest() {
        NegotiateRepaymentTrialReq repaymentTrialReq = NegotiateRepaymentTrialReq.builder()
                .orderNo("dsfdfg")
                .negotiateAmount(12344)
                .negotiateStage(12)
                .firstRepaymentDate(new Date()).build();
        String negotiateDay = DateUtil.conver2Str(repaymentTrialReq.getFirstRepaymentDate());
        String bizSerial = StringUtils.join(repaymentTrialReq.getOrderNo(), repaymentTrialReq.getNegotiateAmount(), repaymentTrialReq.getNegotiateStage(), negotiateDay);
        NegotiateTrialReq negotiateTrialReq = NegotiateTrialReq.builder()
                .uid(repaymentTrialReq.getUid())
                .bizSerial(bizSerial)
                .negotiateApplyAmount(repaymentTrialReq.getNegotiateAmount())
                .negotiateStage(repaymentTrialReq.getNegotiateStage())
                .firstRepaymentDate(repaymentTrialReq.getFirstRepaymentDate()).build();

    }


    @Test
    public void negotiateRepayTest() {
        List<NegotiateRepaymentTrialReq> list = Lists.newArrayList();
        NegotiateRepaymentTrialReq trialReq = NegotiateRepaymentTrialReq.builder()
                .orderNo("dsfdfg")
                .negotiateAmount(12344)
                .negotiateStage(12)
                .firstRepaymentDate(new Date()).build();
        list.add(trialReq);
        list.add(null);
        list.add(null);
        for (NegotiateRepaymentTrialReq repaymentTrialReq : list) {
            System.out.println(repaymentTrialReq);
        }
    }

    @Test
    public void testEnum() {
        DeductTagEnum df = DeductTagEnum.valueOf("A");
        Checker.checkAndThrowException(Objects.isNull(df), "ff");
    }



}
