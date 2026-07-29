package cn.caijiajia.repayengine.service.route.decisionroute.repaychannel;

import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.vo.DeductDetailInfo;
import cn.caijiajia.repayengine.domain.bo.strategy.DeductStrategyOutputBo;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/12 20:25
 */
public class DeductChannelStrategyRespParserTest {

    @InjectMocks
    private DeductChannelStrategyRespParser deductChannelStrategyRespParser;
    @Mock
    private RouteConvertUtils routeConvertUtils;
    @Test
    public void jTest() {
        Mockito.when(routeConvertUtils.toBoolean(Mockito.any())).thenReturn(true);
        Mockito.when(routeConvertUtils.parseFact(Mockito.any())).thenReturn(null);
        deductChannelStrategyRespParser.resolveRepayChannelStrategyResp(Maps.newHashMap());

    }


    @Test
    public void jTest1() {
        Map<String,Object> map = new HashMap<>();
        map.put(RouteFactConstants.STRATEGY_PARAM_DEDUCT_BILL_LIST, Lists.newArrayList(DeductStrategyOutputBo.builder().ddkBizCode("d").build()));
        deductChannelStrategyRespParser.resolveDeductChannelStrategyResp(Maps.newHashMap());
        deductChannelStrategyRespParser.resolveDeductChannelStrategyResp(map);

    }
    @Test
    public void jTest2() {
        deductChannelStrategyRespParser.buildDeductStrategyForSystemChannel();
    }
    @Test
    public void jTest3() {
        Map<String,Object> map = new HashMap<>();
        map.put(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE, PayType.WECHAT_PAY.name());
        map.put(RouteFactConstants.DEDUCT_CHANNEL_IS_PACK_REPAY, Boolean.TRUE);
        deductChannelStrategyRespParser.satetyFetchStrategyResp(map);

        map.put(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE, PayType.ALIPAY_SDK.name());
        deductChannelStrategyRespParser.satetyFetchStrategyResp(map);


        map.put(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE, PayType.DEBIT_CARD.name());
        deductChannelStrategyRespParser.satetyFetchStrategyResp(map);

        map.put(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR, "compensator");
        deductChannelStrategyRespParser.satetyFetchStrategyResp(map);
    }
    @Test
    public void jTest4() {


        Map<String,Object> variables = new HashMap<>();
        variables.put("a",10);
        variables.put("b",2);
        variables.put("c",100);
        deductChannelStrategyRespParser.calDeductBillAmt(variables,"#a");
    }

    @Test
    public void jTestSatetyFetchOfflinePayStrategy() {
        //策略异常参数不存在场景
        deductChannelStrategyRespParser.satetyFetchOfflinePayStrategy(null);
        //正常场景
        deductChannelStrategyRespParser.satetyFetchOfflinePayStrategy(Lists.newArrayList(DeductDetailInfo.builder().deductAmount(100).build()));
    }
}
