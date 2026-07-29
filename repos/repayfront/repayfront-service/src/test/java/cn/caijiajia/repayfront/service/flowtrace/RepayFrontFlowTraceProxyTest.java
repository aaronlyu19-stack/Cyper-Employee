package cn.caijiajia.repayfront.service.flowtrace;

import com.google.common.collect.Maps;
import org.junit.Test;

import java.util.HashMap;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/11 11:30
 */
public class RepayFrontFlowTraceProxyTest {

    @Test
    public void test() {
        RepayFrontFlowTraceProxy repayFrontFlowTraceProxy = new RepayFrontFlowTraceProxy();
        repayFrontFlowTraceProxy.repayGray(FlowTraceBo.builder().build());
        repayFrontFlowTraceProxy.earlyAudit(FlowTraceBo.builder().build());
        repayFrontFlowTraceProxy.repayCheckFund(FlowTraceBo.builder().build());
        repayFrontFlowTraceProxy.repayCheckProduct(FlowTraceBo.builder().build());
        repayFrontFlowTraceProxy.repayTool(FlowTraceBo.builder().build());
        repayFrontFlowTraceProxy.auditPre(FlowTraceBo.builder().build());
        repayFrontFlowTraceProxy.earlyAuditInterrupt(FlowTraceBo.builder().build());
        repayFrontFlowTraceProxy.earlyAuditSubmit(FlowTraceBo.builder().build());
        repayFrontFlowTraceProxy.earlyAuditDeal(FlowTraceBo.builder().build());
        repayFrontFlowTraceProxy.earlyAuditResult(FlowTraceBo.builder().build());

        HashMap<String,String> bizMap = Maps.newHashMap();
        bizMap.put("key","key");

        repayFrontFlowTraceProxy.repayGray(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFrontFlowTraceProxy.earlyAudit(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFrontFlowTraceProxy.repayCheckFund(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFrontFlowTraceProxy.repayCheckProduct(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFrontFlowTraceProxy.repayTool(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFrontFlowTraceProxy.auditPre(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFrontFlowTraceProxy.earlyAuditInterrupt(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFrontFlowTraceProxy.earlyAuditSubmit(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFrontFlowTraceProxy.earlyAuditDeal(FlowTraceBo.builder().bizDataMap(bizMap).build());
        repayFrontFlowTraceProxy.earlyAuditResult(FlowTraceBo.builder().bizDataMap(bizMap).build());
    }
}
