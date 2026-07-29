package cn.caijiajia.feecalculator.service.lendtrial;

import cn.caijiajia.bankgateway.common.req.StageOrderTrialReq;
import cn.caijiajia.bankgateway.common.resp.StageOrderTrialResp;
import cn.caijiajia.bizflow.client.api.NewBizFlowTask;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.common.v2.bo.LightAssetTrialLoanInfo;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanLightAssetDetail;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialLightAssetBo;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialLightAssetContext;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import cn.caijiajia.feecalculator.service.process.impl.lend.LendBizFlowLightAssetCalcProcess;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.List;

public class LightAssetTrialTest extends CommonBaseTest {

    @InjectMocks
    private LendBizFlowLightAssetCalcProcess lendBizFlowLightAssetCalcProcess;

    @Mock
    private BankGateWayClient bankGateWayClient;

    public static final String case1_mock_resp = "{\"assetId\":\"ORANGEFUND\",\"customerIRR\":0.3594,\"equityTrialInfo\":{\"contractInfoList\":[{\"contractName\":\"会员服务协议\",\"url\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/agreement/vipContract.html?tplCode=TEMP1932735670753632256&token=t***en&channelNo=305&cmNo=&tenantCode=10012&_t=1750992207713\"},{\"contractName\":\"自动扣款协议\",\"url\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/agreement/vipContract.html?tplCode=TEMP1932737031956275200&token=t***en&channelNo=305&cmNo=&tenantCode=10012&_t=1750992207713\"},{\"contractName\":\"用户个人信息授权书\",\"url\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/agreement/vipContract.html?tplCode=TEMP1937397356865490944&token=t***en&channelNo=305&cmNo=&tenantCode=10012&_t=1750992207713\"}],\"equityAmount\":14200,\"equitySelected\":true,\"ratioYear\":0.2400,\"stagePlanInfoList\":[{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1979,\"principal\":12723,\"repayDate\":1753545600000,\"stage\":1},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1872,\"principal\":12830,\"repayDate\":1756224000000,\"stage\":2},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1718,\"principal\":12984,\"repayDate\":1758902400000,\"stage\":3},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1529,\"principal\":13173,\"repayDate\":1761494400000,\"stage\":4},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1402,\"principal\":13300,\"repayDate\":1764172800000,\"stage\":5},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1221,\"principal\":13481,\"repayDate\":1766764800000,\"stage\":6},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1079,\"principal\":13623,\"repayDate\":1769443200000,\"stage\":7},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":915,\"principal\":13787,\"repayDate\":1772121600000,\"stage\":8},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":603,\"principal\":14099,\"repayDate\":1774540800000,\"stage\":9}],\"totalInterest\":12318,\"totalPrincipal\":120000,\"useEquityUrl\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/activity/index_show.html?token=965a056fef***a6e944810e5\"},\"interest\":18672,\"normalTrialInfo\":{\"ratioYear\":0.3594,\"stagePlanInfoList\":[{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":2685,\"principal\":12723,\"repayDate\":1753545600000,\"stage\":1},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":2578,\"principal\":12830,\"repayDate\":1756224000000,\"stage\":2},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":2424,\"principal\":12984,\"repayDate\":1758902400000,\"stage\":3},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":2235,\"principal\":13173,\"repayDate\":1761494400000,\"stage\":4},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":2108,\"principal\":13300,\"repayDate\":1764172800000,\"stage\":5},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1927,\"principal\":13481,\"repayDate\":1766764800000,\"stage\":6},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1785,\"principal\":13623,\"repayDate\":1769443200000,\"stage\":7},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1621,\"principal\":13787,\"repayDate\":1772121600000,\"stage\":8},{\"componentList\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1309,\"principal\":14099,\"repayDate\":1774540800000,\"stage\":9}],\"totalInterest\":18672,\"totalPrincipal\":120000},\"principal\":120000,\"repaymentTot\":138672,\"stageAmount\":9,\"stagePlans\":[{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":2685,\"principal\":12723,\"repayDate\":\"20250727\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":2578,\"principal\":12830,\"repayDate\":\"20250827\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":2424,\"principal\":12984,\"repayDate\":\"20250927\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":2235,\"principal\":13173,\"repayDate\":\"20251027\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":2108,\"principal\":13300,\"repayDate\":\"20251127\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1927,\"principal\":13481,\"repayDate\":\"20251227\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1785,\"principal\":13623,\"repayDate\":\"20260127\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1621,\"principal\":13787,\"repayDate\":\"20260227\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1309,\"principal\":14099,\"repayDate\":\"20260327\",\"warrantyFee\":0}]}";
    public static final String case1_except_normal = "{\"annualFeeRate\":0.3594,\"equitySelected\":\"N\",\"principal\":120000,\"totalAmount\":138672,\"totalInterest\":18672,\"totalMerchantFee\":0,\"totalStage\":9,\"totalWarrantyFee\":0,\"trialStagePlans\":[{\"interest\":2685,\"merchantFee\":0,\"principal\":12723,\"repaymentDate\":1753545600000,\"stageNo\":1,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":2578,\"merchantFee\":0,\"principal\":12830,\"repaymentDate\":1756224000000,\"stageNo\":2,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":2424,\"merchantFee\":0,\"principal\":12984,\"repaymentDate\":1758902400000,\"stageNo\":3,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":2235,\"merchantFee\":0,\"principal\":13173,\"repaymentDate\":1761494400000,\"stageNo\":4,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":2108,\"merchantFee\":0,\"principal\":13300,\"repaymentDate\":1764172800000,\"stageNo\":5,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":1927,\"merchantFee\":0,\"principal\":13481,\"repaymentDate\":1766764800000,\"stageNo\":6,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":1785,\"merchantFee\":0,\"principal\":13623,\"repaymentDate\":1769443200000,\"stageNo\":7,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":1621,\"merchantFee\":0,\"principal\":13787,\"repaymentDate\":1772121600000,\"stageNo\":8,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":1309,\"merchantFee\":0,\"principal\":14099,\"repaymentDate\":1774540800000,\"stageNo\":9,\"totalAmount\":15408,\"warrantyFee\":0}]}";
    public static final String case1_except_actual = "{\"annualFeeRate\":0.2400,\"equitySelected\":\"Y\",\"ext\":{\"equityAmount\":14200,\"contractInfoList\":[{\"contractName\":\"会员服务协议\",\"url\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/agreement/vipContract.html?tplCode=TEMP1932735670753632256&token=t***en&channelNo=305&cmNo=&tenantCode=10012&_t=1750992207713\"},{\"contractName\":\"自动扣款协议\",\"url\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/agreement/vipContract.html?tplCode=TEMP1932737031956275200&token=t***en&channelNo=305&cmNo=&tenantCode=10012&_t=1750992207713\"},{\"contractName\":\"用户个人信息授权书\",\"url\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/agreement/vipContract.html?tplCode=TEMP1937397356865490944&token=t***en&channelNo=305&cmNo=&tenantCode=10012&_t=1750992207713\"}],\"useEquityUrl\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/activity/index_show.html?token=965a056fef***a6e944810e5\"},\"principal\":120000,\"totalAmount\":132318,\"totalInterest\":12318,\"totalMerchantFee\":0,\"totalStage\":9,\"totalWarrantyFee\":0,\"trialStagePlans\":[{\"interest\":1979,\"merchantFee\":0,\"principal\":12723,\"repaymentDate\":1753545600000,\"stageNo\":1,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":1872,\"merchantFee\":0,\"principal\":12830,\"repaymentDate\":1756224000000,\"stageNo\":2,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":1718,\"merchantFee\":0,\"principal\":12984,\"repaymentDate\":1758902400000,\"stageNo\":3,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":1529,\"merchantFee\":0,\"principal\":13173,\"repaymentDate\":1761494400000,\"stageNo\":4,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":1402,\"merchantFee\":0,\"principal\":13300,\"repaymentDate\":1764172800000,\"stageNo\":5,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":1221,\"merchantFee\":0,\"principal\":13481,\"repaymentDate\":1766764800000,\"stageNo\":6,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":1079,\"merchantFee\":0,\"principal\":13623,\"repaymentDate\":1769443200000,\"stageNo\":7,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":915,\"merchantFee\":0,\"principal\":13787,\"repaymentDate\":1772121600000,\"stageNo\":8,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":603,\"merchantFee\":0,\"principal\":14099,\"repaymentDate\":1774540800000,\"stageNo\":9,\"totalAmount\":14702,\"warrantyFee\":0}]}";


