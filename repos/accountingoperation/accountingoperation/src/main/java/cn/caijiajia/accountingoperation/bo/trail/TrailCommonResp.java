package cn.caijiajia.accountingoperation.bo.trail;

import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailPlanInfoBo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @program: accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2021-10-26 18:01
 **/

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrailCommonResp {

    //逾期或者到期分期
    private List<TrailOrderInfo> overDueOrderInfoList;
    //未到期分期
    private List<TrailOrderInfo> unDueOrderInfoList;

    //试算返回结果
    private List<TrailPlanInfoBo> trailPlanInfoBos;
}
