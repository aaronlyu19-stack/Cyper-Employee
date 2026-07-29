package cn.caijiajia.loancore.component.service;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.component.ConfigMockUtil;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeInputBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeGenerateService;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.springframework.data.util.Pair;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/23 2:55 PM
 */
public class LoanCodeGenerateServiceTest extends BaseTestWithoutSpring {

    @InjectMocks
    private LoanCodeGenerateService generateService;

    /**
     * 账务码验证case
     * key: 入参路径
     * val: 事件类型
     */
    public static final Map<Integer, Pair<String, LoanEventEnum>> ACCOUNTING_CODE_CASE = Maps.newHashMap();

    static {
        // 放款入账事件，2期，本金、利息，无券，无调整金额
        ACCOUNTING_CODE_CASE.put(1, Pair.of("loanCode/case/case1", LoanEventEnum.CREATION));
        // 调账事件，本金调增、利息调减
        ACCOUNTING_CODE_CASE.put(2, Pair.of("loanCode/case/case2", LoanEventEnum.ADJUST));
        // 放款入账事件，2期，本金、利息、担保费，券优惠首期利息、第二期保费，无调整金额
        ACCOUNTING_CODE_CASE.put(3,  Pair.of("loanCode/case/case3", LoanEventEnum.CREATION));
        // 还款入账事件，2期，本金、利息、担保费，放款时第二期利息、保费存在优惠；本次还款，第一期利息同时存在优惠、调整，保费通过优惠全部减免，无还款。第二期利息调增，保费再次进行券优惠
        ACCOUNTING_CODE_CASE.put(4,  Pair.of("loanCode/case/case4", LoanEventEnum.REPAY));
    }

    @Test
    public void loanCodeBatchTest() {
        ACCOUNTING_CODE_CASE.values().forEach(e-> loanCodeCheck(e.getFirst(), e.getSecond()));
    }
    @Test
    public void loanCodeTest() {
        final int caseNo = 3;
        Pair<String, LoanEventEnum> pair = ACCOUNTING_CODE_CASE.get(caseNo);
        String path = pair.getFirst();
        LoanEventEnum loanEventEnum = pair.getSecond();
        LoanCodeInputBO inputBO = buildLoanCodeInputBO(path, loanEventEnum);
        List<LoanCodeDO> actualCodes = generateService.loanCode(inputBO);
        checkLoanCode(actualCodes, path);
    }

    private LoanCodeInputBO buildLoanCodeInputBO(String fileName, LoanEventEnum eventEnum) {
        LoanCodeInputBO inputBO = new LoanCodeInputBO();
        inputBO.setBizSerial("bizSerial");
        inputBO.setUid("uid");
        inputBO.setTransDate(LocalDateTime.now());
        inputBO.setIncomeDate(LocalDateTime.now());
        LoanChangeBO loanChangeBO = readFile(fileName, LoanChangeBO.class);
        inputBO.setLoanChangeBO(loanChangeBO);
        inputBO.setLoanEventEnum(eventEnum);
        LoanEventMappingConfig mappingConfig = ConfigMockUtil.mockEventMappingConfig().get(eventEnum);
        inputBO.setLoanEventMappingConfig(mappingConfig);
        Map<String, List<LoanCodeConfigDO>> codeConfigMap = ConfigMockUtil.mockCodeConfig();
        inputBO.setLoanCodeConfigMap(codeConfigMap);
        return inputBO;
    }

    private void checkLoanCode(List<LoanCodeDO> actualCodeList, String exceptPath) {
        List<LoanCodeDO> expectCodeList = readFileList(exceptPath + "_resp", LoanCodeDO.class);
        try {
            Assert.assertEquals(expectCodeList.size(), actualCodeList.size());
            expectCodeList.forEach(exceptCode -> {
                LoanCodeDO actual = findByCode(actualCodeList, exceptCode);
                Assert.assertEquals(exceptCode.getLoanCodeName()+","+exceptCode.getLoanCode(), exceptCode.getAmount(), actual.getAmount());
                Assert.assertEquals(exceptCode.getLoanCodeName()+","+exceptCode.getLoanCode(), exceptCode.getBillCutDayExceedStatus(), actual.getBillCutDayExceedStatus());
                Assert.assertEquals(exceptCode.getLoanCodeName()+","+exceptCode.getLoanCode(), exceptCode.getLoanCodeName(), actual.getLoanCodeName());
                Assert.assertEquals(exceptCode.getLoanCodeName()+","+exceptCode.getLoanCode(), exceptCode.getCompensatedStatus(), actual.getCompensatedStatus());
                Assert.assertEquals(exceptCode.getLoanCodeName()+","+exceptCode.getLoanCode(), exceptCode.getOutAccountStatus(), actual.getOutAccountStatus());
            });
        } catch (Throwable e) {
            System.out.println("验证异常,本次结果：" + JSONObject.toJSONString(actualCodeList) + ";期望结果：" + JSONObject.toJSONString(expectCodeList));
            throw new RuntimeException("验证异常：" + exceptPath, e);
        }
    }

    private static LoanCodeDO findByCode(List<LoanCodeDO> actualCodes, LoanCodeDO exceptCode) {
        Optional<LoanCodeDO> actualOpt = actualCodes.stream()
                .filter(actualCode -> {
                    if (exceptCode.getUid().equals(actualCode.getUid())
                            && exceptCode.getLoanCode().equals(actualCode.getLoanCode())
                            && exceptCode.getBalanceComponent().equals(actualCode.getBalanceComponent())) {
                        if (StringUtils.isNotBlank(exceptCode.getTermId())) {
                            return exceptCode.getTermId().equals(actualCode.getTermId());
                        }
                        if (StringUtils.isNotBlank(exceptCode.getBillNo())) {
                            return exceptCode.getBillNo().equals(actualCode.getBillNo());
                        }
                    }
                    return false;
                }).findFirst();
        Assert.assertTrue(actualOpt.isPresent());
        return actualOpt.get();
    }

    private void loanCodeCheck(String path, LoanEventEnum loanEventEnum) {
        LoanCodeInputBO inputBO = buildLoanCodeInputBO(path, loanEventEnum);
        List<LoanCodeDO> actualCodes = generateService.loanCode(inputBO);
        checkLoanCode(actualCodes, path);
    }

}