    public static final String case2_mock_resp = "{\"assetId\":\"ORANGEFUND\",\"customerIRR\":0.3594,\"equityTrialInfo\":{\"contractInfoList\":[{\"contractName\":\"会员服务协议\",\"url\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/agreement/vipContract.html?tplCode=TEMP1932735670753632256&token=t***en&channelNo=305&cmNo=&tenantCode=10012&_t=1750992207713\"},{\"contractName\":\"自动扣款协议\",\"url\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/agreement/vipContract.html?tplCode=TEMP1932737031956275200&token=t***en&channelNo=305&cmNo=&tenantCode=10012&_t=1750992207713\"},{\"contractName\":\"用户个人信息授权书\",\"url\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/agreement/vipContract.html?tplCode=TEMP1937397356865490944&token=t***en&channelNo=305&cmNo=&tenantCode=10012&_t=1750992207713\"}],\"equityAmount\":14200,\"equitySelected\":true,\"ratioYear\":0.24,\"stagePlanInfoList\":[{\"interest\":1979,\"principal\":12723,\"repayDate\":1753545600000,\"stage\":1},{\"interest\":1872,\"principal\":12830,\"repayDate\":1756224000000,\"stage\":2},{\"interest\":1718,\"principal\":12984,\"repayDate\":1758902400000,\"stage\":3},{\"interest\":1529,\"principal\":13173,\"repayDate\":1761494400000,\"stage\":4},{\"interest\":1402,\"principal\":13300,\"repayDate\":1764172800000,\"stage\":5},{\"interest\":1221,\"principal\":13481,\"repayDate\":1766764800000,\"stage\":6},{\"interest\":1079,\"principal\":13623,\"repayDate\":1769443200000,\"stage\":7},{\"interest\":915,\"principal\":13787,\"repayDate\":1772121600000,\"stage\":8},{\"interest\":603,\"principal\":14099,\"repayDate\":1774540800000,\"stage\":9}],\"totalInterest\":12318,\"totalPrincipal\":120000,\"useEquityUrl\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/activity/index_show.html?token=965a056fef***a6e944810e5\"},\"interest\":18672,\"normalTrialInfo\":{\"ratioYear\":0.3594,\"stagePlanInfoList\":[{\"interest\":2685,\"principal\":12723,\"repayDate\":1753545600000,\"stage\":1},{\"interest\":2578,\"principal\":12830,\"repayDate\":1756224000000,\"stage\":2},{\"interest\":2424,\"principal\":12984,\"repayDate\":1758902400000,\"stage\":3},{\"interest\":2235,\"principal\":13173,\"repayDate\":1761494400000,\"stage\":4},{\"interest\":2108,\"principal\":13300,\"repayDate\":1764172800000,\"stage\":5},{\"interest\":1927,\"principal\":13481,\"repayDate\":1766764800000,\"stage\":6},{\"interest\":1785,\"principal\":13623,\"repayDate\":1769443200000,\"stage\":7},{\"interest\":1621,\"principal\":13787,\"repayDate\":1772121600000,\"stage\":8},{\"interest\":1309,\"principal\":14099,\"repayDate\":1774540800000,\"stage\":9}],\"totalInterest\":18672,\"totalPrincipal\":120000},\"principal\":120000,\"repaymentTot\":138672,\"stageAmount\":9,\"stagePlans\":[{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":2685,\"principal\":12723,\"repayDate\":\"20250727\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":2578,\"principal\":12830,\"repayDate\":\"20250827\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":2424,\"principal\":12984,\"repayDate\":\"20250927\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":2235,\"principal\":13173,\"repayDate\":\"20251027\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":2108,\"principal\":13300,\"repayDate\":\"20251127\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1927,\"principal\":13481,\"repayDate\":\"20251227\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1785,\"principal\":13623,\"repayDate\":\"20260127\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1621,\"principal\":13787,\"repayDate\":\"20260227\",\"warrantyFee\":0},{\"amount\":15408,\"components\":[{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"}],\"interest\":1309,\"principal\":14099,\"repayDate\":\"20260327\",\"warrantyFee\":0}]}";
    public static final String case2_except_normal = "{\"annualFeeRate\":0.3594,\"equitySelected\":\"N\",\"principal\":120000,\"totalAmount\":138672,\"totalInterest\":18672,\"totalMerchantFee\":0,\"totalStage\":9,\"totalWarrantyFee\":0,\"trialStagePlans\":[{\"interest\":2685,\"merchantFee\":0,\"principal\":12723,\"repaymentDate\":1753545600000,\"stageNo\":1,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":2578,\"merchantFee\":0,\"principal\":12830,\"repaymentDate\":1756224000000,\"stageNo\":2,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":2424,\"merchantFee\":0,\"principal\":12984,\"repaymentDate\":1758902400000,\"stageNo\":3,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":2235,\"merchantFee\":0,\"principal\":13173,\"repaymentDate\":1761494400000,\"stageNo\":4,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":2108,\"merchantFee\":0,\"principal\":13300,\"repaymentDate\":1764172800000,\"stageNo\":5,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":1927,\"merchantFee\":0,\"principal\":13481,\"repaymentDate\":1766764800000,\"stageNo\":6,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":1785,\"merchantFee\":0,\"principal\":13623,\"repaymentDate\":1769443200000,\"stageNo\":7,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":1621,\"merchantFee\":0,\"principal\":13787,\"repaymentDate\":1772121600000,\"stageNo\":8,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":1309,\"merchantFee\":0,\"principal\":14099,\"repaymentDate\":1774540800000,\"stageNo\":9,\"totalAmount\":15408,\"warrantyFee\":0}]}";
    public static final String case2_except_actual = "{\"annualFeeRate\":0.2400,\"equitySelected\":\"Y\",\"ext\":{\"equityAmount\":14200,\"contractInfoList\":[{\"contractName\":\"会员服务协议\",\"url\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/agreement/vipContract.html?tplCode=TEMP1932735670753632256&token=t***en&channelNo=305&cmNo=&tenantCode=10012&_t=1750992207713\"},{\"contractName\":\"自动扣款协议\",\"url\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/agreement/vipContract.html?tplCode=TEMP1932737031956275200&token=t***en&channelNo=305&cmNo=&tenantCode=10012&_t=1750992207713\"},{\"contractName\":\"用户个人信息授权书\",\"url\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/agreement/vipContract.html?tplCode=TEMP1937397356865490944&token=t***en&channelNo=305&cmNo=&tenantCode=10012&_t=1750992207713\"}],\"useEquityUrl\":\"https://lt-hl-vip.jzhlkj.com.cn/webapp/activity/index_show.html?token=965a056fef***a6e944810e5\"},\"principal\":120000,\"totalAmount\":132318,\"totalInterest\":12318,\"totalMerchantFee\":0,\"totalStage\":9,\"totalWarrantyFee\":0,\"trialStagePlans\":[{\"interest\":1979,\"merchantFee\":0,\"principal\":12723,\"repaymentDate\":1753545600000,\"stageNo\":1,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":1872,\"merchantFee\":0,\"principal\":12830,\"repaymentDate\":1756224000000,\"stageNo\":2,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":1718,\"merchantFee\":0,\"principal\":12984,\"repaymentDate\":1758902400000,\"stageNo\":3,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":1529,\"merchantFee\":0,\"principal\":13173,\"repaymentDate\":1761494400000,\"stageNo\":4,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":1402,\"merchantFee\":0,\"principal\":13300,\"repaymentDate\":1764172800000,\"stageNo\":5,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":1221,\"merchantFee\":0,\"principal\":13481,\"repaymentDate\":1766764800000,\"stageNo\":6,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":1079,\"merchantFee\":0,\"principal\":13623,\"repaymentDate\":1769443200000,\"stageNo\":7,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":915,\"merchantFee\":0,\"principal\":13787,\"repaymentDate\":1772121600000,\"stageNo\":8,\"totalAmount\":14702,\"warrantyFee\":0},{\"interest\":603,\"merchantFee\":0,\"principal\":14099,\"repaymentDate\":1774540800000,\"stageNo\":9,\"totalAmount\":14702,\"warrantyFee\":0}]}";


    @Override
    public void initData() {

    }


    @Test
    public void calcProcess(){
        // 有保费
        lightTrialCheck(case1_mock_resp,case1_except_normal,case1_except_actual);
        // 无保费
        lightTrialCheck(case2_mock_resp,case2_except_normal,case2_except_actual);
    }

    private void lightTrialCheck(String case1_mock_resp,String case1_except_normal,String case1_except_actual) {
        Mockito.when(
                bankGateWayClient.queryStageOrderTrialInfo((StageOrderTrialReq) Mockito.any())
        ).thenReturn(JSONObject.parseObject(case1_mock_resp, StageOrderTrialResp.class));
        BizFlowTask bizFlowTask = new NewBizFlowTask();
        LoanTrialLightAssetContext loanTrialLightAssetContext = LoanTrialLightAssetContext.builder()
                .loanTrialLightAssetBo(JSONObject.parseObject("{\n" +
                        "\t\"assetId\": \"WLSKFUND\",\n" +
                        "\t\"bank\": \"WLSKFUND\",\n" +
                        "\t\"lendDate\": 1626924480506,\n" +
                        "\t\"principal\": 50000,\n" +
                        "\t\"totalStage\": 3,\n" +
                        "\t\"uid\": \"cbc4f835-7643-4f3c-8826-812bec161cae\",\n" +
                        "\t\"lendTrialScene\":\"PRE_LOAN\"\n" +
                        "}", LoanTrialLightAssetBo.class))
                .build();


        bizFlowTask.setRequestParam(loanTrialLightAssetContext);
        ProcessInfo processInfo = new ProcessInfo<LoanTrialLightAssetContext>();
        BizflowProcessContext<LoanTrialLightAssetContext> bizflowProcessContext = BizflowProcessContext.builder()
                .bizFlowTask(bizFlowTask)
                .processInfo(processInfo)
                .build();
        bizflowProcessContext.getProcessInfo().setFacts(Maps.newHashMap());

        lendBizFlowLightAssetCalcProcess.process(bizflowProcessContext);
        List<TrialPlanLightAssetDetail> actualAssetDetails = bizflowProcessContext.getRequestParam().getLightAssetDetailList();
        List<TrialPlanLightAssetDetail> exceptAssetDetails = JSONObject.parseArray("[{\"interest\":2685,\"merchantFee\":0,\"principal\":12723,\"repaymentDate\":1753545600000,\"stageNo\":1,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":2578,\"merchantFee\":0,\"principal\":12830,\"repaymentDate\":1756224000000,\"stageNo\":2,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":2424,\"merchantFee\":0,\"principal\":12984,\"repaymentDate\":1758902400000,\"stageNo\":3,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":2235,\"merchantFee\":0,\"principal\":13173,\"repaymentDate\":1761494400000,\"stageNo\":4,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":2108,\"merchantFee\":0,\"principal\":13300,\"repaymentDate\":1764172800000,\"stageNo\":5,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":1927,\"merchantFee\":0,\"principal\":13481,\"repaymentDate\":1766764800000,\"stageNo\":6,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":1785,\"merchantFee\":0,\"principal\":13623,\"repaymentDate\":1769443200000,\"stageNo\":7,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":1621,\"merchantFee\":0,\"principal\":13787,\"repaymentDate\":1772121600000,\"stageNo\":8,\"totalAmount\":15408,\"warrantyFee\":0},{\"interest\":1309,\"merchantFee\":0,\"principal\":14099,\"repaymentDate\":1774540800000,\"stageNo\":9,\"totalAmount\":15408,\"warrantyFee\":0}]", TrialPlanLightAssetDetail.class);

        exceptAssetDetails.forEach(exceptAssetDetail -> actualAssetDetails.forEach(actualAssetDetail -> {
            if(exceptAssetDetail.getStageNo().equals(actualAssetDetail.getStageNo())){
                check(exceptAssetDetail, actualAssetDetail);
            }
        }));

        LightAssetTrialLoanInfo actualNormalTrial = bizflowProcessContext.getRequestParam().getNormalTrial();
        LightAssetTrialLoanInfo exceptNormalTrial = JSONObject.parseObject(case1_except_normal, LightAssetTrialLoanInfo.class);
        check(exceptNormalTrial, actualNormalTrial);

        LightAssetTrialLoanInfo actualEquityTrial = bizflowProcessContext.getRequestParam().getEquityTrial();
        LightAssetTrialLoanInfo exceptEquityTrial = JSONObject.parseObject(case1_except_actual, LightAssetTrialLoanInfo.class);
        check(exceptEquityTrial, actualEquityTrial);
    }

