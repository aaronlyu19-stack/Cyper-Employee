package cn.caijiajia.fundcore.service.fundcore.batch.xishang;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.base.Joiner;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class XishangOfflineRepayFixServiceTest extends BaseMockTest {

    @InjectMocks
    XishangOfflineRepayFixService service;
    @Mock
    private ObtainUserInfoService obtainUserInfoService;
    @Mock
    private ObtainCardService cardService;
    @Mock
    private BizFlowFactory bizFlowFactory;

    @Test
    public void push() {
        String orderNo = "CH11101";
        String stageNo = "1";
        String totalAmount = "2";
        String ifSettlement = "1";
        String line = Joiner.on("|").join(orderNo, stageNo, totalAmount, ifSettlement);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stageOrder.setStageOrderNo(orderNo);
        stageOrder.setTotalStage(1);
        stageOrder.setUid("1111111");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        doNothing().when(transLogService).insertSelective(any());

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));

        UserApplyInfoResp userInfo = UserApplyInfoResp.builder()
                .build();
        when(obtainUserInfoService.getUserInfo(anyString())).thenReturn(userInfo);
        CardVo cardVo = new CardVo();
        when(cardService.getCardInfoByUid(anyString())).thenReturn(cardVo);
        doNothing().when(bizFlowFactory).createBizFlow(anyString(),anyString(),anyMap(),anyString());
        service.push(line);

    }
}