package cn.caijiajia.hbloandeal.bo.repay;

import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-12-18 10:06
 * @Description: 待还订单信息
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PendingRepayOrderInfo {

    // 用户uid
    private String uid;

    // 订单号对应分期列表
    private Map<String, List<StagePlanBo>> stagePlanMap;

    // 订单号对应资方
    private Map<String, String> bankMap;

}
