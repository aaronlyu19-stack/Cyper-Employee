package cn.caijiajia.accountingoperation.bo.trail;

import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @program: accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2021-10-26 11:57
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrailCommonReq {

    private List<TrailOrderInfo> requestOrderInfoList;

    private String uid;

    private Date trailDate;

    private Map<String, OrdersInfo.PlanInfo> planInfoMap;

    //订单号 -- 订单信息 map
    private Map<String, OrdersInfo> ordersInfoMap;

    // 扩展信息
    private JSONObject extraInfo;


}
