package cn.caijiajia.hbloandeal.common.req.enjoypay;

import cn.caijiajia.hbloandeal.common.resp.enjoypay.PreRepaySubmitResp;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 还享花 还款校验请求
 *
 * @author wangtingting
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayCheckReq {

    /**
     * 还款卡Id
     */
    String cardId;

    /**
     * 是否选择溢缴款
     */
    boolean defaultSelected;

    /**
     * 用户手机号
     */
    String mobile;

    /**
     * 溢缴款金额
     */
    Integer overPayment;

    /**
     * 还款方式
     */
    String payType;

    /**
     * 还款金额
     */
    Integer repayAmount;

    /**
     * 微信还款参数
     */
    PreRepaySubmitResp.WechatPayMethod wechatPayMethod;

    /**
     * 还款优惠券
     */
    String couponId;

    /**
     * 优惠券优惠金额
     */
    Integer couponValue;

    /**
     * 优惠券类型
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

