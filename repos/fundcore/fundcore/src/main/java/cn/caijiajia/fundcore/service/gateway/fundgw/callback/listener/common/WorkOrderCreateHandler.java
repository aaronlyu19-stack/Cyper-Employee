package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.workorder.CreateOrderReq;
import cn.caijiajia.fundcore.bo.workorder.CreateOrderResp;
import cn.caijiajia.fundcore.bo.workorder.WorkOrderBaseResp;
import cn.caijiajia.fundcore.constant.ErrorResponse;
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
 * 客服订单创建回调处理器
 */
@Slf4j
@Service
@SupportBizEnum(supportBiz = BizSupportEnum.WORK_ORDER_CREATE)
public class WorkOrderCreateHandler implements FundGwCallbackHandler {

    public static final int SUCCESS_CODE = 200;

    @Autowired
    private WorkOrderService workOrderService;


    @Override
    public String handle(FundGwCallbackEvent event) {
        CreateOrderReq req = JSONObject.parseObject(event.getContent(), CreateOrderReq.class);
        CreateOrderResp respData = new CreateOrderResp();
        try {
            WorkOrderBaseResp resp = workOrderService.createWorkOrder(req);
            if(SUCCESS_CODE == resp.getCode()) {
                respData.setStatus(StatusEnum.SUCCESS);
                respData.setRetCode(String.valueOf(SUCCESS_CODE));
                if (resp.getData() != null) {
                    JSONObject data = (JSONObject) resp.getData();
                    respData.setChannelWorkOrderNo(data.getString("channelWorkOrderNo"));
                    respData.setWorkOrderNo(data.getString("workOrderNo"));
                }
            } else {
                respData.setStatus(StatusEnum.FAIL);
                respData.setRetCode(String.valueOf(ErrorResponse.WORK_ORDER_CREATE_FAILED_CODE));
                respData.setRetMsg(ErrorResponse.WORK_ORDER_CREATE_FAILED_MSG);
            }
        } catch (Exception e) {
            respData.setStatus(StatusEnum.FAIL);
            respData.setRetCode(String.valueOf(ErrorResponse.WORK_ORDER_CREATE_FAILED_CODE));
            respData.setRetMsg(ErrorResponse.WORK_ORDER_CREATE_FAILED_MSG);
            log.warn("create work order failed, req: {}", event.getContent(), e);
        }

        return JSONObject.toJSONString(respData);
    }
}
