/**
 *
 */
package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.constant.TransResultExtendKeys;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.resp.BpmInfoResp;
import cn.caijiajia.payment.common.resp.MerchInfoResp;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.dto.TransLogDto;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author gogogo
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class TransResult implements IBaseResult, ILogExtend {

    /**
     * 渠道返回的code , 数字类型
     */
    private Integer code;

    /**
     * 渠道方放回的 code ，上 code 非 int 类型会为 null ，建议使用下面 code 字段
     */
    private String payChannelRespCode;

    private Integer hbCode;
    /**
     * 渠道返回的描述
     */
    private String message;
    /**
     * 根据渠道返回结果，转化为还呗内部交易结果状态
     */
    private TransResultStatus result;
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

    /**
     * 审批流信息
     */
    private BpmInfoResp bpmInfoResp;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> logExtend = Maps.newHashMap();
        logExtend.put("code", code);
        logExtend.put("hbCode", hbCode);
        logExtend.put("message", message);
        logExtend.put("result", result);
        logExtend.put("transResultCode", transResultCode);
        logExtend.put("channels", channels);
        logExtend.put("extend", extend);
        logExtend.put("certificateType", certificateType);
        return logExtend;
    }

    /**
     * 构建扣款结果中扩展属性
     *
     * @param transLog
     */
    public void buildTransResultExtend(TransLogDto transLog) {
        try {
            if (this.extend == null) {
                this.extend = new JSONObject();
            }

            // 交易申请时间
            Date createdAt = transLog.getCreatedAt();
            this.extend.put(TransResultExtendKeys.TRANS_CHANNEL_APPLY_TIME, createdAt);
            // 交易终态时间
            Date finishAt = transLog.getFinishAt();
            if (finishAt != null) {
                this.extend.put(TransResultExtendKeys.TRANS_CHANNEL_FINAL_TIME, finishAt);
            }
        } catch (Exception e) {
            log.warn("RepayProcess buildTransResultExtend error transSerial={}", transLog.getTransSerial(), e);
        }
    }

    /**
     * 构建扣款结果中扩展属性
     *
     * @param transLogInfo
     */
    public void buildTransResultExtend(TransLogInfo transLogInfo) {
        try {
            if (this.extend == null) {
                this.extend = new JSONObject();
            }

            // 交易申请时间
            Date createdAt = transLogInfo.getCreatedAt();
            this.extend.put(TransResultExtendKeys.TRANS_CHANNEL_APPLY_TIME, createdAt);
            // 交易终态时间
            Date finishAt = transLogInfo.getFinishAt();
            if (finishAt != null) {
                this.extend.put(TransResultExtendKeys.TRANS_CHANNEL_FINAL_TIME, finishAt);
            }
        } catch (Exception e) {
            log.warn("RepayProcess buildTransResultExtend error transSerial={}", transLogInfo.getTransSerial(), e);
        }
    }

    public String getThirdInfo() {
        return thirdInfo;
    }

    public void setThirdInfo(String thirdInfo) {
        this.thirdInfo = thirdInfo;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public TransResultStatus getResult() {
        return result;
    }

    public void setResult(TransResultStatus result) {
        this.result = result;
    }

    public String getTransSerial() {
        return transSerial;
    }

    public void setTransSerial(String transSerial) {
        this.transSerial = transSerial;
    }

    public String getMerchSerial() {
        return merchSerial;
    }

    public void setMerchSerial(String merchSerial) {
        this.merchSerial = merchSerial;
    }

    public String getTransResultCode() {
        return transResultCode;
    }

    public void setTransResultCode(String transResultCode) {
        this.transResultCode = transResultCode;
    }

    public List<String> getChannels() {
        return channels;
    }

    public void setChannels(List<String> channels) {
        this.channels = channels;
    }
}
