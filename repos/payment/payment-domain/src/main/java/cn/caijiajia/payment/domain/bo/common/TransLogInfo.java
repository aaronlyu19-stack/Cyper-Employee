package cn.caijiajia.payment.domain.bo.common;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019-03-27
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransLogInfo {

    /**
     * 操作类型,
     * EXTEND_KEY_OPERATE_TYPE_VALUE_PRE_SIGN_CONTRACT：预签约
     * EXTEND_KEY_OPERATE_TYPE_VALUE_DO_SIGN_CONTRACT：确定签约
     */
    public static final String EXTEND_KEY_OPERATE_TYPE = "operateType";
    public static final String EXTEND_KEY_OPERATE_TYPE_VALUE_PRE_SIGN_CONTRACT = "preSignContract";
    public static final String EXTEND_KEY_OPERATE_TYPE_VALUE_DO_SIGN_CONTRACT = "doSignContract";
    /**
     * 支付渠道响应 code ，如果返回的 code 非 int 类型使用此字段
     */
    public static final String EXTEND_KEY_PAY_CHANNEL_RESP_CODE = "payChannelRespCode";
    /**
     * 对账差异修复标识
     */
    public static final String EXTEND_KEY_PAY_RECON_DIFF_REPAIR_FLAG = "reconDiffRepairFlag";

    /**
     * 差异修复原因
     */
    public static final String EXTEND_KEY_PAY_RECON_DIFF_REPAIR_REASON = "reconDiffRepairReason";

    /**
     * 验证码
     */
    public static final String EXTEND_KEY_VERIFY_CODE = "verifyCode";

    /**
     * 分账信息
     */
    public static final String EXTEND_KEY_PAY_CHANNEL_MUL_SHARE_INFO_LIST = "payChannelMulShareInfoList";

    /**
     * 主键
     */
    private String transSerial;
    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * payment_trans 表主键
     */
    private String orderNo;

    /**
     * 第三方流水号
     */
    private String merchSerial;

    private String uid;
    /**
     * 用户姓名
     */
    private String name;
    /**
     * 银行卡号
     */
    private String cardNo;
    /**
     * 普通规模金额
     */
    private Integer amount;
    /**
     * 较大规模金额
     */
    private Long largeAmount;
    /**
     * 交易类型
     */
    private TransType transType;

    private String merchId;
    /**
     * 第三方支付渠道
     */
    private String thirdPartyChannel;

    /**
     * 结果
     */
    private TransResultStatus result;

    /**
     * 结果描述
     */
    private String message;

    /**
     * 第三方渠道结果
     */
    private String thirdPartyResult;

    /**
     * 三方支付流水号
     */
    private String thirdPartySerial;

    /**
     * 业务码
     */
    private String bizCode;

    private JSONObject extend;

    private Date createdAt;

    private Date thirdPartyDate;

    private Date merchDate;

    private BigDecimal fee;

    private String transactionChannelSource;

    private ThirdPartyChannel realChannel;

    private Integer code;

    private Date finishAt;

    private String bankInfo;

    private Integer hbCode;

    /**
     * 订单表主键
     */
    private String paymentTransSerial;

    private String certificateType;

    private String certificateNo;

    private String cardType;

    private BigDecimal realChannelCost;

    private Date thirdPartyPayTime;

    /**
     * 主体
     */
    private String entityType;

    public JSONObject fetchExtend() {
        if (extend == null) {
            extend = new JSONObject();
        }
        return extend;
    }

    public void paymentTransInfo2TransLogInfo4Init(PaymentTransInfo paymentTransInfo) {
        setUid(paymentTransInfo.getUid());
        setResult(TransResultStatus.valueOf(paymentTransInfo.getResult()));
        // 订单表流水号
        setOrderNo(paymentTransInfo.getOrderNo());
        setBizSerial(paymentTransInfo.getBizSerial());
        setMerchSerial(paymentTransInfo.getThirdPartyMerchSerial());
        setAmount(paymentTransInfo.getAmount().intValue());
        setLargeAmount(paymentTransInfo.getAmount());
        setTransType(TransType.valueOf(paymentTransInfo.getTransType()));
        setName(paymentTransInfo.getName());
        // 交易渠道来源
        if (!StringUtils.isBlank(paymentTransInfo.getTransactionChannelSource())) {
            setTransactionChannelSource(paymentTransInfo.getTransactionChannelSource());
        }
        setMerchId(paymentTransInfo.getThirdPartyMerchId());
        setBizCode(paymentTransInfo.getBizCode());
        setMerchDate(paymentTransInfo.getThirdPartyMerchDay());
        setThirdPartyChannel(paymentTransInfo.getThirdPartyChannel());
        setRealChannel(paymentTransInfo.getRealChannel());
        setCreatedAt(paymentTransInfo.getCreatedAt());
    }

    public void paymentTransInfo2This4UserPayFinalUpdate(PaymentTransInfo paymentTransInfo, JSONObject dbTransLogExtend) {
        setResult(TransResultStatus.valueOf(paymentTransInfo.getResult()));
        setThirdPartySerial(paymentTransInfo.getThirdPartySerial());
        setMessage(paymentTransInfo.getThirdPartyMessage());

        // 代扣扩展信息
        if (paymentTransInfo.getExtend() != null) {
            PaymentTransInfo.TransLog transLog = paymentTransInfo.getExtend().getTransLog();
            if (transLog != null
                    && !StringUtils.isBlank(transLog.getTransLogExtend())) {
                if (dbTransLogExtend == null) {
                    setExtend(JSONObject.parseObject(transLog.getTransLogExtend()));
                } else {
                    dbTransLogExtend.putAll(JSONObject.parseObject(transLog.getTransLogExtend()));
                    setExtend(dbTransLogExtend);
                }
            }
        }

        try {
            setCode(Integer.valueOf(paymentTransInfo.getThirdPartyCode()));
        } catch (Exception e) {
        }
    }

    public void paymentTransInfo2This4BindCardUpdate(PaymentTransInfo paymentTransInfo) {
        setResult(TransResultStatus.valueOf(paymentTransInfo.getResult()));
        setThirdPartySerial(paymentTransInfo.getThirdPartySerial());
        setMessage(paymentTransInfo.getThirdPartyMessage());
        PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
        PaymentTransInfo.TransLog transLog = extend.getTransLog();
        if(transLog != null && StringUtils.isNotBlank(transLog.getBankInfo())){
            setBankInfo(transLog.getBankInfo());
            transLog.setBankInfo(null);
        }
        setMerchDate(new Date());
        setHbCode(paymentTransInfo.getHbCode());
        setCode(NumberUtils.toInt(paymentTransInfo.getThirdPartyCode()));
    }
}
