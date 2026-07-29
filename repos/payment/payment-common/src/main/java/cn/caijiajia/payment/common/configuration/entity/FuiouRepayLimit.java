package cn.caijiajia.payment.common.configuration.entity;

import lombok.Data;

import java.util.List;

/**
 * @author LiLinZhi
 * @date 2017-10-24 下午7:09
 */
@Data
public class FuiouRepayLimit {

    /**
     * 签约手机号绑卡限制
     */
    private Integer bindCardCount;

    /**
     * 当日验卡次数限制
     */
    private Integer signFailedCount;

    /**
     * 当日余额不足扣款次数限制
     */
    private Integer dayMoneyLackCount;

    /**
     * 当月余额不足扣款次数限制
     */
    private Integer monthMoneyLackCount;

    /**
     * 代扣查询限制
     */
    private Integer queryLimit;

    /**
     * 余额不足话术, 默认: 余额不足
     */
    private String moneyLackMessage = "余额不足";

    /**
     * 交易未查到重查时间: 分钟
     */
    private Integer tradeNotFoundMinuteTime;

    /**
     * 代扣查询 未知状态 响应码列表
     */
    private List<String> repayQueryUnknownCodes;

    /**
     * 代扣查询 交易未查到 响应码列表
     */
    private List<String> repayQueryTradeNotFoundCodes;
}
