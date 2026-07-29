package cn.caijiajia.accountingoperation.common.bo;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * date 2019/6/12
 * time 下午4:05
 *
 * @author lilongsheng
 */
@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class WorkOrderAccountTradeBo {

    /**
     * 分期号
     */
    private List<String> stagePlanNos;

    /**
     * TcCode
     */
    private List<String> tcCodes;

    /**
     * 工单类型
     */
    private WorkOrderTypeEnum workOrderTypeEnum;

    /**
     * 借贷方向
     */
    private String direction;

    /**
     * uid
     */
    private String uid;

    /**
     * 交易类型
     */
    private String tradeType;

}
