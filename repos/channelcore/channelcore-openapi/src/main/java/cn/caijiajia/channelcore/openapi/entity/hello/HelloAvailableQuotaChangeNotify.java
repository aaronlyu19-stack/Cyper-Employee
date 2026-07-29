package cn.caijiajia.channelcore.openapi.entity.hello;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 收益明细
 *
 * @author wuxiaoxing
 * @date 2024/5/15 14:46
 */
@Data
@Accessors(chain = true)
public class HelloAvailableQuotaChangeNotify {
    /**
     * 授信申请编号
     */
    private String creditApplyId;
    /**
     * 变更前授信额度(授信总额度，非可用额度)单位:分
     */
    private Integer amountBeforeModify;
    /**
     * 变更后授信额度 (授信总额度，非可用额度)单位:分
     */
    private Integer amountAfterModify;
    /**
     * 变更前授信利率 12.5%->125000
     */
    private String interestBeforeModify;
    /**
     * 变更后授信利率 12.5%->125000
     */
    private String interestAfterModify;
    /**
     * 利率类型，1 日利率，2 月利率，3 年利率
     */
    private String rateCode;
    /**
     * 变更后授信有效期 2019-01-01 09:00:00
     */
    private String deadlineAfterModify;
    /**
     * 修改时间 2019-01-01 09:00:00
     */
    private String modifyDate;
    /**
     * 授信状态，0:正常 1:冻结 2:额度过期 3 无可用额度
     */
    private Integer status;
}
