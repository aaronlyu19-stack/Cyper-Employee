package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.feecalculator.client.loancore.LoanCoreProxy;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.*;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.feecalculator.service.RepaySparklingReconTestService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.OrderService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.RepayTrialBizFlowService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess.RepaySparkingService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess.RepaySparkingValidationService;
import cn.sunline.feignclient.ContractClient;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * sparkling案例
 * 不要删除
 */
@Ignore
public class RepaySparklingOrderServiceTest extends BaseTest {

    @Autowired
    private RepayTrialBizFlowService repayTrialBizFlowService;

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private RepaySparklingReconTestService repaySparklingReconService;

    public static final String PATH = "repay_order";

    protected void mockTnqContract(String file) {
        TNQContractRespFeign data = loadTestObj(PATH, file, TNQContractRespFeign.class);
        ContractClient mock = Mockito.mock(ContractClient.class);
        Mockito.when(mock.tnqContract(Mockito.any())).thenReturn(data);
        orderService.setContractClient(mock);

        TnqBillRespFeignV2 billData = this.covertContract2Bill(data);
        TnqBillClientV2 mockBill = Mockito.mock(TnqBillClientV2.class);
        Mockito.when(mockBill.tnqBillV2(Mockito.any())).thenReturn(billData);
        orderInfoService.setTnqBillClientV2(mockBill);
        //mockBankRepayTrial(0);

        LoanCoreProxy loanCoreProxy = Mockito.mock(LoanCoreProxy.class);
        Mockito.when(loanCoreProxy.queryContrNo(Mockito.any())).thenReturn(data.getContrList().get(0).getContrNo());
        Mockito.when(loanCoreProxy.queryClsLoanByBillNos(Mockito.any())).thenReturn(billData.getLoanList());
        Mockito.when(loanCoreProxy.queryClsLoanMapByBillNos(Mockito.any())).thenReturn(billData.getLoanList().stream()
                .collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity())));
        orderInfoService.setLoanCoreProxy(loanCoreProxy);
    }

    /**
     * tnqBill接口，替换tnqContract
     *
     * @param file
     */
    protected void mockTnqBill(String file) {
        TnqBillRespFeignV2 billData = loadTestObj(PATH, file, TnqBillRespFeignV2.class);
        TnqBillClientV2 mockBill = Mockito.mock(TnqBillClientV2.class);
        Mockito.when(mockBill.tnqBillV2(Mockito.any())).thenReturn(billData);
        orderInfoService.setTnqBillClientV2(mockBill);
        //mockBankRepayTrial(0);

        LoanCoreProxy mock = Mockito.mock(LoanCoreProxy.class);
        Map<String, LoanInfoNewItemFeignV2>  clsLoanMap = billData.getLoanList().stream()
                .collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity()));
        Mockito.when(mock.queryClsLoanMapByBillNos(Mockito.any())).thenReturn(clsLoanMap);
        orderInfoService.setLoanCoreProxy(mock);

    }


  /*protected  void mockBankRepayTrial(Integer bankRepayTrialAmount){
    BankGateWayClient mock = Mockito.mock(BankGateWayClient.class);
    Mockito.when(mock.repayTrial(Mockito.any(),Mockito.any())).thenReturn(bankRepayTrialAmount);
    orderInfoService.setBankGateWayClient(mock);
    orderService.setBankGateWayClient(mock);
  }*/

    private void validateResult(RepaymentTrialRespV3 result, String fileName) {
        RepaymentTrialRespV3 expect = loadTestObj(PATH, fileName, RepaymentTrialRespV3.class);
        System.out.println("sparkling结果打印>>>>>>>>>>>:" + JSON.toJSONString(result));
        repaySparklingReconService.validBizFlowResp(expect, result);
    }

    /**
     * 3/3最后一期提前结清，两个扣款的
     * 扣款单1：本息结清
     * 扣款单2：剩余的担保费
     */

    @Test
    public void order_1_deduct_2_irr_001_order() {
        //b2c8479b-f189-4481-995c-4d58eade3d9b
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_2_irr_001_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_2_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_2_irr_001_res.json");
    }


    @Test
    public void order_1_deduct_2_irr_002_order() {
        //db3d8676-7fd4-47bf-8aa5-61e7ca5d3cdf
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_2_irr_001_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_2_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_2_irr_001_res.json");
    }


    @Test
    public void order_1_deduct_2_irr_003_order() {
        //f5b45570-bc52-48ed-90d7-b74b0e651f10
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_2_irr_003_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_2_irr_003.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_2_irr_003_res.json");
    }

    /**
     * 1/3部分还款，中原分润 【反例】会异常，入账金额和回灌计划不匹配
     */
