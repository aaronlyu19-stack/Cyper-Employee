/**
 *
 */
package cn.caijiajia.payment.common.resp;

import cn.caijiajia.payment.common.enums.CertificateType;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.List;

/**
 * @author gogogo
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class UserPayResultResp {

    /**
     * 渠道返回的code , 数字类型
     */
    private Integer code;

    private Integer hbCode;
    /**
     * 渠道返回的描述
     */
    private String message;
    /**
     * 交易结果 枚举值：{@link cn.caijiajia.payment.common.constant.inner.TransResultStatus}
     * 对外只会返回三种状态
     *  终态：SUCCESS, FAILED
     *  处理中：UNKNOWN
     */
    private String transResultStatus;
    /**
     * 支付金额
     */
    private Integer amount;
    /**
     * 日志表流水号
     */
    private String transSerial;

    /**
     * 恒丰专用借据号，连连保存渠道方返回信息
     * 渠道返回的报文信息
     */
    private String thirdInfo;

    /**
     * 还呗 -> 渠道 （还呗在渠道的唯一流水号）
     */
    private String merchSerial;

    /**
     * 渠道返回的code , 字符类型
     */
    private String transResultCode;

    /**
     * 渠道列表
     */
    private List<String> channels;
    /**
     * 渠道 -> 还呗（渠道在还呗的唯一流水号）
     */
    private String thirdPartySerial;

    /**
     * 最新扣款渠道的商户号
     */
    private String merchId;

    /**
     * 交易开始时间
     */
    private Date orderStartTime;

    /**
     * 微信回调中使用open_id
     */
    private String certificateNo;

    private CertificateType certificateType;

    /**
     * 上游调支付接口时传递的交易流水号
     * 使用场景：上游对账时会使用该字段，不能为空
     * 需求：http://jira.caijj.net/browse/JYLC-2155
     */
    private String bizSerial;

    /**
     * 扩展属性
     */
    private JSONObject extend = new JSONObject();

    /**
     * 新代收流程 兼容 老流程使用
     */
    private String merchIdFullParam;

    /**
     * 分账商户号明细
     */
    private MerchInfoResp merchInfoResp;

}
