package cn.caijiajia.fundcore.bo.fundcorebo;

import cn.caijiajia.bankgateway.common.form.ApplyCreditPortraitForm;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.ApplyCreditReq;
import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.contract.StandFlowContractElementBo;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.esign.IEsignRechargeBo;
import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankToken;
import cn.caijiajia.fundcore.bo.idcardchange.IdCardChangeResult;
import cn.caijiajia.fundcore.bo.trans.*;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.service.fundcore.credit.access.ICreditApplyBo;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import com.alibaba.fastjson.JSONObject;
import lombok.*;
import org.joda.time.DateTime;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendTransBo implements IEsignRechargeBo, ISyncTransferFlowBo, IDarkCheckTransBo,
        IFileNotifyTransBo, IWithdrawTransBo, IWipeOutTransBo, ISettlementTransBo, IBankToken, ICreditApplyBo, IBankBizSupport {

    private String biz_key;

    /**
     * 资方字段
     */
    @NotBlank
    @NotEmpty
    private String bank;

    private String assetId;

    /** 借据号（loan_receipt_no），秦农等资方传给银行侧的订单标识 */
    private String loanReceiptNo;

    /**
     * 当前处理的业务
     */
    private BizSupportEnum bizSupport;

    /**
     * 放款请求参数
     */
    private LendForm lendForm;

    /**
     * 合同类型
     */
    private String contractType;

    /**
     * 影像资料桶名
     */
    private String imageBucket;

    /**
     * 授信申请请求参数
     */
    private ApplyCreditReq applyCreditReq;

    /**
     * 联合建模-准入申请
     */
    private ApplyCreditPortraitForm applyCreditPortraitForm;

    /**
     * 放款过程中的参数
     */
    private LendProcessParam lendProcess;

    /**
     * 上传资料
     */
    private JSONObject uploadData;

    /**
     * 上传资料
     */
    private Map<String, String> imagesFile;

    /**
     * jsonObject List
     */
    private List<JSONObject> uploadDataList;

    /**
     * 体系化取数结果
     */
    private JSONObject dataJson;

    /**
     * 待生成ESign信息
     */
    private List<String> eSignInterfaceIds;

    /**
     * 通知合同名称列表
     */
    private List<String> contractNames;

    /**
     * 影像信息
     */
    private FileTransferBo fileTransferBo;

    /**
     * loan试算结果
     */
    private JSONObject loanTrialParams;

    private Integer warnTime = 2;

    private String collectionFilePath;

    /**
     * 合同编号
     */
    private String contractNo;

    /**
     * 当前业务执行阶段
     */
    private BizStageEnum curStage;

    /**
     * 传输流ID
     */
    private String flowSerial;

    /**
     * 传输请求ID
     */
    private String transferSeq;

    /**
     * token
     */
    private String accessToken;

    /**
     * code
     */
    private String code;

    /**
     * 资方状态
     */
    private OrderStatusExEnum fundStatus;

    /**
     * 用户影像信息
     */
    private ImageInfoResp imageInfoResp;

    /**
     * 是否为修复订单协议生成
     */
    private boolean fixEsignFlag = false;

    /**
     * 提额bo
     */
    private PromoteTransBo promoteTransBo;

    /**
     * 内外部拒绝原因
     */
    private Boolean insideReject = false;

    /**
     * 用户证件变更结果
     */
    private IdCardChangeResult idCardChangeResult;

    /**
     * 授信阶段上传影像资料路径中含日期
     */
    private String creditBizDate;

    /**
     * 放款阶段上传影像资料路径中含日期
     */
    private String lendBizDate;

    /**
     * 提额返回的信息
     */
    private CreditCommonResult creditCommonResult;

    private CreditContractInfo creditContractInfo;

    /**
     * 标准协议参数
     */
    private StandFlowContractElementBo standFlowContractElementBo;

    /**
     * 对客利率上限
     */
    private BigDecimal maxFundInterestRate;

    /**
     * 返回订单号
     *
     * @return
     */
    @Override
    public String getRawContent() {
        return this.getLendForm().getStageOrderNo();
    }

    /**
     * 返回用户身份证号码
     *
     * @return
     */
    @Override
    public String getUserIdCardNo() {
        return this.getLendForm().getIdNo();
    }

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }

    @Override
    public String getStageOrderNo() {
        return this.getLendForm().getStageOrderNo();
    }


    @Override
    public String getBizType() {
        return this.getLendForm().getBizType();
    }

    @Override
    public Date getRechargeDt() {
        Date rechargeDt = null;
        if (lendProcess != null && getBizSupport() != null) {
            switch (getBizSupport()) {
                case CREDIT:
                    rechargeDt = lendProcess.getCreditResult() != null ?
                            lendProcess.getCreditResult().getCreditDate() : DateTime.now().toDate();
                    break;
                case LEND:
                    rechargeDt = lendProcess.getLendResult() != null ?
                            lendProcess.getLendResult().getActualLendDt() : DateTime.now().toDate();
                    break;
                default:
            }
        }
        return rechargeDt == null ? DateTime.now().toDate() : rechargeDt;
    }

    /**
     * 获取申请号
     *
     * @return
     */
    public String getApplyNo() {
        if (getBizSupport() != null) {
            switch (getBizSupport()) {
                case CREDIT:
                case CREDIT_QUERY:
                case CREDIT_NOTIFY:
                case CREDIT_NOTIFY_BY_LEND:
                    return getCreditApplyNo();
                case LEND:
                case LEND_QUERY:
                case LEND_NOTIFY:
                    return getLendApplyNo();
                case PROMOTE_LIMIT:
                case CREDIT_LIMIT_ADJUST:
                    return getLendApplyNo();
                default:
                    return null;
            }
        }
        return null;
    }

    /**
     * 获取放款申请号
     *
     * @return
     */
    @Override
    public String getLendApplyNo() {
        QuotaHandleResult lendResult;
        if (lendProcess != null && (lendResult = lendProcess.getLendResult()) != null) {
            return lendResult.getApplyNo();
        }
        return Optional.ofNullable(getLendProcess()).map(LendProcessParam::getApplyNo).orElse(null);
    }

    /**
     * 获取授信申请号
     *
     * @return
     */
    @Override
    public String getCreditApplyNo() {
        CreditApplyResult creditResult;
        if (lendProcess != null && (creditResult = lendProcess.getCreditResult()) != null) {
            return creditResult.getApplyNo();
        }
        return Optional.ofNullable(getLendProcess()).map(LendProcessParam::getCreditApplyNo).orElse(null);
    }

    /**
     * 获取人行申请号
     *
     * @return
     */
    public String getPortraitApplyNo() {
        CreditPortraitResult creditResult;
        if (lendProcess != null && (creditResult = lendProcess.getCreditPortraitResult()) != null) {
            return creditResult.getApplyNo();
        }
        return Optional.ofNullable(getLendProcess()).map(LendProcessParam::getPortraitApplyNo).orElse(null);
    }

    /**
     * 获取提现结果
     *
     * @return
     */
    @Override
    public WithdrawHandleResult getWithdrawHandleResult() {
        if (this.lendProcess != null) {
            return this.lendProcess.getWithdrawHandleResult();
        }
        return null;
    }

    /**
     * 获取放款成功的日期
     *
     * @return
     */
    @Override
    public Date getBizDate() {
        if (this.lendProcess != null && this.lendProcess.getLendResult() != null) {
            if (this.lendProcess.getLendResult().getStatus() == StatusEnum.SUCCESS) {
                return this.lendProcess.getLendResult().getActualLendDt();
            }
        }
        return null;
    }

    /**
     * 设置提现结果
     *
     * @param result
     */
    @Override
    public void setWithdrawHandleResult(WithdrawHandleResult result) {
        if (this.lendProcess == null) {
            this.lendProcess = new LendProcessParam();
        }
        this.lendProcess.setWithdrawHandleResult(result);
    }

    /**
     * 获取抹账结果
     *
     * @return
     */
    @Override
    public WipeOutResult getWipeOutResult() {
        if (this.lendProcess != null) {
            return this.lendProcess.getWipeOutResult();
        }
        return null;
    }

    /**
     * 设置抹账结果
     *
     * @param result
     */
    @Override
    public void setWipeOutResult(WipeOutResult result) {
        if (this.lendProcess == null) {
            this.lendProcess = new LendProcessParam();
        }
        this.lendProcess.setWipeOutResult(result);
    }

    /**
     * 获取用户ID
     *
     * @return
     */
    @Override
    public String getUid() {
        return lendForm.getUid();
    }

    /**
     * 获取业务序号
     *
     * @return
     */
    @Override
    public String getBizSerial() {
        return lendForm.getBizSerial();
    }

    /**
     * 目标文件路径
     *
     * @return
     */
    @Override
    public String getDstPath() {
        if (this.lendProcess != null) {
            return this.lendProcess.getDstPath();
        }
        return null;
    }

    /**
     * sparkling策略返回
     */
    private SparklingStrategyOutBo sparklingStrategyOutBo;

    /**
     * 流程中的数据，上一个节点需要传给下一个节点的
     */
    private Map<String, Object> flowData;

    /**
     * 从资方拉取的还款计划
     */
    private RepayPlanStoreResult repayPlanStoreResult;

    /**
     * 是否是超放处理流程
     */
    private boolean isUltraOrderFixProcess = false;

    /**
     * 超放处理流程，借据开始日期 = bizDate
     */
    private Date UltraOrderLoanInterestStartDate;

    /**
     * 是否是轻资产状态修复流程
     */
    private boolean isLightOrderFixProcess = false;

    /**
     * payment 放款参数
     */
    private Map<String, Object> paymentLendParameters;

    /**
     * 担保模式 INDEPENDENT(独立担保) UNION(联合担保) UNSECURED（无担保）
     */
    private String guaranteeModel;

    /**
     * 授信和放款查询需要hold的时间
     */
    private String creditAndLendPausedRedisKey;

    /**
     * 协议补传排除场景
     */
    private String excludeScene;

    /**
     * 不需要生成协议
     */
    private boolean notGenerateContract = false;
    /**
     * 是否需要上传协议
     */
    private boolean isUploadContract = false;
    /**
     * 是否需要上传影像件
     */
    private boolean isUploadImage = false;
    /**
     * 授信申请调用时间
     */
    private Date creditApplyInvokeDate;
    /**
     * 灰度标识
     */
    private boolean contractMigrate = false;
    /**
     * 协议回灌Map
     */
    private Map<String, Object> contractSignLogMap;

    private String shareGroup;

    /**
     * 拒绝阶段
     * {@link cn.caijiajia.fundcore.enums.RejectPhaseEnum}
     */
    private String rejectPhase;

    /**
     * 准入结果
     */
    private CreditAccessResult creditAccessResult;

    /**
     * 是否已准入
     */
    private Boolean alreadyAccess = false;

    /**
     * 凭证 类型
     */
    private CertTypeEnum certTypeEnum;

    /**
     * 获取授信信息查询条件
     *
     * @return
     */
    public CreditInfoCondition getCreditInfoCondition() {
        CreditInfoCondition creditInfoCondition = new CreditInfoCondition();
        creditInfoCondition.setBank(getBank() != null ? getBank() : getLendForm().getBank());
        creditInfoCondition.setUid(getUid());
        creditInfoCondition.setShareGroup(getShareGroup());
        creditInfoCondition.setAssetId(getLendForm() != null && getLendForm().getAssetId() != null ? getLendForm().getAssetId() : getAssetId() != null ? getAssetId() : creditInfoCondition.getBank());
        return creditInfoCondition;
    }
}