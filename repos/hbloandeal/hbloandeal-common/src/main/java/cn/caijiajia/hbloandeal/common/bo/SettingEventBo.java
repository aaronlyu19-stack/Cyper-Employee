package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author hh～～
 * @Description：设置事件Bo
 * @date 2024-02-02 14:37
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettingEventBo {

    /**
     * 还款设置标题
     */
    private String repaySettingTitle;

    /**
     * 提醒日提醒开始时间
     */
    private String startTime;

    /**
     * 提醒日提醒结束时间
     */
    private String endTime;

    /**
     * 备注信息
     */
    private String settingRemark;

    /**
     * 结束重复时间：订单第一个待还分期还款日
     */
    private String remindStartTime;

    /**
     * 结束重复时间：订单最后一个还款日
     */
    private String remindEndTime;

    /**
     * 该笔订单的所有待还还款日
     */
    private List<Date> allRepayDates;

    /**
     * 是否重复提醒
     */
    private Boolean repetitionRemind;

}
