package cn.caijiajia.fundcore.bo.fundcorebo;

import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanReceiptBo;
import cn.caijiajia.fundcore.bo.lend.FundLendOrderReq;
import cn.caijiajia.fundcore.bo.lend.FundLendOrderResp;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

/**
 * 放款过程中的result参数
 *
 * @author wangjingyuan
 * @Date 2019-04-22 10:07
 * @Version 1.0
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendProcessParam {
    /**
     * 借款用途
     */
    private String comUseType;
    /**
     * 订单号
     */
    private String stageOrder;

    /**
     * 放款金额lendProcess
     */
    private Integer amount;

    /**
     * 委托日期
     */
    private Date entrustDt;

    /**
     * 保单号
     */
    private String insurancePolicyNm;

    /**
     * 注册流水号
     */
    private String registerNo;

    /**
     * 资方流水号-还呗生成
     */
    private String applyNo;

    /**
     * 资方借据号-资方返回
     */
    private String loanNo;

    /**
     * 放款前试算节点 (FundStandardOutLendPreTrialProcess) 产出的最新 loanTrialNo。
     * 仅 Configs.lendPreTrialBanks 内资方走该路径会有值，其他资方为 null。
     */
    private String loanTrialNo;

    /**
     * 资方放款申请号-资方返回
     */
    private String fundLendApplyNo;

    /**
     * 合作方业务号
     */
    private String loanBizNo;

    /**
     * 文件上传结果
     */
    private UploadFileResult uploadFileResult;

    /**
     * 注册结果
     */
    private UserRegisterResult userRegisterResult;

    /**
     * 授信结果
     */
    private CreditApplyResult creditResult;
    /**
     * 联合建模注入结果
     */
    private CreditPortraitResult creditPortraitResult;
    /**
     * 准入结果
     */
    private CreditAccessResult creditAccessResult;
    /**
     * 浦发扩展字段
     */
    private JSONObject extParam;

    /**
     * 核身结果
     */
    private UserIdentifyCheckResult identifyCheckResult;

    /**
     * 组装后的授信申请参数
     */
    private CreditApplyInfoBo creditApplyInfo;

    /**
     * 组装后的放款申请
     */
    private QuotaHandleInfoBo quotaHandleInfoBo;

    /**
     * 放款结果
     */
    private QuotaHandleResult lendResult;

    /**
     * 人行信息
     */
    private LprApplyResult portraitResult;
    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 用户名
     */
    private String custName;

    /**
     * 用户openId
     */
    private String openId;

    /**
     * 授信申请号--非笔笔
     */
    private String creditApplyNo;
    /**
     * 授信申请号--非笔笔
     */
    private String portraitApplyNo;

    /**
     * 风控审核申请号
     */
    private String riskCheckNo;

    /**
     * SRCB 影像文件上传返回值
     */
    private Map<String, String> token;

    /**
     * 放款申请时间
     */
    private Date lendApplyTime;

    /**
     * 文件上传时间
     */
    private Date docTime;


    /**
     * 抹账结果
     */
    private WipeOutResult wipeOutResult;

    /**
     * 提现结果
     */
    private WithdrawHandleResult withdrawHandleResult;

    /**
     * 资金方创建放款订单请求
     */
    private FundLendOrderReq fundLendOrderReq;

    /**
     * 资金方创建放款订单结果
     */
    private FundLendOrderResp fundLendOrderResp;

    /**
     * 文件目标路径
     */
    private String dstPath;

    /**
     * 客户信息
     */
    private CustomerInfoResult customerInfoResult;


    /***
     * 还款卡(用于更换卡信息)
     */
    private String repayCardNo;

    /**
     * 进件文件url存储
     */
    private Map<String, String> applyFileUrl;

    /**
     * 对客利率
     */
    private BigDecimal annualFeeRate;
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
     * 大写金额
     */
    private String bigAmount;

    /**
     * 资方联合贷模式(资方联合放款为true,其余为false)
     */
    private Boolean uniteFlag;

    /**
     * 联合出资比例（联合贷场景）
     */
    private BigDecimal fundRatio;

    /**
     * 联合出资方全称
     */
    private String uniteFunderName;

    /**
     * 出资机构编码
     */
    private String uniteFunderCode;

    /**
     * 订单结束时间
     */
    private Date lendSuccessTime;

    /**
     * 订单总耗时/毫秒（成功）
     */
    private Long orderConsumeTime;

    /**
     * 是否联合贷
     */
    private Boolean jointLoan;

    /**
     * 联合贷当前处理的资方，联合行还是牵头行的流程
     */
    private String jointLoanCurBank;

    /**
     * 联合贷-联合行信息
     */
    private SubLoanReceiptBo jointBankBo;

    /**
     * 联合贷-牵头行信息
     */
    private SubLoanReceiptBo leadBankBo;

    /**
     * 预生成的放款申请流水号，目前使用方为小贷FBP订单
     */
    private String preGenLendApplyNo;

    /**
     * 资方合同号
     */
    private String contractNo;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
