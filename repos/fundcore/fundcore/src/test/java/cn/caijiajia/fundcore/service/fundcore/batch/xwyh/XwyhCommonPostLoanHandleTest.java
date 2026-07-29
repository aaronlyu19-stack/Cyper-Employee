package cn.caijiajia.fundcore.service.fundcore.batch.xwyh;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class XwyhCommonPostLoanHandleTest extends BaseMockTest {

    @InjectMocks
    XwyhCommonPostLoanHandle service;
    @Mock
    private BizFlowFactory bizFlowFactory;

    @Test
    public void buildAssistPlanBo() {
        service.buildAssistPlanBo(new Map.Entry<String, List<StagePlan>>() {
            @Override
            public String getKey() {
                return null;
            }

            @Override
            public List<StagePlan> getValue() {
                StagePlan stagePlan = new StagePlan();
                stagePlan.setStageNo(1);
                return Arrays.asList(stagePlan);
            }

            @Override
            public List<StagePlan> setValue(List<StagePlan> value) {
                return null;
            }
        }, new StageOrder(), null, null);
    }

    @Test
    public void newBizFlowTask() {
        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        Map<String, String> map = new HashMap<>();
        map.put(DbKeyThreadlocalStore.getBankThreadLocal(), "bs_key");
        when(configs.getPostLoanStatusBsKey()).thenReturn(map);

        Mockito.doNothing().when(bizFlowFactory).createBizFlow(Mockito.anyString(), Mockito.anyString(), Mockito.anyMap(), Mockito.any(RepayTransBo.class));

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH1111");
        service.newBizFlowTask(Arrays.asList(stagePlan),new Date());

    }
}