//    public void check(Object target, Object result) {
//        List<String> ignoreField = Lists.newArrayList("totalAmount", "originalTotalAmount", "totalCutInterestRates", "cutInterestRates", "lendDays");
//        Field[] fields = target.getClass().getDeclaredFields();
//        Arrays.stream(fields).forEach(e -> {
//            if (!ignoreField.contains(e.getName())) {
//                Field t = ReflectionUtils.findField(target.getClass(), e.getName());
//                assert t != null;
//                ReflectionUtils.makeAccessible(t);
//                Object targetObj = ReflectionUtils.getField(t, target);
//                if (e.getType().equals(Integer.class)) {
//                    Integer tInteger = IntegerUtil.nullToZeroInt((Integer) targetObj);
//                    Integer sInteger = IntegerUtil.nullToZeroInt((Integer) ReflectionUtils.getField(t, result));
//                    Assert.assertTrue(e.getName() + "，target：" + tInteger + "，result：" + sInteger, Math.abs(tInteger - sInteger) <= 1);
//                } else if (e.getType().equals(BigDecimal.class)) {
//                    BigDecimal tBigDecimal = (BigDecimal) targetObj;
//                    if (tBigDecimal != null) {
//                        BigDecimal sBigDecimal = (BigDecimal) ReflectionUtils.getField(t, result);
//                        assert sBigDecimal != null;
//                        Assert.assertTrue(e.getName() + "，target：" + tBigDecimal + "，result：" + sBigDecimal, tBigDecimal.subtract(sBigDecimal).abs().doubleValue() >= 0);
//                    }
//                } else if (e.getType().equals(Date.class)) {
//                    Date tDate = (Date) targetObj;
//                    if (tDate != null) {
//                        Date sDate = (Date) ReflectionUtils.getField(t, result);
//                        assert sDate != null;
//                        Assert.assertTrue(e.getName() + "，target：" + DateUtil.conver2Str(tDate) + "，result：" + DateUtil.conver2Str(sDate), Math.abs(DateUtil.getDaysBetween(sDate, tDate)) <= 0);
//                    }
//                }
//            }
//        });
//    }

}
