package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 还款试算记录
 *
 * @author: wuqingwu
 * @create: 2025/02/13 18:45
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayTrialRecordBO {
    /**
     * 主键
     */
    private Long id;

    /**
     * 还款试算流水号
     */
    private String channelRepayTrialSerial;

    /**
     * API渠道
     */
    private String channel;

    /**
     * 渠道用户id
     */
    private String cuid;

    /**
     * 内部用户id
     */
    private String uid;

    /**
     * 渠道订单号
     */
    private String channelLoanId;

    /**
     * 数禾订单号
     */
    private String orderNo;

    /**
     * 还款期数，多个期数数组形式
     */
    private List<Integer> stages;

    /**
     * 还款方式，还款试算返回
     */
    private String repayMode;

    /**
     * 银行
     */
    private String bank;

    /**
     * 资方id
     */
    private String assetId;

    /**
     * 还款试算状态：FAIL：试算失败，SUCCESS：试算成功
     */
    private String repayTrialStatus;

    /**
     * 还款试算响应码
     */
    private ResponseEnum code;

    /**
     * 还款试算响信息
     */
    private String message;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
