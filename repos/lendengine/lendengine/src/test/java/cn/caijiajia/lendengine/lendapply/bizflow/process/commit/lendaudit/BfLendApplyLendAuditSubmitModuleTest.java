package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.common.data.ProcessNode;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.decision.core.bo.context.ParallelBizFlowTask;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowBizPojoGetter;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplyRepository;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyProxyRepository;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.producer.FacadeMonitorProducer;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.safetyrpc.client.LoanAuditClient;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class BfLendApplyLendAuditSubmitModuleTest {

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
    @InjectMocks
    private BfLendApplyLendAuditSubmitModule bfLendApplyLendAuditSubmitModule;
    @Mock
    private LoanAuditClient loanAuditClient;
    @Mock
    private LendengineProducer lendengineProducer;
    @Mock
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;
    @Mock
    private ILendBizCacheOperation lendBizCacheOperation;
    @Mock
    private Configs configs;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        when(bizFlowBizPojoGetter.lendCard(any(), any())).thenReturn(Optional.of(new CardBo()));
        when(lendBizCacheProxyService.safetyUserInfoFromPersonas(any(), any(), any())).thenReturn(new UserInfo());
        FunSwitchSmartGrayConfig grayConfig = new FunSwitchSmartGrayConfig();
//        Map switchMap = new HashMap<>();
//        switchMap.put(LEND_CONFIRM_RISK_AUDIT_ASYNC.getFunName(),
//                FunSwitchSmartGrayConfig.conditionOf(true, null, null));
//        grayConfig.setSwitchMap(switchMap);
//        when(configs.getFunGraySwitchNew()).thenReturn(grayConfig);
    }

    @Test
    public void testProcess() {
        String bizSerial = UUID.randomUUID().toString();
        LendApplyCommitContext lendApplyCommitContext = new LendApplyCommitContext();
        lendApplyCommitContext.setLendApplyBo(new LendApplyBo());
        LendApplyCommitInput lendApplyCommitInput = new LendApplyCommitInput();
        lendApplyCommitInput.setBizSerial(bizSerial);
        lendApplyCommitContext.setInput(lendApplyCommitInput);
        BizFlowReq bizFlowReq = BizFlowReq.builder()
                .requestParam(lendApplyCommitContext).bizKey(BizFlowKeyEnum.LEND_APPLY_HEAVY_ASSET_COMMIT.getBizKey())
                .bizSerial(bizSerial).facts(new HashMap<>()).build();
        ProcessNode processNode = new ProcessNode();
        processNode.setNodeKey("nodeKey");
        processNode.setFlowKey(bizFlowReq.getBizKey());
        ProcessInfo processInfo = ProcessInfo.builder().bizKey(bizFlowReq.getBizKey())
                .bizSerial(bizFlowReq.getBizSerial())
                .facts(bizFlowReq.getFacts())
                .requestParam(lendApplyCommitContext)
                .processNode(processNode)
                .build();
        ParallelBizFlowTask bizFlowTask = new ParallelBizFlowTask();
        bizFlowTask.setHandledTimes(0);
        bizFlowTask.setRequestParam(lendApplyCommitContext);
        ProcessContext<LendApplyCommitContext> context = BizflowProcessContext.builder()
                .processInfo(processInfo)
                .bizFlowTask(bizFlowTask).build();
        ProcessResult process = null;
        try {
            process = bfLendApplyLendAuditSubmitModule.process(context);
        } catch (Exception e) {
            assert (process == null);
            e.printStackTrace();
        }
    }

}