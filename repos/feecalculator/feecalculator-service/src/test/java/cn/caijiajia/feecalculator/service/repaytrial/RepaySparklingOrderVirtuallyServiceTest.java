package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialVirtuallyReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialVirtuallyRespV3;
import cn.caijiajia.feecalculator.service.RepaySparklingReconTestService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.RepayTrialBizFlowService;
import com.alibaba.fastjson.JSON;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * sparkling案例
 * 不要删除
 */
@Ignore
public class RepaySparklingOrderVirtuallyServiceTest extends BaseTest {

    @Autowired
    private RepayTrialBizFlowService repayTrialBizFlowService;
    @Autowired
    private RepaySparklingReconTestService repaySparklingReconService;

    public static final String PATH = "virtually";

    /**
     * 常规还款
     */
    @Test
    public void order_1_deduct_1_irr_001_order() {
        RepaymentTrialVirtuallyReqV3 req = loadTestObj(PATH, "virtually_order_1_deduct_1_001_req.json", RepaymentTrialVirtuallyReqV3.class);
        RepaymentTrialVirtuallyRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderVirtuallyRepayTrial(req);
        validateResult(repaymentTrialRespV3, "virtually_order_1_deduct_1_001_res.json");
    }

    /**
     * 常规还款 - 息费券
     */
    @Test
    public void xf_order_1_deduct_1_irr_001_order() {
        RepaymentTrialVirtuallyReqV3 req = loadTestObj(PATH, "virtually_xf_order_1_deduct_1_001_req.json", RepaymentTrialVirtuallyReqV3.class);
        RepaymentTrialVirtuallyRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderVirtuallyRepayTrial(req);
        validateResult(repaymentTrialRespV3, "virtually_xf_order_1_deduct_1_001_res.json");
    }


    /**
     * 灵活还款
     * 未到期还款 - 当期本金还完，调增场景
     */
    @Test
    public void fp_order_1_deduct_1_irr_001_order() {
        RepaymentTrialVirtuallyReqV3 req = loadTestObj(PATH, "virtually_fp_order_1_deduct_0_001_req.json", RepaymentTrialVirtuallyReqV3.class);
        RepaymentTrialVirtuallyRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderVirtuallyRepayTrial(req);
        validateResult(repaymentTrialRespV3, "virtually_fp_order_1_deduct_0_001_res.json");
    }

    /**
     * 灵活还款
     * 未到期还款 - 提前结清
     */
    @Test
    public void fp_order_1_deduct_1_irr_002_order() {
        RepaymentTrialVirtuallyReqV3 req = loadTestObj(PATH, "virtually_fp_order_1_deduct_0_002_req.json", RepaymentTrialVirtuallyReqV3.class);
        RepaymentTrialVirtuallyRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderVirtuallyRepayTrial(req);
        validateResult(repaymentTrialRespV3, "virtually_fp_order_1_deduct_0_002_res.json");
    }

    /**
     * 3期，1期逾期，第二期还款
     * 第二期部分还利息，未还到本金
     *
     * 计算规则：
     * 第一期正常还款
     * 第二期灵活还款：参考【部分还利息，未还到本金】
     *
     * 剩余分期：不重算
     *
     */
    @Test
    public void fp_order_1_deduct_1_irr_003_order() {
        RepaymentTrialVirtuallyReqV3 req = loadTestObj(PATH, "virtually_fp_order_1_deduct_0_003_req.json", RepaymentTrialVirtuallyReqV3.class);
        RepaymentTrialVirtuallyRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderVirtuallyRepayTrial(req);
        validateResult(repaymentTrialRespV3, "virtually_fp_order_1_deduct_0_003_res.json");
    }

    /**
     * 利息直减券，首期全免
     * 部分还本金
     * 到期还款
     */
    @Test
    public void fp_order_1_deduct_1_irr_004_order() {
        RepaymentTrialVirtuallyReqV3 req = loadTestObj(PATH, "virtually_fp_order_1_deduct_0_004_req.json", RepaymentTrialVirtuallyReqV3.class);
        RepaymentTrialVirtuallyRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderVirtuallyRepayTrial(req);
        validateResult(repaymentTrialRespV3, "virtually_fp_order_1_deduct_0_004_res.json");
    }

    /**
     * 双保费
     * 提前结清-本息保1提前结清
     */
    @Test
    public void dw_order_1_deduct_1_irr_001_order() {
        RepaymentTrialVirtuallyReqV3 req = loadTestObj(PATH, "virtually_dw_order_1_deduct_0_001_req.json", RepaymentTrialVirtuallyReqV3.class);
        RepaymentTrialVirtuallyRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderVirtuallyRepayTrial(req);
        validateResult(repaymentTrialRespV3, "virtually_dw_order_1_deduct_0_001_res.json");
    }

    /**
     * 双保费
     * 提前结清-使用息费减免券
     */
    @Test
    public void dw_order_1_deduct_1_irr_002_order() {
        RepaymentTrialVirtuallyReqV3 req = loadTestObj(PATH, "virtually_dw_order_1_deduct_0_002_req.json", RepaymentTrialVirtuallyReqV3.class);
        RepaymentTrialVirtuallyRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderVirtuallyRepayTrial(req);
        validateResult(repaymentTrialRespV3, "virtually_dw_order_1_deduct_0_002_res.json");
    }

    private void validateResult(RepaymentTrialVirtuallyRespV3 result, String fileName) {
        RepaymentTrialVirtuallyRespV3 expect = loadTestObj(PATH, fileName, RepaymentTrialVirtuallyRespV3.class);
        System.out.println("sparkling结果打印>>>>>>>>>>>:" + JSON.toJSONString(result));
        repaySparklingReconService.validBizFlowResp(expect, result);
    }
}

