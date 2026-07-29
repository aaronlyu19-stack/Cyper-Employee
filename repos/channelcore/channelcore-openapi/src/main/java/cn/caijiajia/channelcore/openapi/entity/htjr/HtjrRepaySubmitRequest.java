package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import java.util.List;

/**
 * 还款提交请求
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HtjrRepaySubmitRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 6871122964017944451L;
    /**
     * 用户ID	OPPO侧用户ID
     */
    private String userId;
    /**
     * OPPO平台还款流水号	每次还款请求会生成新的流水号
     */
    private String transNo;
    /**
     * 还款类型
     * PRE：提前还款
     * DO：正常还款
     */
    private String repayType;
    /**
     * 总还款金额	优惠后的金额
     */
    private Integer totalAmount;
    /**
     * 绑卡ID
     */
    private String bankCardId;
    /**
     * 短信验证码序列号
     */
    private String serialNo;
    /**
     * 短信验证码
     */
    private String smsCode;
    /**
     * 回调通知接口
     */
    private String notifyUrl;
    /**
     * 设备信息，详见字段详情
     */
    private HtjrDeviceInfo deviceInfo;
    /**
     * 还款列表
     */
    private List<HtjrRepayInfo> repayList;

}
