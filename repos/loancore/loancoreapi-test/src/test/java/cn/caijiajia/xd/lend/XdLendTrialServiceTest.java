package cn.caijiajia.xd.lend;

import cn.caijiajia.DataFileUtil;
import cn.caijiajia.loancore.common.req.LendTrialReq;
import cn.caijiajia.loancore.common.resp.LendTrialResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.component.service.LendService;
import cn.caijiajia.xd.XdBaseTest;
import org.assertj.core.api.Assertions;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <pre>
 * 借款试算测试
 * </pre>
 * Created by wangtaotao on 2024/8/18.
 */
public class XdLendTrialServiceTest extends XdBaseTest {

    @Autowired
    private LendService lendService;

    /**
     * 常规场景
     */
    @Test
    public void testLendTrial() {
        LendTrialReq req = DataFileUtil.readFile("lend/lend_trial.json", LendTrialReq.class);
        initAndClean(req.getUid(), req.getAssetId(), req.getChannel(), req.getProductCd());
        final LendTrialResp lendTrialResp = lendService.lendTrial(req);

        Assert.assertNotNull(lendTrialResp);
        Assert.assertEquals(lendTrialResp.getRespCode(), String.valueOf(ErrorResponseEnum.SUCCESS.getCode()));
    }

    /**
     * 异常场景
     * 必传值未传
     */
    @Test
    public void testLendTrialParamError() {
        LendTrialReq req = DataFileUtil.readFile("lend/lend_trial_param_error.json", LendTrialReq.class);
        initAndClean(req.getUid(), req.getAssetId(), req.getChannel(), req.getProductCd());
        Assertions.assertThatThrownBy(() -> lendService.lendTrial(req)).isInstanceOf(RuntimeException.class);
    }

    /**
     * 常规场景-指定订单利率
     */
    @Test
    public void testLendTrialWithInterest() {
        LendTrialReq req = DataFileUtil.readFile("lend/lend_trial_with_interest.json", LendTrialReq.class);
        initAndClean(req.getUid(), req.getAssetId(), req.getChannel(), req.getProductCd());
        final LendTrialResp lendTrialResp = lendService.lendTrial(req);

        Assert.assertNotNull(lendTrialResp);
        Assert.assertEquals(lendTrialResp.getRespCode(), String.valueOf(ErrorResponseEnum.SUCCESS.getCode()));
    }

    /**
     * 常规场景-指定首期还款日
     */
    @Test
    public void testLendTrialWithFirstRepaymentDay() {
        LendTrialReq req = DataFileUtil.readFile("lend/lend_trial_with_first_repayment_day.json", LendTrialReq.class);
        initAndClean(req.getUid(), req.getAssetId(), req.getChannel(), req.getProductCd());
        final LendTrialResp lendTrialResp = lendService.lendTrial(req);

        Assert.assertNotNull(lendTrialResp);
        Assert.assertEquals(lendTrialResp.getRespCode(), String.valueOf(ErrorResponseEnum.SUCCESS.getCode()));
    }

    @Override
    protected void mock() {

    }
}
