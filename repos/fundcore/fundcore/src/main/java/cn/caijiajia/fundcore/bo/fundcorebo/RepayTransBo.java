package cn.caijiajia.fundcore.bo.fundcorebo;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.ContractNoSyncResponse;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankToken;
import cn.caijiajia.fundcore.bo.trans.IBankBizSupport;
import cn.caijiajia.fundcore.bo.trans.IDarkCheckTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.repay.RepaymentTypeEnum;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 还款流程参数
 *
 * @Author wangjingyuan
 * @Date 2019-06-04 17:35
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayTransBo implements IBankBizSupport, IBankToken, IDarkCheckTransBo {

    /**
     * 新的对资还款校验规则配置项
     */
    private FundConfigFundRepayRule fundConfigFundRepayRule;

    /**
     * 当前处理的业务
     */
    private BizSupportEnum bizSupport;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 资方
     */
    private String bank;

    /**
     * assetId
     */
    private String assetId;

    /**
     * uid
     */
    private String uid;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 借据号
     */
    private String loanNo;

    /**
     * 还款申请号
     */
    private String repayApplyNo;

    /**
     * 申请流水号
     */
    private String requestNo;

    /**
     * 还款请求参数
     */
    private RepayReq repayReq;

    /**
     * 取数参数
     */
    private JSONObject dataJson;

    /**
     * 还款期次
     */
    private List<Integer> stageNoList;

    /**
     * 还款结果
     */
    private RepayResult repayResult;
    /**
     * 还款校验结果
     */
    private Map<String, Integer> resultMap;

    /**
     * 还款试算结果
     */
    private RepayTrialResp repayTrialResp;

    /**
     * 是否结清
     */
    private Boolean settle;

    /**
     * 是否逾期
     */
    private boolean isOverDue = false;

    /**
     * 还款时间
     */
    private Date repayDate;

    /**
     * 还款总金额（分）
     */
    private Integer amount;

    /**
     * 还款本金
     */
    private Integer principal;

    /**
     * 资方分账金额-三分分账
     */
    private Integer splitAmount;

    /**
     * 还款流程扩展参数
     */
    private Map<String, String> repayExtParam;

    /**
     * 记录是否代偿
     */
    private Boolean isMargin;

    /**
     * token
     */
    private String accessToken;

    /**
     * 用户资方唯一标识
     */
    private String openId;

    /**
     * 资金方用户id  (openId)
     */
    private String bankAccountNo;

    /**
     * 还款总期数
     */
    private Integer totalStage;

    /**
     * 还款计划列表
     */
    private List<String> stagePlanNos;

    /**
     * 用户绑定银行卡编号
     */
    private Integer cardIndex;

    /**
     * 账单id列表
     */
    private List<String> repayIdList;

    /**
     * 还款分期
     */
    private List<StagePlan> stagePlans;

    /**
     * 第三方扣款渠道
     */
    private String deductChannel;

    /**
     * 还款方式：线上/线下
     */
    private boolean online;

    /**
     * 是否为线上还款
     */
    private Boolean onLineRepay;

    /**
     * 扣款协议渠道号
     */
    private PaymentContractNoResp paymentContractNoResp;

    /**
     * 是否资方扣款
     */
    private Boolean fundDeduction;

    /**
     * sparkling策略返回
     */
    private SparklingStrategyOutBo sparklingStrategyOutBo;

    /**
     * 第三方扣款流水号
     */
    private String thidPartSerial;


    /**
     * 第三方扣款流水号
     */
    private String merchTransSerial;

    /**
     * 放款申请号
     */
    private String transSerial;
    /**
     * 还款确认结果
     */
    private RepayConfirmResult repayConfirmResult;

    /**
     * 还款方式
     */
    private RepayWay repayWay;

    /**
     * 协议支付号
     */
    private CreditContractInfo creditContractInfo;

    /**
     * 协议支付号列表
     */
    private List<CreditContractInfo> creditContractInfos;

    /**
     * 只有灵活还款场景会设置
     */
    private RepaymentTypeEnum repaymentType;

    /**
     * 还款申请前资方结果
     */
    private PreRepayResult preRepayResult;

    /**
     * 黑暗期检查扩展参数
     *
     * @return
     */
    private Map<String, Object> darkCheckExtInfoMap;

    /**
     * 交易类型，根据不同接口来区分，对应TransType: INCOME 和 REPAY
     */
    private String transType;

    /**
     * 清算交易编号
     */
    private String settlementSerial;

    /**
     * 担保模式 INDEPENDENT(独立担保) UNION(联合担保) UNSECURED（无担保）
     */
    private String guaranteeModel;

    /**
     * 是否断直连，朴道/联保，都是断直连
     */
    private boolean cutLineUnionFlag;

    /**
     * 还款查询暂停的redisKey
     */
    private String repayPausedRedisKey;

    /**
     * 还款申请金额 （用于资方扣款不返扣款总金额）
     */
    private Integer repayApplyAmount;

    /**
     * 协议号同步时生成的申请号
     */
    private String syncContractNoApplyNo;

    /**
     * 是否减免成功
     */
    private boolean derateSuccess;

    /**
     * 已分账资方金额
     */
    private Integer bankAmount;

    /**
     * 已分账数禾金额
     */
    private Integer shuHeAmount;

    /**
     * payment扣款金额
     */
    private BigDecimal deductAmount;

    /**
     * payment扣款-分账金额
     */
    private BigDecimal shareAmount;

    /**
     * payment扣款结果
     */
    private TransLogResp paymentResult;

    private String shareGroup;

    /**
     * 拒绝阶段
     * {@link cn.caijiajia.fundcore.enums.RejectPhaseEnum}
     */
    private String rejectPhase;

    /**
     * 还款开始时间
     */
    private Date repayStartTime;

    /**
     * 还款申请失败状态码
     */
    private String repayApplyFailCode;

    /**
     * 还款申请失败原因
     */
    private String repayApplyFailMsg;

    /**
     * 还款提交卡对应的手机号信息
     */
    private String repayCardMobile;

    private ContractNoSyncResponse contractNoSyncResponse;

    public CreditInfoCondition getCreditInfoCondition() {
        CreditInfoCondition creditInfoCondition = new CreditInfoCondition();
        creditInfoCondition.setBank(getBank() != null ? getBank() : getRepayReq().getBank());
        creditInfoCondition.setUid(getUid());
        creditInfoCondition.setShareGroup(getShareGroup());
        creditInfoCondition.setAssetId(getAssetId() != null ? getAssetId() : creditInfoCondition.getBank());
        return creditInfoCondition;
    }

    /**
     *  还款校验灰度标志
     */
    private boolean repayCheckGrayFlag;

    /**
     * true-标准还款或入账
     */
    private Boolean standardRepay;

    /**
     * 试算来源，默认是业务流程中还款试算（可为空），如果是repayTrial或者commonRepayTrial，则表示是接口调用还款试算，
     * 用于解决两种不同场景下试算金额单位问题
     *  INTERFACE_CALL：接口调用
     */
    private String repayTrialSource;

    /**
     * 合作主体
     */
    private String collaborativeEntity;

    /**
     * 是否联合贷
     */
    private Boolean jointLoan;

    /**
     * 联合贷牵头行bank
     */
    private String leadBank;

    /**
     * creditInfo.creditNo
     * 联合贷场景下是小贷的用户编号
     */
    private String creditNo;

    /**
     * 还款卡是否等于放款卡
     */
    private boolean repayCardNoEqualsLendCardNo;

    /**
     * 是否是动码后置资方
     */
    private boolean vcodePostpositionAsset;


}
