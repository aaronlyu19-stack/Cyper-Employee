package cn.caijiajia.repayfront.audit.service.impl;

import cn.caijiajia.assemble.element.domainobj.channelcore.ChannelPartnerElementObject;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleDbPost;
import cn.caijiajia.repayfront.audit.dto.mgr.input.MgrAuditPolicyPostInput;
import cn.caijiajia.repayfront.audit.dto.mgr.output.MgrAuditPolicyPostOutput;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.bizflow.RepayBizFlowHelper;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.AuditPolicyUpdateBpmLockService;
import cn.caijiajia.repayfront.client.ChannelCoreConfigClient;
import cn.caijiajia.repayfront.constants.TradeStatus;
import cn.caijiajia.repayfront.middleware.bpm.dto.BpmSimpleForm;
import cn.caijiajia.repayfront.middleware.distributedlock.idempotenttool.AuditPolicyUpdateIdempotentService;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;
import org.xml.sax.SAXException;

import javax.xml.validation.Validator;
import java.io.IOException;
import java.util.*;
import java.util.function.Supplier;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;



@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class MgrAuditPolicyServiceImplTest{

    @Mock
    private Validator validator;

    @Mock
    private ChannelCoreConfigClient channelCoreConfigClient;

    @Mock
    private AuditPolicyUpdateIdempotentService idempotentService;

    @Mock
    private RepayBizFlowHelper repayBizFlowHelper;

    @Mock
    private AuditPolicyUpdateBpmLockService auditPolicyUpdateBpmLockService;

    @InjectMocks
    private MgrAuditPolicyServiceImpl mgrAuditPolicyService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testMgrUpdateAuditPolicy_Success() throws IOException, SAXException {
        // 准备输入数据
        MgrAuditPolicyPostInput input = mock(MgrAuditPolicyPostInput.class);
        when(input.getPolicyList()).thenReturn(Arrays.asList(/* mock policy list */));
        when(input.getOperator()).thenReturn("operator");
        doNothing().when(validator).validate(any());

        // 模拟 channelCoreConfigClient 返回的 API 渠道列表
        List<ChannelPartnerElementObject> apiChannelList = Arrays.asList();
        when(channelCoreConfigClient.queryAPIChannelList()).thenReturn(apiChannelList);

        // 模拟 selectPolicyArticlePoActiveList 方法返回的文章 PO 映射
        Map<String, AuditPolicyArticlePo> articlePoMap = new HashMap<>();
        articlePoMap.put("article1", new AuditPolicyArticlePo());
        // 添加更多文章...

        // 使用 spy 来部分模拟 mgrAuditPolicyService，以便可以 stub 私有方法
        MgrAuditPolicyServiceImpl spyService = spy(mgrAuditPolicyService);

        // 模拟 checkAndMapToArticleDbPostList 方法的行为
        List<AuditPolicyArticleDbPost> dbPostList = Arrays.asList(new AuditPolicyArticleDbPost());

        // 模拟 BPM 表单创建
        // 设置表单属性...

        // 模拟 ID 生成
        String bizSerial = "generated-biz-serial";

        // 模拟锁服务未锁定
        when(auditPolicyUpdateBpmLockService.isLocked(bizSerial)).thenReturn(false);


        // 模拟幂等服务执行
        when(idempotentService.supplier(any(Supplier.class))).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(0);
            return supplier.get();
        });

        // 执行方法
        MgrAuditPolicyPostOutput output = spyService.mgrUpdateAuditPolicy(input);

        // 验证结果
        assertNotNull(output);
        assertEquals(TradeStatus.SUCCESS, output.getStatus());
        assertEquals(bizSerial, output.getDevelopMsg());

        // 验证交互
        verify(channelCoreConfigClient).queryAPIChannelList();
        verify(auditPolicyUpdateBpmLockService).isLocked(bizSerial);
    }




}