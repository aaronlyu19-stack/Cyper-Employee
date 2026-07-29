package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdjustLimitMsg extends RabbitRequestBody {
    private static final long serialVersionUID = 2305669501717581406L;

    private String uid;

    private String bizSerialNo;
    /**
     * see @cn.caijiajia.riskbizcore.common.constant.LimitChangeStatusEnum
     */
    private String status;
    private String scene;

    private String adjustmentType;

    private String applyType;

    private String limitType;

    private String accountNo;

    private String businessType;

    private String batchNo;
    private String accessType;
    private String accessSubTypes;
    /**
     * 调额之前的额度
     */
    private Integer beforeLimit;

    private Date limitInvalidTime;

    /**
     * 以下为策略输出结果
     *
     */
    private String flag;

    private String excResult;

    private Integer excLimit;

    private String excActionCode;

    private String excMsg;
    /**
     * 调额列表
     */
    private List<AdjustLimitList> adjustLimitList;
    /**
     * 调价列表
     */
    private List<AdjustPriceList> adjustPriceList;


}
