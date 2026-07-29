package cn.caijiajia.fundcore.feign.payment.req;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * payment请求报文（未加密）
 *
 * @Author wangjingyuan
 * @Date 2019-06-04 18:25
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 业务编码-资方
     */
    private String bizCode;

    /**
     * 金额
     */
    private Integer amount;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 姓名
     */
    private String name;

    /**
     * 卡类型
     */
    private String cardType;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 证件类型
     */
    private String certificateType;

    /**
     * 证件号码
     */
    private String certificateNo;

    /**
     * 分润金额
     */
    private List<Integer> shareAmounts;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
