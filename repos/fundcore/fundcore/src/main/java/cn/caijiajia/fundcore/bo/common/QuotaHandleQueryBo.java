package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 放款结果查询参数类
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 17:48
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
public class QuotaHandleQueryBo {

    /**
     * 用户Id
     */
    private String uid;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 申请号
     */
    private String applyNo;

    /**
     * 资方返回借据号
     */
    private String loanNo;

    /**
     * 资方返回合同号
     */
    private String contractNo;

    /**
     * 资方
     */
    private String bank;

    /**
     * 放款参数
     */
    private LendForm lendForm;

    /**
     * 取数参数
     */
    private JSONObject dataJson;

    /**
     * 订单委托日期
     */
    private Date entrustDt;

    /**
     * 授信申请号
     */
    private String creditApplyNo;

    /**
     * 身份证号
     */
    private String idCardNo;

    /**
     * 合作方业务号
     */
    private String loanBizNo;

    /**
     * 放款接口返回结果
     */
    private QuotaHandleResult quotaHandleResult;

    /**
     * 资金方用户id (openId)
     */
    private String bankAccountNo;

    /**
     * 授信返回结果
     */
    private CreditApplyResult creditResult;
    /**
     *上下文
     */
    private LendProcessParam lendProcessParam;
}
