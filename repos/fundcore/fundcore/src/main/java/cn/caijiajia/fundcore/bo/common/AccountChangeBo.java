package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by huangshimin on 2020-12-23.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountChangeBo implements IBaseResult {

    /**
     * 资方名称
     */
    private String bank;

    /**
     * 授信申请号
     */
    private String applyNo;

    /**
     * 变更类型
     */
    private String changeType;

    /**
     * 资方客户编号
     */
    private String customerNo;

    /**
     * 变更时间
     */
    private Date changeTime;

    /**
     * 额度有效开始时间
     */
    private Date validityStartDate;

    /**
     * 额度有效结束时间
     */
    private Date validityEndDate;

    /**
     * 调价前利率
     */
    private BigDecimal changeBeforeRate;

    /**
     * 调价后利率
     */
    private BigDecimal changeAfterRate;

    /**
     * 原始额度
     */
    private Integer originalLimit;

    /**
     * 当前额度
     */
    private Integer currentLimit;

    /**
     * 资方流水号
     */
    private String serialNumber;

    /**
     * 返回信息
     */
    private JSONObject responseInfo;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

    /**
     * 状态
     */
    private StatusEnum status;

    /**
     * 盖帽前资方返回的授信额度
     */
    private Integer creditLimitBeforeCap;
}