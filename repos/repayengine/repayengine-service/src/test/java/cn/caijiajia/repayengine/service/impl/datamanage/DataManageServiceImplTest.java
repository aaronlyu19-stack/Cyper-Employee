package cn.caijiajia.repayengine.service.impl.datamanage;

import cn.caijiajia.repayengine.common.req.QueryRebackInfoReq;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * 数据管理服务返现信息查询测试，覆盖仅按还款申请编号查询和叠加订单号查询的请求场景。
 *
 * @author: wuqingwu
 * @create: 2024/03/04 11:23
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class DataManageServiceImplTest {

    @InjectMocks
    private DataManageServiceImpl dataManageService;

    @Test
    public void queryRebackInfo() {

        //只有uid、还款流水号场景
        QueryRebackInfoReq firstReq = new QueryRebackInfoReq();
        firstReq.setUid("df23n-sdf23-2s011-23f023df131");
        firstReq.setRepayApplyNoList(Lists.newArrayList("sfa2sd-3rfsd-v23r-df23-2s011-23f023df13"));
        dataManageService.queryRebackInfo(firstReq);

        //包含订单号的场景
        QueryRebackInfoReq secondReq = new QueryRebackInfoReq();
        secondReq.setUid("df23n-sdf23-2s011-23f023df131");
        secondReq.setRepayApplyNoList(Lists.newArrayList("sfa2sd-3rfsd-v23r-df23-2s011-23f023df13"));
        secondReq.setStageOrderNo("CH2024020314153469");
        dataManageService.queryRebackInfo(secondReq);
    }
}
