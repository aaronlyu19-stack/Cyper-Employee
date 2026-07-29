package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.workorder.QueryProgressReq;
import cn.caijiajia.fundcore.bo.workorder.WorkOrderBaseResp;
import cn.caijiajia.fundcore.bo.workorder.WorkOrderHandleResult;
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
 * 客服工单进度查询回调处理器
 */
@Slf4j
@Service
@SupportBizEnum(supportBiz = BizSupportEnum.WORK_ORDER_QUERY)
public class WorkOrderQueryHandler implements FundGwCallbackHandler {

    public static final int SUCCESS_CODE = 200;

    @Autowired
    private WorkOrderService workOrderService;

    @Override
    public String handle(FundGwCallbackEvent event) {
        QueryProgressReq req = JSONObject.parseObject(event.getContent(), QueryProgressReq.class);
        JSONObject respData;
        try {
            WorkOrderBaseResp<WorkOrderHandleResult> resp = workOrderService.queryProgress(req);
            if (SUCCESS_CODE == resp.getCode() && resp.getData() != null) {
                // 下发内部字段，资方字段映射(sts/finishTime/settlementResult 码值等)由 fundgw 脚本层完成
                respData = (JSONObject) JSONObject.toJSON(resp.getData());
                respData.put("status", StatusEnum.SUCCESS);
                respData.put("retCode", String.valueOf(SUCCESS_CODE));
            } else {
                respData = new JSONObject();
                respData.put("status", StatusEnum.FAIL);
                respData.put("retCode", String.valueOf(resp.getCode()));
                respData.put("retMsg", resp.getMsg());
            }
        } catch (Exception e) {
            respData = new JSONObject();
            respData.put("status", StatusEnum.FAIL);
            respData.put("retMsg", "查询工单进度失败");
            log.warn("query work order progress failed, req: {}", event.getContent(), e);
        }

        return respData.toJSONString();
    }
}
