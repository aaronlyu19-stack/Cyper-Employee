package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.util.List;

/**
 * 鉴权方式查询请求
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HtjrVerifyTypeQueryRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -3529070672139301846L;
    /**
     * 用户ID
     */
    private String userId;
    /**
     * 鉴权环节 枚举值：
     * 借款：LOAN
     * 还款：REPAY
     */
    private String sceneType;
    /**
     * 预借款编号
     */
    private String preLoanNo;
    /**
     * 借款单号
     */
    private List<String> loanNo;
    /**
     * 借款金额
     */
    private Long loanAmount;
    /**
     * 还款方式
     * FIXED_INSTALLMENT	等额本息
     * FIXED_PRINCIPAL	等额本金
     * FIXED_PRINCIPAL_INSTALLMENT	等本等息
     * EQUAL_REPAY_AMOUNT	等额还款
     * INTEREST_FIRST	先息后本
     */
    private String repayMethod;
    /**
     * 借款期数
     */
    private Integer totalTerm;
    /**
     * 借款用途
     */
    private String loanUse;
    /**
     * 绑卡Id
     */
    private String bankCardId;
    /**
     * 优惠券码ID
     */
    private String couponNo;
    /**
     * 设备信息
     */
    private HtjrDeviceInfo deviceInfo;
    /**
     * 风控字段
     */
    private Object riskData;
    /**
     * 扩展信息
     */
    private JSONObject extendInfo;

}
