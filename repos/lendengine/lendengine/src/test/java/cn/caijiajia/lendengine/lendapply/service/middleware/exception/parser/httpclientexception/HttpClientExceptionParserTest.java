package cn.caijiajia.lendengine.lendapply.service.middleware.exception.parser.httpclientexception;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.lendengine.lendapply.service.bizcommon.lendstatusdesc.util.LendDescUtils;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.tradecommon.dto.RpcExceptionMsgBody;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Test;

/**
 * @author limingliang
 */
@Slf4j
public class HttpClientExceptionParserTest {

    @Test
    public void testParseDesc() {
        RpcExceptionMsgBody rpcExceptionMsgBody = new RpcExceptionMsgBody();
        generalAssert("API --- 无异常描述", rpcExceptionMsgBody);

        rpcExceptionMsgBody.setHttpOutUrl("http://172.19.173.250:8080/test1/test2");
        generalAssert("test1|test2 --- 无异常描述", rpcExceptionMsgBody);

        rpcExceptionMsgBody.setMessage("测试用文本");
        generalAssert("test1|test2 --- 测试用文本", rpcExceptionMsgBody);

        rpcExceptionMsgBody.setHttpOutUrl("http://172.19.173.250:8080/schedulerplus/logResult");
        generalAssert("schedulerplus|logResult", rpcExceptionMsgBody);

        rpcExceptionMsgBody.setHttpOutUrl("http://172.19.171.30:8080/securityservice/kms/credentials/getAll");
        generalAssert("securityservice|kms|credentials|getAll", rpcExceptionMsgBody);

        rpcExceptionMsgBody.setHttpOutUrl("http://172.19.171.160:8080/card/cards/36e0f268-dbd5-45ad-90ff-44c82ce707e1");
        generalAssert("card|cards", rpcExceptionMsgBody);

        rpcExceptionMsgBody.setHttpOutUrl("http://172.19.171.160:8080/card/test/lml/36e0f268-dbd5-45ad-90ff-44c82ce707e1");
        generalAssert("card|test|lml", rpcExceptionMsgBody);

        rpcExceptionMsgBody.setHttpOutUrl("http://172.19.173.184:8080/raisecredit/getAuditStatus?uid=7a794609-04fc-4a43-a01c-1ca1948f4781");
        generalAssert("raisecredit|getAuditStatus", rpcExceptionMsgBody);

        rpcExceptionMsgBody.setHttpOutUrl("http://172.19.173.184:8080/riskaccountengine/7a794609-04fc-4a43-a01c-1ca1948f4781");
        generalAssert("riskaccountengine|7a794609-04fc-4a43-a01c-1ca1948f4781", rpcExceptionMsgBody);

        rpcExceptionMsgBody.setHttpOutUrl("http://172.19.173.184:8080/riskaccountengine/confirmDeductAvailableLimit/7a794609-04fc-4a43-a01c-1ca1948f4781");
        generalAssert("riskaccountengine|confirmDeductAvailableLimit", rpcExceptionMsgBody);

        rpcExceptionMsgBody.setHttpOutUrl("http://172.19.173.184:8080/riskaccountengine/confirmDeductAvailableLimit/test/7a794609-04fc-4a43-a01c-1ca1948f4781");
        generalAssert("riskaccountengine|confirmDeductAvailableLimit", rpcExceptionMsgBody);

        rpcExceptionMsgBody.setHttpOutUrl("http://172.19.173.184:8080/riskaccountengine/cancelDeductAvailableLimit/lml-lendConfirm-2021-12-30-008");
        generalAssert("riskaccountengine|cancelDeductAvailableLimit", rpcExceptionMsgBody);

        rpcExceptionMsgBody.setHttpOutUrl("http://172.19.173.184:8080/test/riskaccountengine/confirmDeductAvailableLimit/test/7a794609-04fc-4a43-a01c-1ca1948f4781");
        generalAssert("test|riskaccountengine|confirmDeductAvailableLimit|test|7a794609-04fc-4a43-a01c-1ca1948f4781", rpcExceptionMsgBody);
    }

    @Test
    public void testCreateOfHttpClientException() {
        RpcExceptionMsgBody rpcExceptionMsgBody;

        HttpClientException exception = new HttpClientException(422, new ErrorResponse(), "http://172.19.171.30:8080/securityservice/kms/credentials/getAll", "");
        rpcExceptionMsgBody = HttpClientExceptionParser.createOfHttpClientException(exception);
        assertBody("securityservice|kms|credentials|getAll", rpcExceptionMsgBody);
    }

