package cn.caijiajia.lendengine.lendapply.bizflow;

import cn.caijiajia.bizflow.client.api.NewBizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.common.data.ProcessNode;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowBizPojoGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.util.LendApplyTestUtil;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplyRepository;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyProxyRepository;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.lendapply.service.loancore.loantrial.LoanCoreTrialBfService;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.BfBizResolverFactory;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.producer.FacadeMonitorProducer;
import cn.caijiajia.lendengine.service.impl.availabelimit.AvailableLimitServiceImpl;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.mockito.Mock;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.context.ApplicationContext;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


public abstract class AbstractBfLendApplyBaseTest {

    @Mock
    protected LendBizCacheProxyService lendBizCacheProxyService;

    @Mock
    protected ProductConfigProvider productConfigProvider;

    @Mock
    protected LendApplyProxyRepository lendApplyProxyRepository;

    @Mock
    protected FacadeLendApplyRepository facadeLendApplyRepository;

    @Mock
    protected FacadeMonitorProducer facadeMonitorProducer;

    @Mock
    protected BizFlowBizPojoGetter bizFlowBizPojoGetter;

    @Mock
    protected LendengineFunctions functions;

    @Mock
    protected FacadeFundConfigClient facadeFundConfigClient;

    @Mock
    protected AvailableLimitServiceImpl availableLimitService;

    @Mock
    protected LoanCorePricingProxyService loanCorePricingProxyService;

    @Mock
    protected LoanCoreTrialBfService loanCoreTrialBfService;

    @Mock
    protected BfBizResolverFactory bfBizResolverFactory;

    @Mock
    protected ApplicationContext applicationContext;

    @Mock
    protected DefaultListableBeanFactory beanFactory;

    protected String orderNo = "CH202206211000088";
    protected String uid = "6e7afe64-2d41-4d17-8bd2-d706c5ac1864";
    protected String mobile = "";
    protected String customerNo = "";
    protected String cusOrderNo = "";
    protected BizTypeCode bizTypeCode = BizTypeCode.CASH;

    @Before
    public void init() {
        methodMock();
        when(functions.generateOrderNo(any(), any())).thenReturn(orderNo);
        when(lendBizCacheProxyService.safetyCustomerInfoFromPersonas(any(), any(), any()))
                .thenReturn(LendApplyTestUtil.getCustomerInfo(uid, customerNo, mobile));
        when(functions.generateCusOrderNoV2(uid, customerNo)).thenReturn(cusOrderNo);
        when(functions.isSupportDebit(any(), any(), any())).thenReturn(false);
        when(functions.mappingProduct(any(), any(), any())).thenReturn(LendApplyTestUtil.getProduct(bizTypeCode));
        when(functions.revertMappingProduct(any())).thenReturn(LendApplyTestUtil.revertMappingProduct(LendApplyTestUtil.getProduct(bizTypeCode)));

        when(availableLimitService.calcSpecialAvailableLimitV2(any())).thenReturn(10000000);

    }

    protected abstract void methodMock();

    protected abstract String getBizKey();

    protected ProcessContext<LendApplyCommitContext> processContext(LendApplyCommitContext context) {
        ProcessNode processNode = new ProcessNode();
        processNode.setNodeKey("nodeKey");
        processNode.setFlowKey(getBizKey());
        ProcessInfo processInfo = ProcessInfo.builder().bizKey(getBizKey())
                .bizSerial(context.getInput().getBizSerial())
                .facts(Maps.newHashMap())
                .requestParam(context)
                .processNode(processNode)
                .build();
        NewBizFlowTask bizFlowTask = new NewBizFlowTask();
        bizFlowTask.setRequestParam(context);
        bizFlowTask.setHandledTimes(2);
        ProcessContext<LendApplyCommitContext> processContext = BizflowProcessContext.builder()
                .processInfo(processInfo)
                .bizFlowTask(bizFlowTask).build();
        return processContext;
    }

}
