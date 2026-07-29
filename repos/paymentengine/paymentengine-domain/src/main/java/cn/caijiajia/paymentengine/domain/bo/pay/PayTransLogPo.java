package cn.caijiajia.paymentengine.domain.bo.pay;

import cn.caijiajia.paymentengine.common.enums.PayTypeEnum;
import cn.caijiajia.paymentengine.common.enums.StatusEnum;
import cn.caijiajia.paymentengine.common.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2018/12/16
 * Time:下午9:41
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class PayTransLogPo {
    /*
     * 支付类型
     * */
    private PayTypeEnum payType;
    /*
     * 业务流水号
     * */
    private String bizSerial;
    /*
     * 用户UID
     * */
    private String uid;
    /*
     * 支付参数
     * */
    private JSONObject payParameter;
    /*
     * 支付值
     * */
    private Integer amount;
    /*
     * 支付流水号
     * */
    private String payId;
    /*
     * 状态
     * */
    private StatusEnum status;
    /*
     * 支付结果
     * */
    private TransResultStatus result;
    /*
     * 操作返回错误信息
     * */
    private String message;
    /*
     * 支付账户或卡号或uid
     * */
    private String payAccount;
}