    @Test
    public void testCreateOfHttpClientExceptionMsg() {
        RpcExceptionMsgBody rpcExceptionMsgBody;

        String errorMsg1 = "{\"code\":31006,\"developerMessage\":\"{\\\"code\\\":31006,\\\"errorLevel\\\":\\\"1\\\",\\\"message\\\":\\\"路由版本不存在\\\",\\\"status\\\":422}\",\"requestId\":\"7EBD5375-0CA8-4406-911A-B9D5BDB78D67.M.3.1\",\"httpOutUrl\":\"http://10.1.159.2:8080/realrisk/user/codes/validation\",\"message\":\"路由版本不存在\",\"requestApi\":\"lendengine.LendController.confirmLend(..)\",\"status\":422,\"errorLevel\":\"1\"}";
        rpcExceptionMsgBody = HttpClientExceptionParser.createOfHttpClientException(errorMsg1);
        assertBody("realrisk|user|codes|validation", rpcExceptionMsgBody);
        RpcExceptionMsgBody rpcExceptionMsgBody2 = HttpClientExceptionParser.createOfHttpClientException(rpcExceptionMsgBody.getParsedDesc());
        check(rpcExceptionMsgBody2, rpcExceptionMsgBody);

        String errorMsg2 = "{\"code\":1004,\"developerMessage\":\"{\\\"timestamp\\\":1638430416377,\\\"status\\\":500,\\\"error\\\":\\\"Internal Server Error\\\",\\\"message\\\":\\\"Error creating bean with name 'sqlSessionFactory0': Singleton bean creation not allowed while singletons of this factory are in destruction (Do not request a bean from a BeanFactory in a destroy method implementation!)\\\",\\\"path\\\":\\\"/decisionflow/decisionRoute\\\"}\",\"requestId\":\"1b1d88bd-ff20-45cd-979d-d14644628b08.M.3.1\",\"httpOutUrl\":\"http://10.1.165.243:8080/realrisk/user/codes/validation\",\"message\":\"Error creating bean with name 'sqlSessionFactory0': Singleton bean creation not allowed while singletons of this factory are in destruction (Do not request a bean from a BeanFactory in a destroy method implementation!)\",\"requestApi\":\"lendengine.LendController.confirmLend(..)\",\"status\":500}";
        rpcExceptionMsgBody = HttpClientExceptionParser.createOfHttpClientException(errorMsg2);
        assertBody("realrisk|user|codes|validation", rpcExceptionMsgBody);
        rpcExceptionMsgBody2 = HttpClientExceptionParser.createOfHttpClientException(rpcExceptionMsgBody.getParsedDesc());
        check(rpcExceptionMsgBody2, rpcExceptionMsgBody);
    }

    private void check(RpcExceptionMsgBody rpcExceptionMsgBody2, RpcExceptionMsgBody rpcExceptionMsgBody) {
        Assert.assertNotNull(rpcExceptionMsgBody2.getMessage());
        Assert.assertNotNull(rpcExceptionMsgBody2.getHttpOutUrl());
        Assert.assertNotNull(rpcExceptionMsgBody2.getParsedDesc());
        Assert.assertEquals(rpcExceptionMsgBody.getParsedDesc(), rpcExceptionMsgBody2.getParsedDesc());
    }

    private void generalAssert(String expect, RpcExceptionMsgBody rpcExceptionMsgBody) {
        Assert.assertNotNull("单元测试", rpcExceptionMsgBody);
        HttpClientExceptionParser.parseDesc(rpcExceptionMsgBody);
        assertBody(expect, rpcExceptionMsgBody);
    }

    private void assertBody(String expect, RpcExceptionMsgBody rpcExceptionMsgBody) {
        Assert.assertNotNull("单元测试", rpcExceptionMsgBody);
        Assert.assertNotNull("单元测试", rpcExceptionMsgBody.getParsedDesc());
        log.info("\nExpected: " + expect + "\nActual: " + rpcExceptionMsgBody.getParsedDesc() + "\n");
        Assert.assertTrue("Expected: " + expect + "\nActual: " + rpcExceptionMsgBody.getParsedDesc(), StringUtils.startsWith(StringUtils.removeStart(rpcExceptionMsgBody.getParsedDesc(), LendDescUtils.rpcPrefix()), expect));
    }
}
