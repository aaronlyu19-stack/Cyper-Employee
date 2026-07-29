package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.bo.cutline.pdfundcore.ApplyLendResp;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanReceiptBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 额度支用信息结果类
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 15:12
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuotaHandleResult implements IBaseResult {

    /**
     * 额度支用是否受理成功
     */
    private StatusEnum status;

    /**
     * 放款订单号
     */
    private String orderNo;

    /**
     * 实际放款日期
     */
    private Date actualLendDt;

    /**
     * 资方借据号
     */
    private String loanNo;

    /**
     * 资方生成合同号
     */
    private String contractNo;

    /**
     * 申请流水号
     */
    private String applyNo;

    /**
     * 资方放款返回的放款流水号
     */
    private String fundLendApplyNo;

    /**
     * 产品编号
     */
    private String assetId;

    /**
     * 支用金额
     */
    private Integer useAmt;

    /**
     * 支用金额
     */
    private Integer availLimitAmt;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

    /**
     * 基准利率（LPR）
     */
    private String lpr;

    /**
     * 放款申请时传的日期
     */
    private Date applyDate;

    /**
     * 年利率(例如：7.8)
     */
    private BigDecimal interestRate;

    /**
     * 信托计划账号
     */
    private String trustAccountNo;


    /**
     * 合作方业务号
     */
    private String loanBizNo;

    /**
     * 借款结果扩展参数
     */
    private Map<String, String> lendExtParam;

    /**
     * 资方年利率(例如：7.8)
     */
    private BigDecimal fundInterestRate;

    /**
     * 资方起息日 yyyy-MM-dd：针对与放款日不是同一天的资方
     */
    private Date billingDate;

    /**
     * 协议下载地址
     *
     * @return
     */
    private String contractDownloadUrl;

    /**
     * 表单编号
     */
    private String formNO;

    /**
     * 资方状态码
     */
    private String fundStatusCode;

    /**
     * 可重试放款申请返回码
     */
    private YesNoEnum retryLendApplyCode;

    /**
     * 断直连模式
     */
    private String cutLineMode;

    /**
     * 执行模式
     */
    private String executeMode;
    /**
     * 放款申请结果
     */
    private ApplyLendResp applyLendResp;

    /***
     * 断直连放款业务流水号
     */
    private String cutLineBizSerial;

    /**
     * ：0:首借 1:复借
     */
    private String isFirstLoan;

    /**
     * 0:非资方联合放款 1:资方联合放款
     */
    private String uniteFlag;

    /**
     * 联合贷资方出资比例
     */
    private BigDecimal fundRatio;

    /**
     * 联合贷参与资金方名称
     */
    private String fundName;

    /**
     * 联合贷参与资方code
     */
    private String fundCode;

    /**
     * 交易模式
     */
    private String tradeModel;

    /**
     * 是否需要校验资方放款结果
     */
    private YesNoEnum needCheckLendResult;

    /**
     * 联合贷子借据信息，
     * key为bank
     * value为子借据信息
     */
    private List<SubLoanReceiptBo> subLoanReceiptBoList;

    /**
     * 资方名称,适用于背后实际放款资方名称
     */
    private String variableBankName;

    /**
     * 资方名称,适用于背后实际放款资方名称code
     */
    private String variableBankCode;

    /**
     * 联合贷参与资金方名称
     */
    private String uniteFunderName;

    /**
     * 联合贷参与资方code
     */
    private String uniteFunderCode;

    /**
     * 联合贷资方出资比例
     */
    private String unitFundRatio;


    /**
     * 放款申请状态
     * 例如（ZGCBANK,资方放款申请时，四要素鉴权失败，核心系统不落数，放款查询接口查不到对应的订单）
     * 基于此情况，资方放款申请时返回状态为"FAIL"，结合此状态和放款查询规定的固定返回码，将放款查询的状态置为失败
     */
    private String lendApplyStatus;

    /**
     * 权益订单号
     */
    private String benefitNo;


    /**
     * 支付渠道交易流水号
     */
    private String merchTransSerial;

    /**
     * 三方交易流水号
     */
    private String thirdPartySerial;


    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }


}
