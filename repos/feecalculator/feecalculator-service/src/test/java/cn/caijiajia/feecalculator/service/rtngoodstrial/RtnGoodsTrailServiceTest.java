package cn.caijiajia.feecalculator.service.rtngoodstrial;

import cn.caijiajia.feecalculator.common.v2.bo.AmountComp;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import cn.caijiajia.feecalculator.service.rtngoodstrial.impl.RtnGoodsTrialServiceImpl;
import org.hamcrest.core.IsNull;
import org.junit.Test;
import org.mockito.InjectMocks;

import static cn.caijiajia.feecalculator.service.rtngoodstrial.RtnGoodsTrailInputDataBuilder.*;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertThat;

/**
 * @Auther: houjun
 * @Date: 2020/5/11 11:22
 * @Description:
 */
@Deprecated
public class RtnGoodsTrailServiceTest extends CommonBaseTest {

    @InjectMocks
    private RtnGoodsTrialServiceImpl rtnGoodsTrialService;

    @Test
    public void testRtnGoodsTrial_oneStageNoRepay() {
        // one stage rtn all before  repayment day
        RtnGoodsTrailInput input = initOneStageRtnAll(RTN_BEFORE_REPAYMENT_DAY);
        RtnGoodsTrialOutput output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(1));
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(100 * 100));

        // one stage rtn part before  repayment day
        input = initOneStageRtnPart(RTN_BEFORE_REPAYMENT_DAY);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.FALSE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(-40 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(40 * 100));
        // one stage rtn part before  repayment day  second rtn all
        input = initOneStageRtnPart(RTN_BEFORE_REPAYMENT_DAY);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setPrincipal(600 * 100);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setFee(60 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setPrincipal(400 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setFee(40 * 100);
        input.setLoanRtnGoodsPrincipal(600 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(-60 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(60 * 100));


        // one stage rtn all on  repayment day
        input = initOneStageRtnAll(RTN_ON_REPAYMENT_DAY);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(1));
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(100 * 100));
        // one stage rtn part on  repayment day
        input = initOneStageRtnPart(RTN_ON_REPAYMENT_DAY);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.FALSE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(-40 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(40 * 100));
        // one stage rtn part before  repayment day  second rtn all
        input = initOneStageRtnPart(RTN_ON_REPAYMENT_DAY);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setPrincipal(600 * 100);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setFee(60 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setPrincipal(400 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setFee(40 * 100);
        input.setLoanRtnGoodsPrincipal(600 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(-60 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(60 * 100));

        // one stage rtn all after  repayment day
        input = initOneStageRtnAll(RTN_AFTER_REPAYMENT_DAY);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(1));
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

        // one stage rtn part after  repayment day
        input = initOneStageRtnPart(RTN_AFTER_REPAYMENT_DAY);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.FALSE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(-0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));
        // one stage rtn part before  repayment day  second rtn all
        input = initOneStageRtnPart(RTN_AFTER_REPAYMENT_DAY);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setPrincipal(600 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setPrincipal(400 * 100);
        input.setLoanRtnGoodsPrincipal(600 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(-0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));
    }

    @Test
    public void testRtnGoodsTrial_oneStageRepayAll() {
        // one stage rtn all before  repayment day
        RtnGoodsTrailInput input = initOneStageRtnAll(RTN_BEFORE_REPAYMENT_DAY, REPAY_ALL);
        RtnGoodsTrialOutput output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(1));
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(1000 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

        // one stage rtn part before  repayment day
        input = initOneStageRtnPart(RTN_BEFORE_REPAYMENT_DAY, REPAY_ALL);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(1));
        assertThat(output.getAllReturn(), is(Boolean.FALSE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

        // one stage rtn part before  repayment day  second rtn all
        input = initOneStageRtnPart(RTN_BEFORE_REPAYMENT_DAY, REPAY_ALL);
        input.setLoanRtnGoodsPrincipal(600 * 100);
        input.getStagePlanDomList().get(0).setRefundedAmount(400 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setPrincipal(400 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

        // one stage rtn all on  repayment day
        input = initOneStageRtnAll(RTN_ON_REPAYMENT_DAY, REPAY_ALL);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(1));
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(1000 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

        // one stage rtn part on  repayment day
        input = initOneStageRtnPart(RTN_ON_REPAYMENT_DAY, REPAY_ALL);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(1));
        assertThat(output.getAllReturn(), is(Boolean.FALSE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));
        // one stage rtn part on  repayment day  second rtn all
        input = initOneStageRtnPart(RTN_ON_REPAYMENT_DAY, REPAY_ALL);
        input.setLoanRtnGoodsPrincipal(600 * 100);
        input.getStagePlanDomList().get(0).setRefundedAmount(400 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setPrincipal(400 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

        // one stage rtn all after  repayment day
        input = initOneStageRtnAll(RTN_AFTER_REPAYMENT_DAY, REPAY_ALL);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(1));
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(1000 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

        // one stage rtn part after  repayment day
        input = initOneStageRtnPart(RTN_AFTER_REPAYMENT_DAY, REPAY_ALL);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.FALSE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));
        // one stage rtn part before  repayment day  second rtn all
        input = initOneStageRtnPart(RTN_AFTER_REPAYMENT_DAY, REPAY_ALL);
        input.setLoanRtnGoodsPrincipal(600 * 100);
        input.getStagePlanDomList().get(0).setRefundedAmount(400 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setPrincipal(400 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

    }


    @Test
    public void testRtnGoodsTrial_oneStageRepayPart() {
        // one stage rtn all before  repayment day
        RtnGoodsTrailInput input = initOneStageRtnAll(RTN_BEFORE_REPAYMENT_DAY, REPAY_PART);
        RtnGoodsTrialOutput output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(1));
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(-60 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(60 * 100));

        // one stage rtn part before  repayment day
        input = initOneStageRtnPart(RTN_BEFORE_REPAYMENT_DAY, REPAY_PART);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.FALSE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(-40 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(40 * 100));
        // one stage rtn part before  repayment day  second rtn all
        input = initOneStageRtnPart(RTN_BEFORE_REPAYMENT_DAY, REPAY_PART);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setPrincipal(200 * 100);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setFee(20 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setPrincipal(400 * 100);
        input.setLoanRtnGoodsPrincipal(600 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-200 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(-20 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(20 * 100));

        // one stage rtn all on  repayment day
        input = initOneStageRtnAll(RTN_ON_REPAYMENT_DAY, REPAY_PART);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(1));
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(-60 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(60 * 100));

        // one stage rtn part on  repayment day
        input = initOneStageRtnPart(RTN_ON_REPAYMENT_DAY, REPAY_PART);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.FALSE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(-40 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(40 * 100));
        // one stage rtn part on  repayment day  second rtn all
        input = initOneStageRtnPart(RTN_ON_REPAYMENT_DAY, REPAY_PART);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setPrincipal(200 * 100);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setFee(20 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setPrincipal(400 * 100);
        input.setLoanRtnGoodsPrincipal(600 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-200 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(-20 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(20 * 100));

        // one stage rtn part on  repayment day  scene two
        input = initOneStageRtnPart(RTN_ON_REPAYMENT_DAY, REPAY_PART);
        input.setLoanRtnGoodsPrincipal(700 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.FALSE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(100 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(-60 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(700 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(60 * 100));
        // one stage rtn part on  repayment day  second rtn all
        input = initOneStageRtnPart(RTN_ON_REPAYMENT_DAY, REPAY_PART);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setPrincipal(0 * 100);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setFee(0 * 100);
        input.getStagePlanDomList().get(0).setRefundedAmount(100 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setPrincipal(700 * 100);
        input.setLoanRtnGoodsPrincipal(300 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(300 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(300 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));


        // one stage rtn all after  repayment day
        input = initOneStageRtnAll(RTN_AFTER_REPAYMENT_DAY, REPAY_PART);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(1));
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

        // one stage rtn part after  repayment day
        input = initOneStageRtnPart(RTN_AFTER_REPAYMENT_DAY, REPAY_PART);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.FALSE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));
        // one stage rtn part before  repayment day  second rtn all
        input = initOneStageRtnPart(RTN_AFTER_REPAYMENT_DAY, REPAY_PART);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setPrincipal(200 * 100);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setFee(20 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setPrincipal(400 * 100);
        input.setLoanRtnGoodsPrincipal(600 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(400 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-200 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));


        // one stage rtn part after  repayment day  scene two
        input = initOneStageRtnPart(RTN_AFTER_REPAYMENT_DAY, REPAY_PART);
        input.setLoanRtnGoodsPrincipal(700 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.FALSE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(100 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(-600 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(700 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));
        // one stage rtn part before  repayment day  second rtn all
        input = initOneStageRtnPart(RTN_AFTER_REPAYMENT_DAY, REPAY_PART);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setPrincipal(0 * 100);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setFee(0 * 100);
        input.getStagePlanDomList().get(0).setRefundedAmount(100 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setPrincipal(700 * 100);
        input.setLoanRtnGoodsPrincipal(300 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.getChangedAmountComps().get(0).getRefundAmount(), equalTo(300 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getPrincipal(), equalTo(300 * 100));
        assertThat(output.getChangedAmountComps().get(0).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

    }


    @Test
    public void testRtnGoodsTrial_multiStageNoRepay() {
        // 第一期未逾期前全部退货
        RtnGoodsTrailInput input = multiStageBuild(false, "2020-03-04", 3000 * 100);
        RtnGoodsTrialOutput output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(3));
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        output.getChangedAmountComps().stream().forEach(comp -> assertThat(comp.getRefundAmount(), equalTo(0)));
        output.getChangedAmountComps().stream().forEach(comp -> assertThat(comp.getAdjustRepaymentDay(), IsNull.nullValue()));
        output.getChangedAmountComps().stream().forEach(comp -> assertThat(comp.getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100)));
        output.getChangedAmountComps().stream().forEach(comp -> assertThat(comp.getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100)));
        output.getChangedAmountComps().stream().forEach(comp -> assertThat(comp.getAdjustAmountComp().getPrincipal(), equalTo(0)));
        output.getChangedAmountComps().stream().forEach(comp -> assertThat(comp.getAdjustAmountComp().getFee(), equalTo(0)));
        output.getChangedAmountComps().stream().forEach(comp -> assertThat(comp.getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100)));
        output.getChangedAmountComps().stream().forEach(comp -> assertThat(comp.getRtnGoodsAmountComp().getFee(), equalTo(100 * 100)));

        // 第一期逾期后全部退货
        input = multiStageBuild(false, "2020-03-06", 3000 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(3));
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        output.getChangedAmountComps().stream().forEach(comp -> assertThat(comp.getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100)));
        output.getChangedAmountComps().stream().filter(comp -> !comp.getStageNo().equals(1)).forEach(comp -> assertThat(comp.getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100)));
        output.getChangedAmountComps().stream().filter(comp -> comp.getStageNo().equals(1)).forEach(comp -> assertThat(comp.getAdjustLeftAmountComp().getFee(), equalTo(0)));
        output.getChangedAmountComps().stream().forEach(comp -> assertThat(comp.getRefundAmount(), equalTo(0)));
        output.getChangedAmountComps().stream().forEach(comp -> assertThat(comp.getAdjustRepaymentDay(), IsNull.nullValue()));
        output.getChangedAmountComps().stream().forEach(comp -> assertThat(comp.getAdjustAmountComp().getPrincipal(), equalTo(0)));
        output.getChangedAmountComps().stream().forEach(comp -> assertThat(comp.getAdjustAmountComp().getFee(), equalTo(0)));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getFee(), equalTo(100 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getFee(), equalTo(100 * 100));

        //第一期还款日退货 场景1
        input = multiStageBuild(false, "2020-03-05", 500 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(3));
        assertThat(output.getAllReturn(), is(Boolean.FALSE));
        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getPrincipal(), equalTo(-500 * 100));
        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getFee(), equalTo(-3333));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getPrincipal(), equalTo(500 * 100));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getFee(), equalTo(3333));
        assertThat(output.fetchByStageNo(1).getRefundAmount(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustRepaymentDay(), IsNull.nullValue());

        assertThat(output.fetchByStageNo(2).getRefundAmount(), equalTo(0));
        assertThat(output.fetchByStageNo(2).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

        assertThat(output.fetchByStageNo(3).getRefundAmount(), equalTo(0));
        assertThat(output.fetchByStageNo(3).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));


        //第一期还款日退货 场景2
        input = multiStageBuild(false, "2020-03-05", 2500 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(3));
        assertThat(output.getAllReturn(), is(Boolean.FALSE));
        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getFee(), equalTo(100 * 100));
        assertThat(output.fetchByStageNo(1).getRefundAmount(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustRepaymentDay(), IsNull.nullValue());

        assertThat(output.fetchByStageNo(2).getRefundAmount(), equalTo(0));
        assertThat(output.fetchByStageNo(2).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getPrincipal(), equalTo(-500 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getFee(), equalTo(-6667));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getPrincipal(), equalTo(1500 * 100));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getFee(), equalTo(6667));

        assertThat(output.fetchByStageNo(3).getRefundAmount(), equalTo(0));
        assertThat(output.fetchByStageNo(3).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));


        // 第一期逾期后部分退货
        input = multiStageBuild(false, "2020-03-06", 1500 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(3));
        assertThat(output.getAllReturn(), is(Boolean.FALSE));

        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getRefundAmount(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustRepaymentDay(), IsNull.nullValue());

        assertThat(output.fetchByStageNo(2).getRefundAmount(), equalTo(0));
        assertThat(output.fetchByStageNo(2).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getPrincipal(), equalTo(500 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getFee(), equalTo(-75 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getPrincipal(), equalTo(500 * 100));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getFee(), equalTo(75 * 100));

        assertThat(output.fetchByStageNo(3).getRefundAmount(), equalTo(0));
        assertThat(output.fetchByStageNo(3).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

        // 部分退货,精度测试 part one
        input = multiStageBuild(false, "2020-03-04", 1300 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(3));
        assertThat(output.getAllReturn(), is(Boolean.FALSE));

        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getPrincipal(), equalTo(700 * 100));
        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getFee(), equalTo(-4333));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getPrincipal(), equalTo(2000 * 100));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getPrincipal(), equalTo(1300 * 100));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getFee(), equalTo(4333));
        assertThat(output.fetchByStageNo(1).getRefundAmount(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustRepaymentDay(), IsNull.nullValue());

        assertThat(output.fetchByStageNo(2).getRefundAmount(), equalTo(0));
        assertThat(output.fetchByStageNo(2).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

        assertThat(output.fetchByStageNo(3).getRefundAmount(), equalTo(0));
        assertThat(output.fetchByStageNo(3).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));


        // 部分退货,精度测试 part two
        input = multiStageBuild(false, "2020-03-04", 1300 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setPrincipal(1300 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setFee(4333);
        input.getStagePlanDomList().get(0).getAmountComp().setPrincipal(3000 * 100);
        input.getStagePlanDomList().get(0).getAmountComp().setFee(100 * 100);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setPrincipal(1700 * 100);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setFee(5667);
        input.getStagePlanDomList().get(1).setAmountComp(new AmountComp());
        input.getStagePlanDomList().get(1).setLeftAmountComp(new AmountComp());
        input.getStagePlanDomList().get(2).setAmountComp(new AmountComp());
        input.getStagePlanDomList().get(2).setLeftAmountComp(new AmountComp());
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(1));
        assertThat(output.getAllReturn(), is(Boolean.FALSE));

        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1300 * 100));
        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getFee(), equalTo(-4333));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getPrincipal(), equalTo(1300 * 100));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getFee(), equalTo(4333));
        assertThat(output.fetchByStageNo(1).getRefundAmount(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustRepaymentDay(), IsNull.nullValue());


        // 部分退货,精度测试 part three
        input = multiStageBuild(false, "2020-03-04", 400 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setPrincipal(2600 * 100);
        input.getStagePlanDomList().get(0).getReturnedAmountComp().setFee(8666);
        input.getStagePlanDomList().get(0).getAmountComp().setPrincipal(3000 * 100);
        input.getStagePlanDomList().get(0).getAmountComp().setFee(100 * 100);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setPrincipal(400 * 100);
        input.getStagePlanDomList().get(0).getLeftAmountComp().setFee(1334);
        input.getStagePlanDomList().get(1).setAmountComp(new AmountComp());
        input.getStagePlanDomList().get(1).setLeftAmountComp(new AmountComp());
        input.getStagePlanDomList().get(2).setAmountComp(new AmountComp());
        input.getStagePlanDomList().get(2).setLeftAmountComp(new AmountComp());
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(1));
        assertThat(output.getAllReturn(), is(Boolean.TRUE));

        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getPrincipal(), equalTo(-400 * 100));
        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getFee(), equalTo(-1334));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getPrincipal(), equalTo(400 * 100));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getFee(), equalTo(1334));
        assertThat(output.fetchByStageNo(1).getRefundAmount(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustRepaymentDay(), IsNull.nullValue());
    }

    @Test
    public void testRtnGoodsTrial_multiStageHasRepay() {
        // 第一期未逾期前全部退货
        RtnGoodsTrailInput input = multiStageBuild(true, "2020-03-04", 3000 * 100);
        RtnGoodsTrialOutput output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(3));
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.fetchByStageNo(1).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(1).getRefundAmount(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getFee(), equalTo(0));

        assertThat(output.fetchByStageNo(2).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(2).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getFee(), equalTo(100 * 100));


        assertThat(output.fetchByStageNo(3).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(3).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getFee(), equalTo(100 * 100));

        // 第2期逾期后全部退货
        input = multiStageBuild(true, "2020-04-06", 3000 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(3));
        assertThat(output.getAllReturn(), is(Boolean.TRUE));
        assertThat(output.fetchByStageNo(1).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(1).getRefundAmount(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustLeftAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(1).getRtnGoodsAmountComp().getFee(), equalTo(0));

        assertThat(output.fetchByStageNo(2).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(2).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getFee(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));


        assertThat(output.fetchByStageNo(3).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(3).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getPrincipal(), equalTo(0));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getFee(), equalTo(100 * 100));

        // 部分退货
        input = multiStageBuild(true, "2020-03-06", 1500 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(2));
        assertThat(output.getAllReturn(), is(Boolean.FALSE));

        assertThat(output.fetchByStageNo(2).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(2).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getPrincipal(), equalTo(-500 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getFee(), equalTo(-75 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getFee(), equalTo(0));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getPrincipal(), equalTo(1500 * 100));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getFee(), equalTo(75 * 100));


        assertThat(output.fetchByStageNo(3).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(3).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

        // 提前还款一期 部分退货
        input = multiStageBuild(true, "2020-03-04", 1500 * 100);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(2));
        assertThat(output.getAllReturn(), is(Boolean.FALSE));

        assertThat(output.fetchByStageNo(2).getAdjustRepaymentDay(), comparesEqualTo(getDay("2020-03-05")));
        assertThat(output.fetchByStageNo(2).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getPrincipal(), equalTo(-500 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getPrincipal(), equalTo(1000 * 100));
        assertThat(output.fetchByStageNo(2).getAdjustAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getPrincipal(), equalTo(1500 * 100));
        assertThat(output.fetchByStageNo(2).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));


        assertThat(output.fetchByStageNo(3).getAdjustRepaymentDay(), IsNull.nullValue());
        assertThat(output.fetchByStageNo(3).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getPrincipal(), equalTo(-1000 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));


        // 提前还款多期 部分退货 场景一
        input = multiStageBuild(true, "2020-03-04", 1500 * 100);
        addStagePlanDom(input, 4, "2020-06-05");
        addStagePlanDom(input, 5, "2020-07-05");
        addStagePlanDom(input, 6, "2020-08-05");
        payOffStagePlanDom(input, 2);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(4));
        assertThat(output.getAllReturn(), is(Boolean.FALSE));

        assertThat(output.fetchByStageNo(3).getAdjustRepaymentDay(), comparesEqualTo(getDay("2020-03-05")));
        assertThat(output.fetchByStageNo(3).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getPrincipal(), equalTo(1500 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getPrincipal(), equalTo(3000 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getPrincipal(), equalTo(1500 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

        for (int stageNo = 4; stageNo <= 6; stageNo++) {
            assertThat(output.fetchByStageNo(stageNo).getAdjustRepaymentDay(), IsNull.nullValue());
            assertThat(output.fetchByStageNo(stageNo).getRefundAmount(), equalTo(0 * 100));
            assertThat(output.fetchByStageNo(stageNo).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
            assertThat(output.fetchByStageNo(stageNo).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
            assertThat(output.fetchByStageNo(stageNo).getAdjustAmountComp().getFee(), equalTo(-100 * 100));
            assertThat(output.fetchByStageNo(stageNo).getAdjustAmountComp().getPrincipal(), equalTo(-1000 * 100));
            assertThat(output.fetchByStageNo(stageNo).getRtnGoodsAmountComp().getPrincipal(), equalTo(0 * 100));
            assertThat(output.fetchByStageNo(stageNo).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));
        }

        // 提前还款多期 部分退货 场景2
        input = multiStageBuild(true, "2020-04-04", 1500 * 100);
        addStagePlanDom(input, 4, "2020-06-05");
        addStagePlanDom(input, 5, "2020-07-05");
        addStagePlanDom(input, 6, "2020-08-05");
        payOffStagePlanDom(input, 2);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(4));
        assertThat(output.getAllReturn(), is(Boolean.FALSE));

        assertThat(output.fetchByStageNo(3).getAdjustRepaymentDay(), comparesEqualTo(getDay("2020-04-05")));
        assertThat(output.fetchByStageNo(3).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getPrincipal(), equalTo(1500 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getPrincipal(), equalTo(3000 * 100));
        assertThat(output.fetchByStageNo(3).getAdjustAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getPrincipal(), equalTo(1500 * 100));
        assertThat(output.fetchByStageNo(3).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));

        for (int stageNo = 4; stageNo <= 6; stageNo++) {
            assertThat(output.fetchByStageNo(stageNo).getAdjustRepaymentDay(), IsNull.nullValue());
            assertThat(output.fetchByStageNo(stageNo).getRefundAmount(), equalTo(0 * 100));
            assertThat(output.fetchByStageNo(stageNo).getAdjustLeftAmountComp().getPrincipal(), equalTo(-1000 * 100));
            assertThat(output.fetchByStageNo(stageNo).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
            assertThat(output.fetchByStageNo(stageNo).getAdjustAmountComp().getFee(), equalTo(-100 * 100));
            assertThat(output.fetchByStageNo(stageNo).getAdjustAmountComp().getPrincipal(), equalTo(-1000 * 100));
            assertThat(output.fetchByStageNo(stageNo).getRtnGoodsAmountComp().getPrincipal(), equalTo(0 * 100));
            assertThat(output.fetchByStageNo(stageNo).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));
        }


        // 提前还款多期 部分退货 场景3
        input = multiStageBuild(true, "2020-04-04", 500 * 100);
        addStagePlanDom(input, 4, "2020-06-05");
        addStagePlanDom(input, 5, "2020-07-05");
        addStagePlanDom(input, 6, "2020-08-05");
        payOffStagePlanDom(input, 2);
        payOffStagePlanDom(input, 3);
        payOffStagePlanDom(input, 4);
        payOffStagePlanDom(input, 5);
        output = rtnGoodsTrialService.rtnGoodsTrial(input);
        assertThat(output.getChangedAmountComps(), hasSize(1));
        assertThat(output.getAllReturn(), is(Boolean.FALSE));

        assertThat(output.fetchByStageNo(6).getAdjustRepaymentDay(), comparesEqualTo(getDay("2020-04-05")));
        assertThat(output.fetchByStageNo(6).getRefundAmount(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(6).getAdjustLeftAmountComp().getPrincipal(), equalTo(-500 * 100));
        assertThat(output.fetchByStageNo(6).getAdjustLeftAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(6).getAdjustAmountComp().getPrincipal(), equalTo(0 * 100));
        assertThat(output.fetchByStageNo(6).getAdjustAmountComp().getFee(), equalTo(-100 * 100));
        assertThat(output.fetchByStageNo(6).getRtnGoodsAmountComp().getPrincipal(), equalTo(500 * 100));
        assertThat(output.fetchByStageNo(6).getRtnGoodsAmountComp().getFee(), equalTo(0 * 100));


    }
}
