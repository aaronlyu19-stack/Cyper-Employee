package cn.caijiajia.hbloandeal.common.req.enjoypay;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 还享花 提交借款请求
 *
 * @author wangtingting
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepaySubmitReq {

    /**
     * 动码
     */
    String vcode;

    /**
     * 动码流水
     */
    String seqNo;

    /**
     * 还款金额
     */
    Integer repayAmount;

    /**
     * 溢缴款
     */
    Integer overPayment;

    /**
     * 卡Id
     */
    String cardId;

    /**
     * 动码场景
     */
    String scene;

    /**
     * 手机号
     */
    String mobile;

    boolean defaultSelected;

    /**
     * 还款优惠券
     */
    String couponId;

    /**
     * 优惠券优惠金额
     */
    Integer couponValue;

    /**
     * 还款优惠券类型
     */
    String couponType;


    /**
     * 账期列表
     */
    private List<String> billCycleList;

    /**
     * 信息采集事件
     * */
    private String event;

    /**
     * 信息采集correlationId
     * */
    private String correlationId;

    /**
     * 信息采集behaviorId
     */
    private String behaviorId;

    /**
     * 信息采集traceid
     */
    @JSONField(name="traceid")
    private String traceId;
}

