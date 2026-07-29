package cn.caijiajia.repayengine.domain.bill.repayment;

import cn.caijiajia.repayengine.common.enums.PayType;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/**
 * @author shehong
 * @date 2018/11/29
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepaymentPayItem {

    /**
     * 支付方式:wechatpay-微信支付,alipay-支付宝, card-银行卡,coupon-优惠券,account:账户余额
     */
    private PayType payType;

    /**
     * ⽀付凭证号(如果是card⽅式，此处为cardId，如果是溢缴款方式，此处应为溢缴款账户)
     */
    private String payInstrumentNo;

    /**
     * ⽀付金额
     */
    private Integer payAmount;

    /**
     * 扩展信息
     */
    private String extInfo;

    public void extendPut(String key, String value) {
        JSONObject extend = null;
        if (StringUtils.isBlank(extInfo)) {
            extend = new JSONObject();
        } else {
            extend = JSON.parseObject(extInfo);
        }
        extend.put(key, value);
        extInfo = extend.toJSONString();
    }

    public String extendGet(String key){
        if(StringUtils.isBlank(extInfo)){
            return null;
        }
        JSONObject extend = JSON.parseObject(extInfo);
        return extend.get(key).toString();
    }
}
