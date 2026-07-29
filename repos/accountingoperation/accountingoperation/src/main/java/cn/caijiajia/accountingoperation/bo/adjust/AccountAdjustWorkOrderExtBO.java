package cn.caijiajia.accountingoperation.bo.adjust;

import cn.caijiajia.accountingoperation.common.constants.ConfirmScenceEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 调账扩展BO
 * @author: xiajiyun
 * @createDate: 2022-03-15 11:36 上午
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountAdjustWorkOrderExtBO {

    /**
     * UID逾期天数
     */
    private Integer overdueDays;

    /**
     * 约定期内（天）未还款自动调增
     */
    private Integer expireDayAutoAdjust;

    /**
     * 调账维度：LONGITUDINAL-订单维度，TRANSVERSE-分期维度
     */
    private String adjustDimension;

    /**
     * 调账来源，ADJUST_WORK-账务调整工单，OFFINE_REAPY-预约线下还款调账，AUTO_UP-系统自动调增
     */
    private String adjustSource;

    private String uid;

    /**
     * 确认场景
     */
    private ConfirmScenceEnum confirmScenceEnum;

}
