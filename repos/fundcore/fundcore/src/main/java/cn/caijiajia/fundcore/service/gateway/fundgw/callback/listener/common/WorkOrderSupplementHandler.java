package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.workorder.SupplementCallbackResp;
import cn.caijiajia.fundcore.bo.workorder.SupplementReq;
import cn.caijiajia.fundcore.bo.workorder.WorkOrderBaseResp;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.FundGwCallbackHandler;
import cn.caijiajia.fundcore.service.workorder.WorkOrderService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 客服工单内容追加回调处理器
 */
@Slf4j
@Service
@SupportBizEnum(supportBiz = BizSupportEnum.WORK_ORDER_SUPPLEMENT)
public class WorkOrderSupplementHandler implements FundGwCallbackHandler {

    public static final int SUCCESS_CODE = 200;

    @Autowired
    private WorkOrderService workOrderService;

    @Override
    public String handle(FundGwCallbackEvent event) {
        SupplementReq req = JSONObject.parseObject(event.getContent(), SupplementReq.class);
        SupplementCallbackResp respData;
        try {
            WorkOrderBaseResp<Void> resp = workOrderService.supplement(req);
            if (SUCCESS_CODE == resp.getCode()) {
                respData = SupplementCallbackResp.builder()
                        .status(StatusEnum.SUCCESS)
                        .retCode(String.valueOf(SUCCESS_CODE))
                        .build();
            } else {
                respData = SupplementCallbackResp.builder()
                        .status(StatusEnum.FAIL)
                        .retCode(String.valueOf(resp.getCode()))
                        .retMsg(resp.getMsg())
                        .build();
            }
        } catch (Exception e) {
            respData = SupplementCallbackResp.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg("工单内容追加失败")
                    .build();
            log.warn("supplement work order failed, req: {}", event.getContent(), e);
        }

        return JSONObject.toJSONString(respData);
    }
}
