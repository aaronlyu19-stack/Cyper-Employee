package cn.caijiajia.feecalculator.service.v2.loantrial;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Test;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/10/9 5:10 PM
 */
public class LoanTrialLightAssetServiceTest {

    @Test
    public void test1() {
        BizflowResp bizFlowResp = JSONObject.parseObject("{\"bizKey\":\"PF-20210817162436\",\"bizSerial\":\"03ff40bc-d982-4819-b4fc-b19b4767ed33\",\"code\":1000,\"facts\":{\"dayOfYear\":\"20251009\",\"businessId\":\"03ff40bc-d982-4819-b4fc-b19b4767ed33\",\"currentDate\":\"2025-10-09\",\"extendedVersion\":\"null\",\"iv\":\"null\",\"currentTime\":\"15:43:00\",\"uid\":\"123discou\",\"_traceId\":\"25bd42afe9a6841e\",\"weekDay\":\"4\",\"hourOfDay\":\"15\",\"remoteAddr\":\"0:0:0:0:0:0:0:1\"},\"message\":\"{\\\"code\\\":1008,\\\"developerMessage\\\":\\\"{\\\\\\\"code\\\\\\\":1008,\\\\\\\"errorLevel\\\\\\\":\\\\\\\"1\\\\\\\",\\\\\\\"message\\\\\\\":\\\\\\\"试算失败\\\\\\\",\\\\\\\"status\\\\\\\":422}\\\",\\\"requestId\\\":\\\"4e5b5e09-a579-4bcd-ac27-8275832f0168.W\\\",\\\"httpOutUrl\\\":\\\"http://fundcoree.apps01.ali-bj-sit03.shuheo.net/fundcoree/queryStageOrderTrialInfo\\\",\\\"message\\\":\\\"试算失败\\\",\\\"requestApi\\\":\\\"feecalculator.LoanTrialController.lightLoanTrial(..)\\\",\\\"status\\\":422,\\\"errorLevel\\\":\\\"1\\\"}\",\"nextHandleTime\":1759995840804,\"requestParam\":{\"loanTrialLightAssetBo\":{\"assetId\":\"XHQB\",\"bank\":\"XHQB\",\"lendDate\":1626883200000,\"lendTrialScene\":\"PRE_LOAN1\",\"principal\":5880000,\"totalStage\":6,\"uid\":\"cbc4f835-7643-4f3c-8826-812bec161cae\"}},\"result\":\"ERROR\",\"times\":691,\"versionNo\":\"4\"}", BizflowResp.class);
        JSONObject errMsg = JSONObject.parseObject(bizFlowResp.getMessage());
        errMsg.put("bizKey", bizFlowResp.getBizKey());
        errMsg.put("bizSerial", bizFlowResp.getBizSerial());
        System.out.println(errMsg);
        Assert.assertEquals(1008, (int) errMsg.getInteger("code"));
        Assert.assertEquals("试算失败",errMsg.getString("message"));
    }
    @Test
    public void test2() {
        // 模拟最终http响应
        JSONObject errMsg = JSONObject.parseObject("{\"code\":1000000,\"errorLevel\":\"1\",\"message\":\"{\\\"code\\\":1008,\\\"developerMessage\\\":\\\"{\\\\\\\"code\\\\\\\":1008,\\\\\\\"errorLevel\\\\\\\":\\\\\\\"1\\\\\\\",\\\\\\\"message\\\\\\\":\\\\\\\"试算失败\\\\\\\",\\\\\\\"status\\\\\\\":422}\\\",\\\"requestId\\\":\\\"e011a7bd-e594-4af0-ad40-73766a94f49c.W\\\",\\\"bizKey\\\":\\\"PF-20210817162436\\\",\\\"httpOutUrl\\\":\\\"http://fundcoree.apps01.ali-bj-sit03.shuheo.net/fundcoree/queryStageOrderTrialInfo\\\",\\\"bizSerial\\\":\\\"72834baf-a9e1-4876-915a-625ec8519ecd\\\",\\\"message\\\":\\\"试算失败\\\",\\\"requestApi\\\":\\\"feecalculator.LoanTrialController.lightLoanTrial(..)\\\",\\\"status\\\":422,\\\"errorLevel\\\":\\\"1\\\"}\",\"status\":422}");
        JSONObject jsonObject = errMsg.getJSONObject("message");
        System.out.println(jsonObject);
        Assert.assertEquals(1000000, (int) errMsg.getInteger("code")); // 算费code
        Assert.assertEquals(1008, (int) jsonObject.getInteger("code")); // 外部code
        Assert.assertEquals("试算失败",jsonObject.getString("message"));
    }

}