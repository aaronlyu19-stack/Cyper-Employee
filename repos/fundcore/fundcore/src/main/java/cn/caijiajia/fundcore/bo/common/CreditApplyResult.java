package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 授信申请结果类
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 17:12
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditApplyResult implements IBaseResult {

    /**
     * 授信申请成功与否
     */
    private StatusEnum status;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

    /**
     * 授信失败原因
     */
    private String reason;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 授信额度（单位：分）
     */
    private Integer limitAmt;

    /**
     * 盖帽前资方返回的授信额度（单位：分）
     */
    private Integer creditLimitBeforeCap;

    /**
     * 授信可用额度（单位：分）
     */
    private Integer availLimitAmt;

    /**
     * 盖帽前资方返回的可用额度（单位：分）
     */
    private Integer creditAvailableLimitBeforeCap;

    /**
     * 资方
     */
    private String bank;

    /**
     * 文件名
     */
    private String name;

    /**
     * 授信申请号
     */
    private String applyNo;

    /**
     * 授信编号-- 笔笔授信
     */
    private String creditNo;

    /**
     * 客户唯一标识
     */
    private String openId;

    /**
     * 申请日期
     */
    private Date applyDate;

    /**
     * 授信日期
     */
    private Date creditDate;

    /**
     * 授信终止日期
     */
    private Date creditEndDt;

    /**
     * 存储授信返回的其他信息
     * @return
     */
    private JSONObject respJson;

    /**
     * 账号
     */
    private String certNo;

    /**
     * 授信合同编号
     */
    private String creditContractNo;
    /**
     * 合同签订类型
     */
    private String signType;
    /**
     * 授信单号
     */
    private String rcOrderId;

    /**
     * agent 区分新老用户
     */
    private String agent;

    /**
     * 用户状态
     */
    private String accountStatus;


    /**
     * 年利率
     */
    private BigDecimal interestRate;

    /**
     * 可用状态 0-无效 1-有效
     */
    private String validStatus;

    /**
     * 资方状态码
     */
    private String fundStatusCode;

    /**
     * 是否可重试code
     */
    private YesNoEnum retryCreditApplyCode;

    /**
     * 协议参数
     */
    private String bankCreditContractNo;

    /**
     * 临时总额度
     */
    private Integer temporaryTotalLimit;

    /**
     * 临时可用额度
     */
    private Integer temporaryAvailableLimit;

    /**
     * 临额到期日yyyy-MM-dd
     */
    private String temporaryDueDate;

    /**
     * 资方账户编号
     */
    private String bankAccountNo;

    /**
     * 资方准入流水号（如翼支付 outFlowNo），授信查询/申请响应脚本填充；
     * 随 CreditApplyResult 序列化到 credit_info.response_info 持久化，
     * 后续支持银行查询、绑卡、借款等接口通过反序列化 CreditApplyResult 取回透传给资方
     */
    private String fundSerialNo;


    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
