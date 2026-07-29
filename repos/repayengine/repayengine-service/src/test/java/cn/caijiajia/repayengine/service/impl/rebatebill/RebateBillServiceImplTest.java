package cn.caijiajia.repayengine.service.impl.rebatebill;

import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import cn.caijiajia.repayengine.common.req.QueryRebateBillReq;
import cn.caijiajia.repayengine.repository.mapper.TRebateBillMapper;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/03/04 11:33
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RebateBillServiceImplTest {

    @InjectMocks
    private RebateBillServiceImpl rebateBillService;
    @Mock
    private TRebateBillMapper tRebateBillMapper;

    @Test
    public void getByDef (){
        //uid、单还款申请流水号场景
        rebateBillService.getByDef(QueryRebateBillReq.builder()
                .uid("sdfasf-3rd2s-3faz-3adv3-32s0-3sfw-3s34")
                .repayApplyNo("sdf2-sdf2-4sq1-xcg2-g23s-4fg9-sv2s")
                .build());
        //uid、多还款申请流水号场景
        rebateBillService.getByDef(QueryRebateBillReq.builder()
                .uid("sdfasf-3rd2s-3faz-3adv3-32s0-3sfw-3s34")
                .repayApplyNoList(Lists.newArrayList("sdf2-sdf2-4sq1-xcg2-g23s-4fg9-sv2s","sdf2-4yd5-nud4-ccir-94k9-75df-bb34-52d1"))
                .build());
        //uid、订单号场景
        rebateBillService.getByDef(QueryRebateBillReq.builder()
                .uid("sdfasf-3rd2s-3faz-3adv3-32s0-3sfw-3s34")
                .stageOrderNo("CH2024020314153469")
                .build());
    }
    @Test
    public void initRebateBillEvent(){
        //初始化优惠返现单和返现事件
        rebateBillService.initRebateBillEvent("sdfasf-3rd2s-3faz-3adv3-32s0-3sfw-3s34","62284813513199359090","DEBIT_CARD");
    }

    @Test
    public void getByRebateBillNoAndStatus(){
        Mockito.when(tRebateBillMapper.selectByExample(Mockito.any())).thenReturn(null);
        //
        rebateBillService.getByRebateBillNoAndStatus("sdfasf-3rd2s-3faz-3adv3-32s0-3sfw-3s34", RebateStatus.INIT);
    }
}
