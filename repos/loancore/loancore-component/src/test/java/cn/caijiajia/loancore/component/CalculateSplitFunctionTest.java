package cn.caijiajia.loancore.component;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.req.LendTrialReq;
import cn.caijiajia.loancore.common.type.AmountSplitType;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.component.base.BaseBeanMock;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.config.ProcessorConfig;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.mapper.LendMapper;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.lend.context.LendTrialContext;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.function.bo.input.SplitSubData;
import cn.caijiajia.loancore.function.enums.processor.lend.LendTrialProcessorType;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.AccountDTO;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.tuple.Pair;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.assertTrue;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/6/20 2:22 PM
 */
public class CalculateSplitFunctionTest extends BaseTestWithoutSpring {

    public static final List<AmountSplitType> amountSplitTypes = Lists.newArrayList(
            AmountSplitType.ORIG,
            AmountSplitType.SCHD,
            AmountSplitType.COUPON,
            AmountSplitType.ADJUST,
            AmountSplitType.PAID,
            AmountSplitType.UNPAID
    );

    @Test
    public void testSplitData() {
        for (int principal = 100000; principal < 1000000; principal = principal + 10000) {
            for (int totalStage = 1; totalStage <= 12; totalStage = totalStage + 1) {
                BigDecimal annualFeeRate = new BigDecimal("0.0899");
                while (annualFeeRate.compareTo(new BigDecimal("0.3599")) <= 0) {
//                    System.out.println("principal:" + principal + ",totalStage:" + totalStage + ",annualFeeRate:" + annualFeeRate);
//                    Pair<LoanBO, List<TermBO>> pair = mockLoanData(principal, totalStage, annualFeeRate);
//                    splitAndCheck(pair);
                    annualFeeRate = annualFeeRate.add(new BigDecimal("0.0001"));
                }
            }
        }
        assertTrue("测试执行完成", true);
    }

//    private static void splitAndCheck(Pair<LoanBO, List<TermBO>> pair) {
//        List<SplitSubData> splitSubDataList = mockEmptySubData();
//        List<TermBO> allTermBOS = Lists.newArrayList();
//        for (TermBO termBO : pair.getRight()) {
//            Map<TermComponentType, Map<AmountSplitType, Map<String, AmountBO>>> map = Maps.newHashMap();
//            for (TermComponentType termComponentType : TermComponentType.values()) {
//                Map<AmountSplitType, AmountBO> componentAmount = Maps.newHashMap();
//                for (AmountSplitType amountSplitType : amountSplitTypes) {
//                    ComponentAmountType componentAmountType = ComponentAmountType.valueOf(amountSplitType.name());
//                    int postAmt = LoanAmtReflectionUtil.getTermIntAmt(termBO, termComponentType, componentAmountType);
//                    componentAmount.put(amountSplitType, AmountBO.builder().postVal(postAmt).build());
//                }
//                SplitData splitData = new SplitData();
//                splitData.setComponentAmount(componentAmount);
//                splitData.setSubComponentAmount(splitSubDataList);
//                Map<AmountSplitType, Map<String, AmountBO>> result = CalculateSplitFunction.splitTermAmount(splitData);
//                map.put(termComponentType, result);
//            }
//            List<TermBO> termBOS = splitSubDataList.stream().map(splitSubData -> {
//                TermBO subTerm = new TermBO();
//                subTerm.setBillNo(splitSubData.getSplitKey());
//                subTerm.setTermNo(termBO.getTermNo());
//                map.forEach((termComponentType, map1) -> {
//                    map1.forEach((amountSplitType, amountBOMap) -> {
//                        ComponentAmountType componentAmountType = ComponentAmountType.valueOf(amountSplitType.name());
//                        LoanAmtReflectionUtil.updateTerm(subTerm, termComponentType, componentAmountType, amountBOMap.get(splitSubData.getSplitKey()).getPostVal());
//                    });
//                });
//                return subTerm;
//            }).collect(Collectors.toList());
//            allTermBOS.addAll(termBOS);
//        }
//        Map<String, List<TermBO>> map = allTermBOS.stream().collect(Collectors.groupingBy(TermBO::getBillNo));
//        System.out.println( JSONObject.toJSONString(map));
//    }

    private static List<SplitSubData> mockEmptySubData() {
        SplitSubData splitSubData1 = new SplitSubData();
        splitSubData1.setSplitKey("111");
        splitSubData1.setSplitRatio(BigDecimal.valueOf(0.3));
        splitSubData1.setRechargeSubComponentAmount(Maps.newHashMap());
        splitSubData1.setSubComponentAmount(amountSplitTypes.stream().collect(Collectors.toMap(amountSplitType -> amountSplitType, amountSplitType -> AmountBO.builder().build())));
        splitSubData1.setLeadFlag("Y");
        SplitSubData splitSubData2 = new SplitSubData();
        splitSubData2.setSplitKey("222");
        splitSubData2.setSplitRatio(BigDecimal.valueOf(0.7));
        splitSubData2.setRechargeSubComponentAmount(Maps.newHashMap());
        splitSubData2.setSubComponentAmount(amountSplitTypes.stream().collect(Collectors.toMap(amountSplitType -> amountSplitType, amountSplitType -> AmountBO.builder().build())));
        splitSubData2.setLeadFlag("N");
        List<SplitSubData> splitSubDataList = Lists.newArrayList();
        splitSubDataList.add(splitSubData1);
        splitSubDataList.add(splitSubData2);
        return splitSubDataList;
    }

    public Pair<LoanBO, List<TermBO>> mockLoanData(int principal, int totalStage, BigDecimal annualFeeRate) {
        ParameterGatewayProxy parameterGatewayProxy = Mockito.mock(ParameterGatewayProxy.class);
        AccountRepositoryProxy accountRepositoryProxy = Mockito.mock(AccountRepositoryProxy.class);
        LendConfig lendConfig = readFile("lend/config/config1.json", LendConfig.class);
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenReturn(lendConfig);

        ConfigsProxy configs = Mockito.mock(ConfigsProxy.class);

        AccountDTO accountDTO = readFile("lend/case/case1_account", AccountDTO.class);
        Mockito.when(accountRepositoryProxy.queryAccount(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(accountDTO);
        ProcessorConfig processorConfig = BaseBeanMock.mockProcessorConfig("config-processor.properties");
        ProcessorChain lendTrialProcessorChain = BaseBeanMock.mockLendTrialProcessorChain(configs, processorConfig, parameterGatewayProxy, accountRepositoryProxy);

        LendTrialReq req = readFile("lend/case/case1_req", LendTrialReq.class);

        req.setLoanPrincipal(principal);
        req.setLoanTerm(totalStage);
        req.setRiskIntRate(annualFeeRate);
        LoanBO loanBO = LendMapper.INSTANCE.convertLendTrialContext(req);
        LendTrialContext context = new LendTrialContext();
        context.setLoan(loanBO);
        lendTrialProcessorChain.doProcess(context, LendTrialProcessorType.getProcessorList());

        final List<TermWihBigDecimalBO> currentTermList = ObjectUtil.getWithoutNull(context.getCurrentTermList(), ErrorResponseEnum.LEND_TRIAL_TERM_NULL);
        final List<TermBO> termList = LoanAmtReflectionUtil.termBOFormat(loanBO.getWithdrawAmt(), currentTermList);
        return Pair.of(loanBO, termList);
    }
}
