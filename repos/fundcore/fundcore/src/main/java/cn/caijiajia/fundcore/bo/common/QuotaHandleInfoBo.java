package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 额度支用信息参数类
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 15:12
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
public class QuotaHandleInfoBo {

    /**
     * 申请流水号
     */
    private String applyNo;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 订单委托日期
     */
    private Date entrustDt;

    /**
     * 支持的资方类型
     */
    private String bank;

    /**
     * 支用金额-分
     */
    private Integer useAmt;

    /**
     * 体系化取数结果
     */
    private JSONObject dataJson;

    /**
     * 关联请求
     */
    private String transferReq;

    /**
     * 授信编号
     */
    private String creditNo;

    /**
     * 授信申请号
     */
    private String creditApplyNo;

    /**
     * 借款试算流水号
     * 来源：放款试算节点 (FundStandardOutLendPreTrialProcess) 写入 LendProcessParam.loanTrialNo，
     *      由 FundStandardOutLendApplyProcess 在构造本对象时透传。
     * 用途：CommonQuotaHandleService 拼装 dataJson 时携带给资方。
     */
    private String loanTrialNo;

    /**
     * 授信合同号
     */
    private String creditContractNo;

    /**
     * 申请时间
     */
    private Date applyDt;

    /**
     * 文件上传的时间
     */
    private Date docTime;

    private LendForm lendForm;

    private LendProcessParam lendProcessParam;

    /**
     * 资金方订单号  (分期乐先生成订单，再拿这个订单去申请放款)
     */
    private String fundOrderNo;

    /**
     * 共享协议卡签约信息
     */
    private CreditContractInfo creditContractInfo;

    private UploadFaceImageInfoBo uploadFaceImageInfoBo;

    /**
     * 对客利率上限
     */
    private BigDecimal maxFundInterestRate;



}
