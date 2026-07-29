package cn.caijiajia.accountingoperation.bo.reserverepay;


import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * <pre>
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/29
 */
@Builder
@Getter
@Setter
public class OfflineReserveProcessQueryBo {

    /**
     * 预约状态
     */
    protected String reserveStatus;
    /**
     * 当前分片
     */
    private Integer shardingItem;
    /**
     * 分片总数
     */
    private Integer shardingTotal;
    /**
     * 批次数
     */
    private Integer limit;
    /**
     * 开始时间
     */
    private Date startTime;
    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * 创建时间开始时间
     */
    private Date createTimeStart;

    /**
     * 创建时间结束时间
     */
    private Date createTimeEnd;

    /**
     * 邮件通知状态
     */
    private String emailStatus;

    /**
     * 短信通知状态
     */
    private String smsStatus;

    /**
     * 通知loancore核心状态
     */
    private String noticeStatus;

    /**
     * 状态列表
     */
    private List<String> reserveStatusList;

    /**
     * 错误码
     */
    private String errorCode;
}
