package cn.caijiajia.hbloandeal.common.bo.repay.minotor;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

/**
 * 还款提交内容监控bo
 *
 * @author 刘豪
 * @date 2023/3/10 15:19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaySubmitRecord {

    /**
     * 错误code
     */
    private String errorCode;

    /**
     * 错误message
     */
    private String message;

    /**
     * 开发错误message
     */
    private String developmentMessage;

    /**
     * 用户Uid
     */
    private String uid;

    /**
     * 用户设备
     */
    private String cjjId;

    /**
     * 设备类型
     */
    private String osType;

    /**
     * 内部版本号
     */
    private String innVer;

    /**
     * 请求渠道
     */
    private String requestChannel;

    /**
     * 还款Token
     */
    private String repayLifeToken;

    /**
     * 还款订单类型
     * light,heavy
     */
    private String repayAssertType;

    /**
     * 是否还享花
     */
    private boolean enjoyPay;

    /**
     * 行为 bill账单页提交；check校验; submit提交; notice还款结果反馈;
     */
    private String actionType;

    /**
     * 还款入口 REPAY_DETAIL;SEVEN_DAY;TOTAL
     */
    private String repayEntrance;

    /**
     * 还款订单
     */
    private String repayOrderList;

    /**
     * 还款分期
     */
    private String repayStagePlan;

    /**
     * 还款资方信息
     */
    private String repayOrderBanks;

    /**
     * 订单待还金额
     */
    private Integer repayAmount;

    /**
     * 状态
     */
    private String status;
}
