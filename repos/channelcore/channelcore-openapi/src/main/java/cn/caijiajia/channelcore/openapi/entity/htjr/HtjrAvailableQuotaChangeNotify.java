package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 调额调价回调通知
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HtjrAvailableQuotaChangeNotify implements Serializable {

    private static final long serialVersionUID = 3506895437365316477L;
    /**
     * 用户ID
     */
    private String userId;
    /**
     * 额度变更类型 L：额度变更、R：利率变更
     */
    private List<String> limitUpdateTypeList;

    /**
     * 额度状态
     */
    private String status;
    /**
     * 额度类型
     */
    private String limitType;
    /**
     * 当前授信额度
     */
    private Integer creditLimitNow;

    /**
     * 原来的授信额度
     */
    private Integer creditLimitBefore;

    /**
     * 当前可用额度
     */
    private Integer remainLimit;

    /**
     * 额度到期日 格式：yyyyMMdd
     */
    private Date limitExpireDate;

    /**
     * 当前日利率
     */
    private String dayRateNow;

    /**
     * 当前年利率
     */
    private String annualRateNow;

    /**
     * 原来日利率
     */
    private String dayRateBefore;

    /**
     * 原来年利率
     */
    private String annualRateBefore;


}
