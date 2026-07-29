package cn.caijiajia.repayengine.service.flowtrace;

import com.google.common.collect.Maps;
import org.junit.Test;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/11 14:40
 */
public class RepayFlowTraceProxyTest {

    @Test
    public void test() {
        RepayFlowTraceProxy repayFlowTraceProxy = new RepayFlowTraceProxy();
        repayFlowTraceProxy.dealRepay(FlowTraceBo.builder().build());
        repayFlowTraceProxy.dealRepayApply(FlowTraceBo.builder().build());
        repayFlowTraceProxy.dealRepayDeduct(FlowTraceBo.builder().build());
        repayFlowTraceProxy.dealRepayIncome(FlowTraceBo.builder().build());
        repayFlowTraceProxy.dealRepayRefund(FlowTraceBo.builder().build());
        repayFlowTraceProxy.dealRepayMsg(FlowTraceBo.builder().build());
        repayFlowTraceProxy.repayApplyRecord(FlowTraceBo.builder().build());
        repayFlowTraceProxy.applyRepaymentBill(FlowTraceBo.builder().build());
        repayFlowTraceProxy.applyRepayTrial(FlowTraceBo.builder().build());
        repayFlowTraceProxy.trialInterrupt(FlowTraceBo.builder().build());
        repayFlowTraceProxy.repayApplyStrategy(FlowTraceBo.builder().build());

        repayFlowTraceProxy.applyDeductBill(FlowTraceBo.builder().build());
        repayFlowTraceProxy.deductSelect(FlowTraceBo.builder().build());
        repayFlowTraceProxy.deductSplitTrial(FlowTraceBo.builder().build());
        repayFlowTraceProxy.deductBottomBill(FlowTraceBo.builder().build());
        repayFlowTraceProxy.deductResultNotice(FlowTraceBo.builder().build());
        repayFlowTraceProxy.repayRefund(FlowTraceBo.builder().build());
        repayFlowTraceProxy.repayRebate(FlowTraceBo.builder().build());
        repayFlowTraceProxy.refundBill(FlowTraceBo.builder().build());
        repayFlowTraceProxy.refundEvent(FlowTraceBo.builder().build());
        repayFlowTraceProxy.rebateBill(FlowTraceBo.builder().build());
        repayFlowTraceProxy.rebateEvent(FlowTraceBo.builder().build());
        repayFlowTraceProxy.resultMsg(FlowTraceBo.builder().build());

        HashMap<String,String> bizMap = Maps.newHashMap();
        bizMap.put("key","key");
        repayFlowTraceProxy.dealRepay(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.dealRepayApply(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.dealRepayDeduct(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.dealRepayIncome(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.dealRepayRefund(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.dealRepayMsg(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.repayApplyRecord(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.applyRepaymentBill(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.applyRepayTrial(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.trialInterrupt(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.repayApplyStrategy(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.applyDeductBill(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.deductSelect(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.deductSplitTrial(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.deductBottomBill(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.deductResultNotice(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.repayRefund(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.repayRebate(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.refundBill(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.refundEvent(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.rebateBill(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.rebateEvent(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFlowTraceProxy.resultMsg(FlowTraceBo.builder().bizDataMap(bizMap).build());

    }


    @Test
    public void testmath(){
        ExpressionParser parser = new SpelExpressionParser();
        Expression expression = parser.parseExpression("#a");
        StandardEvaluationContext ctx = new StandardEvaluationContext();
        Map<String,Object> variables = new HashMap<>();
        variables.put("a",10);
        variables.put("b",2);
        variables.put("c",100);
        ctx.setVariables(variables);
        System.out.println(expression.getValue(ctx));
        System.out.println(expression.getValue(ctx, BigDecimal.class));

    }
}