/*          @Test
  public void order_1_deduct_1_zyxj_001_order() {
    //1eca9067-2afc-47db-b5d0-0a5197b1b90d
    RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_zyxj_001_req.json", RepaymentTrialReqV3.class);
    mockTnqContract("order_contract_order_1_deduct_1_zyxj_001.json");
    RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
    validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_zyxj_001_res.json");
  }*/

    /**
     * 0/3首期提前结清，海尔分润
     */

    @Test
    public void order_1_deduct_1_haier_001_order() {
        //b6a17cd0-a9fb-4512-816a-894eeeb10747
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_haier_001_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_1_haier_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_haier_001_res.json");
    }

    /**
     * 0/3首期提前结清，海尔分润
     */

    @Test
    public void order_1_deduct_1_haier_002_order() {
        //57c67361-1b7a-4002-9ea6-2f02979116c8
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_haier_002_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_1_haier_002.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_haier_002_res.json");
    }


    @Test
    public void order_1_deduct_1_irr_002() {
        //4c3f311c-1d69-4c26-b12f-f32dfd21bc8b
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_irr_002_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_1_irr_002.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_irr_002_res.json");
    }


    @Test
    public void order_8_deduct_1_irr_004() {
        //6ab25ef4-5b76-41c9-a85e-89697fb8f7b3
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_irr_004_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_1_irr_004.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_irr_004_res.json");
    }


    @Test
    public void order_1_deduct_1_irr_005() {
        //ed94960c-54f6-4dc6-a96f-2f8bdc3a6f69
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_irr_005_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_1_irr_005.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_irr_005_res.json");
    }


    @Test
    public void order_1_deduct_1_irr_006() {
        //3b93d761-3b18-42d1-aad0-fc8fb3960cf6
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_irr_006_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_1_irr_006.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_irr_006_res.json");
    }


    @Test
    public void order_1_deduct_1_irr_007() {
        //f8a8ba2d-5f81-456e-9dfb-277a2220a8ef
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_irr_007_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_1_irr_007.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_irr_007_res.json");
    }


    @Test
    public void order_1_deduct_1_irr_008() {
        //7bc1a586-c528-48ec-9f17-85876c2ca416
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_irr_008_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_1_irr_008.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_irr_008_res.json");
    }


    @Test
    public void order_8_deduct_1_irr_001() {
        //a8550551-60a1-4fdd-a444-eade3b8a3fc2
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_8_deduct_1_irr_001_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_8_deduct_1_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_8_deduct_1_irr_001_res.json");
    }


    @Test
    public void order_9_deduct_1_irr_001() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_9_deduct_1_irr_001_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_9_deduct_1_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_9_deduct_1_irr_001_res.json");
    }

    /**
     * 中原分润
     */

    @Test
    public void order_1_deduct_1_zyfr_irr_002() {
        //2b9c2e13-c35c-4ff5-8023-53478bb8d83f
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_zyfr_irr_002_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_1_zyfr_irr_002.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_zyfr_irr_002_res.json");
    }

    /**
     * 中原分润
     */

    @Test
    public void order_1_deduct_1_zyfr_irr_003() {
        //73f121c4-4364-4058-9359-46f90c13f099
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_zyfr_irr_003_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_1_zyfr_irr_003.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_zyfr_irr_003_res.json");
    }


    @Test
    public void order_1_deduct_2_pf_irr_001() {
        //b0d25da0-077c-4a4e-9ea9-9184887050f4
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_2_pf_irr_001_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_2_pf_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_2_pf_irr_001_res.json");
    }


    @Test
    public void order_1_deduct_2_pf_irr_002() {
        //f427a617-132e-462f-b01e-32f7cfceb928
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_2_pf_irr_002_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_2_pf_irr_002.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_2_pf_irr_002_res.json");
    }


    @Test
    public void order_1_deduct_2_pf_irr_003() {
        //84ea7cfd-e92d-4cd2-be98-dc48989df44d
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_2_pf_irr_003_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_2_pf_irr_003.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_2_pf_irr_003_res.json");
    }

    /**
     * 返现
     * 使用31天，免息30天
     */

    @Test
    public void order_1_deduct_1_rebate_irr_001() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_rebate_irr_001_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_1_rebate_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_rebate_irr_001_res.json");
    }

    /**
     * 返现
     * 使用31天，免息7天
     */

    @Test
    public void order_1_deduct_1_rebate_irr_002() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_rebate_irr_002_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_1_rebate_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_rebate_irr_002_res.json");
    }

    /**
     * 返现
     * 首期已还，第二期开始全部提前结清（结清时间第一期还款日之前）
     * 返现金额0
     * 使用4天，免息30天
     */

    @Test
    public void order_1_deduct_1_rebate_irr_003() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_rebate_irr_003_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_1_rebate_irr_003.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_rebate_irr_003_res.json");
    }

    /**
     * 返现
     * 本息+保费多扣款单
     * 使用31天，免息30天
     */

    @Test
    public void order_1_deduct_2_rebate_irr_001() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_2_rebate_irr_001_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_2_rebate_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_2_rebate_irr_001_res.json");
    }

    /**
     * 免息
     * 使用17天，免息30天
     */

    @Test
    public void order_1_deduct_1_freeday_001_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_freeday_001_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_1_freeday_001_irr.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_freeday_001_res.json");
    }

    /**
     * 免息
     * 使用17天，免息5天
     */

    @Test
    public void order_1_deduct_1_freeday_002_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_freeday_002_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_1_deduct_1_freeday_001_irr.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_freeday_002_res.json");
    }

    /**
     * 免息
     * 使用19天，免息7天
     * 使用18天，免息5天
     */

    @Test
    public void order_2_deduct_1_freeday_001_irr() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_2_deduct_1_freeday_002_req.json", RepaymentTrialReqV3.class);
        mockTnqContract("order_contract_order_2_deduct_1_freeday_001_irr.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_2_deduct_1_freeday_002_res.json");
    }

    /**
     * 直销提前结清
     */

    @Test
    public void order_1_deduct_1_001_tac() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_0_tac_001_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("order_contract_order_1_deduct_0_tac_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_0_tac_001_res.json");
    }


    /****双保费***********************************/

    /**
     * 提前结清-本息未调减
     */

    @Test
    public void dw_order_1_deduct_1_irr_001() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "dw_order_1_deduct_1_irr_001_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("dw_contract_order_1_deduct_1_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "dw_order_1_deduct_1_irr_001_res.json");
    }

    /**
     * 提前结清-本息有调减
     */

    @Test
    public void dw_order_1_deduct_1_irr_002() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "dw_order_1_deduct_1_irr_002_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("dw_contract_order_1_deduct_1_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "dw_order_1_deduct_1_irr_002_res.json");
    }

    /**
     * 部分还款-未还到保费
     */

    @Test
    public void dw_order_1_deduct_1_irr_003() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "dw_order_1_deduct_1_irr_003_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("dw_contract_order_1_deduct_1_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "dw_order_1_deduct_1_irr_003_res.json");
    }

    /**
     * 部分还款-还到保费
     */

    @Test
    public void dw_order_1_deduct_1_irr_004() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "dw_order_1_deduct_1_irr_004_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("dw_contract_order_1_deduct_1_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "dw_order_1_deduct_1_irr_004_res.json");
    }

    /**
     * 部分还款-逾期还款
     */

    @Test
    public void dw_order_1_deduct_1_irr_005() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "dw_order_1_deduct_1_irr_005_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("dw_contract_order_1_deduct_1_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "dw_order_1_deduct_1_irr_005_res.json");
    }

    /**
     * 提前结清-本息保1提前结清
     */

    @Test
    public void dw_order_1_deduct_2_irr_006() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "dw_order_1_deduct_1_irr_006_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("dw_contract_order_1_deduct_1_irr_002.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "dw_order_1_deduct_1_irr_006_res.json");
    }

    /**
     * 提前结清-本息保1提前结清-无提前结清手续费
     */

    @Test
    public void dw_order_1_deduct_1_irr_007() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "dw_order_1_deduct_1_irr_007_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("dw_contract_order_1_deduct_1_irr_002.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "dw_order_1_deduct_1_irr_007_res.json");
    }

    /**
     * 提前结清-本息保1提前结清-有提前结清手续费
     */

    @Test
    public void dw_order_1_deduct_1_irr_008() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "dw_order_1_deduct_1_irr_008_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("dw_contract_order_1_deduct_1_irr_003.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "dw_order_1_deduct_1_irr_008_res.json");
    }

    /**
     * 提前结清-使用息费减免券
     */

    @Test
    public void dw_order_1_deduct_1_irr_009() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "dw_order_1_deduct_1_irr_009_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("dw_contract_order_1_deduct_1_irr_004.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "dw_order_1_deduct_1_irr_009_res.json");
    }


   @Test
    public void dw_order_1_deduct_1_irr_010() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "dw_order_1_deduct_1_irr_010_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("dw_contract_order_1_deduct_1_irr_005.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "dw_order_1_deduct_1_irr_010_res.json");
    }

   @Test
    public void dw_order_1_deduct_1_irr_011() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "dw_order_1_deduct_1_irr_011_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("dw_contract_order_1_deduct_1_irr_006.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "dw_order_1_deduct_1_irr_011_res.json");
    }

    /**
     * 业兴销金 外部传参-全回灌模式
     */

    @Test
    public void xy_order_1_deduct_1_irr_001() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "xy_order_1_deduct_1_irr_001_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("xy_contract_order_1_deduct_1_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "xy_order_1_deduct_1_irr_001_res.json");
    }


    @Test
    public void xf_reduce_order_1_deduct_1_irr_001() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "xf_order_1_deduct_1_irr_001_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("xf_contract_order_1_deduct_1_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "xf_order_1_deduct_1_irr_001_res.json");
    }


    @Test
    public void xf_rebate_order_1_deduct_1_irr_001() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "xy_rebate_order_1_deduct_1_irr_001_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("xf_rebate_contract_order_1_deduct_1_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "xy_rebate_order_1_deduct_1_irr_001_res.json");
    }

    /**
     * 中原分润，单期回灌结清
     */

    @Test
    public void order_1_deduct_1_zyfr_irr_004() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_zyfr_irr_004_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("order_contract_order_1_deduct_1_zyfr_irr_004.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_zyfr_irr_004_res.json");
    }

    /**
     * 中原分润 提前结清 资方回灌计划金额超过客账剩余未还
     */
    @Test
    public void order_1_deduct_1_zyfr_irr_005() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "order_order_1_deduct_1_zyfr_irr_005_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("order_contract_order_1_deduct_1_zyfr_irr_005.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "order_order_1_deduct_1_zyfr_irr_005_res.json");
    }

    /**
     * 南京灵活还款 - 优惠券逻辑 INTEREST_DISCOUNT_COUPON
     */
    @Test
    public void nj_order_1_deduct_1_irr_001() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "nj_order_1_deduct_1_irr_001_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("nj_contract_order_1_deduct_1_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "nj_order_1_deduct_1_irr_001_res.json");
    }

    /**
     * snbank_36双保费订单
     * 3期
     * 2期到期日还款,立马发起3期提前结清.
     * 问题:第二扣款单无子保费成分,P10005空指针
     */
    @Test
    public void sn_order_1_deduct_1_irr_001() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "sn_order_1_deduct_1_irr_001_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("sn_contract_order_1_deduct_1_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "sn_order_1_deduct_1_irr_001_resp.json");
    }

    /**
     * 振兴提前结清-纵向入账
     */
   @Test
    public void zx_order_1_deduct_1_irr_001() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "zx_order_1_deduct_1_irr_001_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("zx_contract_order_1_deduct_1_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "zx_order_1_deduct_1_irr_001_res.json");
    }

    /**
     * 振兴非提前结清-横向入账
     */
   @Test
    public void zx_order_1_deduct_1_irr_002() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "zx_order_1_deduct_1_irr_002_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("zx_contract_order_1_deduct_1_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "zx_order_1_deduct_1_irr_002_res.json");
    }

    /**
     * 协商还款-部分还款后再次还款
     */
   @Test
    public void negotiate_order_part_repay_data_001() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "negotiate_order_part_repay_req_001.json", RepaymentTrialReqV3.class);
        mockTnqBill("negotiate_order_part_repay_data_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "negotiate_order_part_repay_resp_001.json");
    }

    /**
     * 协商还款-多订单部分还款-byAmt
     */
    @Test
    public void negotiate_order_part_repay_data_002() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "negotiate_order_more_part_repay_req_002.json", RepaymentTrialReqV3.class);
        mockTnqBill("negotiate_order_more_part_repay_data_002.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "negotiate_order_more_part_repay_resp_002.json");
    }

    /**
     * 协商还款-多订单部分还款-byOrder
     */
    @Test
    public void negotiate_order_part_repay_data_by_order_003() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "negotiate_order_more_part_repay_req_003.json", RepaymentTrialReqV3.class);
        mockTnqBill("negotiate_order_more_part_repay_data_002.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "negotiate_order_more_part_repay_resp_003.json");
    }
    /**
     * 协商还款-多扣款单多订单部分还款
     */
    @Test
    public void negotiate_order_part_repay_data_by_order_004() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "negotiate_order_more_deduct_part_repay_req_004.json", RepaymentTrialReqV3.class);
        mockTnqBill("negotiate_order_more_part_repay_data_002.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "negotiate_order_more_deduct_part_repay_resp_004.json");
    }
    /**
     * 协商还款-多订单部分还款-byOrder
     */
    @Test
    public void negotiate_order_part_repay_data_by_order_005() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "negotiate_order_more_deduct_part_repay_req_005.json", RepaymentTrialReqV3.class);
        mockTnqBill("negotiate_order_more_part_repay_data_002.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "negotiate_order_more_deduct_part_repay_resp_005.json");
    }

    /**
     * 振兴提前结清-纵向入账(三笔扣)
     */
   @Test
    public void zx_order_1_deduct_1_irr_003() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "zx_order_1_deduct_1_irr_003_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("zx_contract_order_1_deduct_1_irr_001.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "zx_order_1_deduct_1_irr_003_res.json");
    }

    /**
     * 多订单不同入账策略入账结果异常问题修复
     * A订单:SH_NORMAL,B订单:ALL_RECHARGE
     */
    @Test
    public void zx_order_2_deduct_1_irr_004() {
        RepaymentTrialReqV3 req = loadTestObj(PATH, "zx_order_2_deduct_1_irr_004_req.json", RepaymentTrialReqV3.class);
        mockTnqBill("zx_contract_order_2_deduct_1_irr_002.json");
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayTrialBizFlowService.orderRepayTrial(req);
        validateResult(repaymentTrialRespV3, "zx_order_2_deduct_1_irr_004_res.json");
    }

    /**
     * sparkling测试集，策略结果成分自平衡验证
     */
    @Autowired
    private RepaySparkingValidationService repaySparkingValidationService;

    @Autowired
    private RepaySparkingService repaySparkingService;

    @Test
    public void test() {
        String log = loadTestStr(PATH, "dw_sparkling_log_003.json");
        JSONArray array = (JSONArray)JSON.parse(log);
        JSONObject json = (JSONObject)array.get(0);
        RepayOutputBo repayOutputBo= JSONObject.parseObject(JSONPath.eval(json,"$.OUTPUT.REPAY").toString(), RepayOutputBo.class);
        RepayInputBo repayInputBo= JSONObject.parseObject(JSONPath.eval(json,"$.INPUT.REPAY").toString(), RepayInputBo.class);
        BizFlowRepaymentTrialBo repaymentTrialBo = new BizFlowRepaymentTrialBo();
        repaymentTrialBo.setOrderList(repayInputBo.getOrderList());

        OrderRepayBizFlowContext repayBizFlowContext = new OrderRepayBizFlowContext();
        repayBizFlowContext.setRepayInputBo(repayInputBo);
        repayBizFlowContext.setRepayOutputBo(repayOutputBo);
        repayBizFlowContext.setRepaymentTrialBo(repaymentTrialBo);
        repayBizFlowContext.setLogId(UUID.randomUUID().toString());

        Map<String, List<StagePlanInfoBo>> deductRepayPlan = repaySparkingService.processRepayOutputBo(
                repayBizFlowContext.getLogId(),
                repayBizFlowContext.getRepaymentTrialBo().getOrderList(), repayBizFlowContext.getRepayOutputBo());
        repayBizFlowContext.setDeductRepayPlan(deductRepayPlan);
        repaySparkingValidationService.validateSparking(repayBizFlowContext.getLogId(),repayBizFlowContext.getRepayOutputBo(),deductRepayPlan,repayBizFlowContext.getRepayInputBo().getTrialDeducts());
        System.out.println("--- end ---");
    }

}

