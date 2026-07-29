package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * <strong>H5还款提交消息</strong>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class H5RepaySubmitRequest extends RabbitRequestBody {
    private static final long serialVersionUID = 1236239091403009998L;
    private String channel;
    /** uid */
    private String uid;

    /** 业务流水号 */
    private String bizSerial;

    /** 还款金额「单位分」 */
    private Integer repayAmount;

    /** 还款类型 */
    private RepayType repayType;

    /** 还款方式 */
    private RepayWay repayWay;

    /** 还款分期列表 */
    private List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList;



}
