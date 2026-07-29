package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.common.dto.StagePlanDto;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.ReceiptHandleReq;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import com.alibaba.fastjson.JSON;
import org.assertj.core.util.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author yuyizhao
 */
@Ignore
public class OfflineRepayServiceCheckTest extends BaseTest {
    @Autowired
    private  OfflineRepayService offlineRepayService;
    @Autowired
    private LoanRpcService loanRpcService;

    @Test
    @Ignore
    public void checkOfflineTest(){
        List<StagePlanDto> stagePlanDtos = targetPlanBo();
        ReceiptHandleReq handleReq = new ReceiptHandleReq();
        handleReq.setTargetPlanBo(stagePlanDtos);
        System.out.println(JSON.toJSONString(handleReq));
        offlineRepayService.checkOffline(handleReq, null);
    }


    private List<StagePlanDto> targetPlanBo(){
        StageOrdersReq ordersReq = new StageOrdersReq();
        ordersReq.setIncludePlan(true);
        ordersReq.setOrderNo(Lists.newArrayList("BT20190425000016"));
        StageOrdersResp ordersInfo = loanRpcService.getOrdersInfo(ordersReq);
        OrdersInfo info = ordersInfo.getOrdersInfoList().get(0);
        return info.getPlanInfoList().stream().map(it->
                buildStagePlanDto(info,it)
        ).collect(Collectors.toList());
    }

    private StagePlanDto buildStagePlanDto(OrdersInfo ordersInfo,OrdersInfo.PlanInfo planInfo){
        StagePlanDto dto = new StagePlanDto();
        dto.setStagePlanNo(planInfo.getStagePlanNo());
        dto.setOrderNo(ordersInfo.getOrderNo());
        dto.setStageNo(planInfo.getStageNo());
        dto.setUid(ordersInfo.getUid());
        dto.setLeftAmount(planInfo.getLeftAmount());
        return dto;
    }
}
