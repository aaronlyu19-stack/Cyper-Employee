package cn.caijiajia.loancore.component.service.lend;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.req.LendTrialReq;
import cn.caijiajia.loancore.common.resp.LendTrialResp;
import cn.caijiajia.loancore.common.resp.LoanTrial;
import cn.caijiajia.loancore.common.resp.TermTrial;
import cn.caijiajia.loancore.component.ConfigMockUtil;
import cn.caijiajia.loancore.component.base.BaseBeanMock;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.config.ProcessorConfig;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.mapper.LendMapper;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.lend.context.LendTrialContext;
import cn.caijiajia.loancore.function.enums.processor.lend.LendTrialProcessorType;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.AccountDTO;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.Data;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/10/9 8:03 PM
 */
public class LendTrialTestV2 extends BaseTestWithoutSpring {
    @Mock
    private ParameterGatewayProxy parameterGatewayProxy;
    @Mock
    private AccountRepositoryProxy accountRepositoryProxy;
    @Mock
    private ProcessorChain lendTrialProcessorChain;
    @Mock
    private ConfigsProxy configs;

    /**
     * 借款试算验证case
     * key: 用例编号
     * val: 入参路径,配置路径
     */
    private static final Map<Integer, MockPath> LEND_TRIAL_CASE = Maps.newHashMap();

    static {
        // 常规场景，利息10.99% 3期 等额本息 无调整无优惠
        LEND_TRIAL_CASE.put(1, new MockPath("case1","lend/config/config1.json"));
        // 账期制回灌首期还款日 6期
        LEND_TRIAL_CASE.put(2, new MockPath("stmt_recharge_first", "stmt_recharge_first_resp","stmt_recharge_first_account","lend/config/config2_stmt.json"));
        // 账期制常规场景，借款日7.1出账日5 还款日10 7-10
        LEND_TRIAL_CASE.put(3, new MockPath("stmt01", "stmt01_resp", "stmt01_account", "lend/config/config2_stmt.json"));
        // 账期制常规场景，借款日7.5出账日5 还款日10 8-10
        LEND_TRIAL_CASE.put(4, new MockPath("stmt02", "stmt02_resp", "stmt01_account", "lend/config/config2_stmt.json"));
        // 账期制常规场景，借款日7.6出账日5 还款日10 8-10
        LEND_TRIAL_CASE.put(5, new MockPath("stmt03", "stmt03_resp", "stmt01_account", "lend/config/config2_stmt.json"));
        // 账期制常规场景，借款日7.1出账日10 还款日5 8.5
        LEND_TRIAL_CASE.put(6, new MockPath("stmt01", "stmt01_2_resp", "stmt02_account", "lend/config/config2_stmt.json"));
        // 账期制常规场景，借款日7.11出账日10 还款日5 9.5
        LEND_TRIAL_CASE.put(7, new MockPath("stmt04", "stmt04_resp", "stmt02_account", "lend/config/config2_stmt.json"));

        // 借款日7.30，还款日25 月末调整按日计息
        LEND_TRIAL_CASE.put(8, new MockPath("case2","case2_resp","case1_account","lend/config/config1.json"));

    }

    @Test
    public void testAllLendTrial() {
        boolean allPass = true;
        for (Map.Entry<Integer, MockPath> entry : LEND_TRIAL_CASE.entrySet()) {
            MockPath mockPath = entry.getValue();
            try {
                checkTrial(mockPath);
                System.out.println("校验通过，" + entry.getKey());
            } catch (Throwable e) {
                System.out.printf("校验异常，" + entry.getKey() + ",path：%s，msg:【%s】%n", mockPath.getCaseKey(), e.getMessage());
                allPass = false;
            }
        }
        Assert.assertTrue(allPass);
    }

    @Test
    public void testLendTrial() {
        int key = 2;
        MockPath mockPath = LEND_TRIAL_CASE.get(key);
        checkTrial(mockPath);
    }
    @Override
    public void initData() {
        ProcessorConfig processorConfig = BaseBeanMock.mockProcessorConfig("config-processor.properties");
        lendTrialProcessorChain = BaseBeanMock.mockLendTrialProcessorChain(configs, processorConfig, parameterGatewayProxy, accountRepositoryProxy);
    }

    protected <T> T readLendCaseFile(String fileName, Class<T> clz) {
        return JSONObject.parseObject(readFile(getCasePath(fileName)), clz);
    }

    private String getCasePath(String caseKey) {
        return "lend/case/" + caseKey;
    }


    private void checkTrial(MockPath mockPath) {
        mock(mockPath);

        LendTrialReq req = readLendCaseFile(mockPath.getCaseKey() + "_req", LendTrialReq.class);
        LoanBO loanBO = LendMapper.INSTANCE.convertLendTrialContext(req);
        LendTrialContext context = new LendTrialContext();
        context.setLoan(loanBO);
        lendTrialProcessorChain.doProcess(context, LendTrialProcessorType.getProcessorList());
        checkTrialResp(mockPath.getResp(), context.getResult());
    }

    private void mock(MockPath mockPath) {
        LendConfig lendConfig = readFile(mockPath.getLendConfig(), LendConfig.class);
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenReturn(lendConfig);

        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());

        AccountDTO accountDTO = readLendCaseFile(mockPath.getAccountDTO(), AccountDTO.class);
        Mockito.when(accountRepositoryProxy.queryAccount(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(accountDTO);
    }

    private void checkTrialResp(String respPath, LendTrialResp actualResp) {
        LendTrialResp exceptResp = readLendCaseFile(respPath, LendTrialResp.class);
        try {
            checkTrialResp(exceptResp.getLoan(), actualResp.getLoan());
        } catch (Throwable e) {
            System.out.println("exceptResp:" + JSONObject.toJSONString(exceptResp));
            System.out.println("actualResp:" + JSONObject.toJSONString(actualResp));
            throw e;
        }
    }

    private void checkTrialResp(LoanTrial exceptLoan, LoanTrial actualLoan) {
        check(exceptLoan, actualLoan);
        exceptLoan.getTermList().forEach(expectTerm -> {
            TermTrial actualTerm = actualLoan.getTermList().stream().filter(e -> e.getTermNo().equals(expectTerm.getTermNo())).findFirst().orElseThrow(RuntimeException::new);
            check(expectTerm, actualTerm);
        });
    }

}


@Data
class MockPath{
    private String caseKey;

    private String accountDTO;

    private String lendConfig;

    private String resp;

    public MockPath(String caseKey,String lendConfig){
        this.caseKey = caseKey;
        this.accountDTO = caseKey + "_account";
        this.resp = caseKey + "_resp";
        this.lendConfig = lendConfig;
    }

    public MockPath(String caseKey, String resp, String accountDTO, String lendConfig) {
        this.caseKey= caseKey;
        this.resp = resp;
        this.accountDTO = accountDTO;
        this.lendConfig = lendConfig;
    }
}
