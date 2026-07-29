package cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend;

import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.MemBenefits;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.ServiceFeePlanInfo;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/12/12 16:31
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxLendTrialResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 4873820232689468430L;
    /**
     * 用户 ID
     * 智信引擎分配的合作方用户 ID
     */
    private String userId;

    /**
     * 申请单号
     * 同入参 申请单号
     */
    private String loanApplyNo;

    /**
     * 合作方借款流水
     * 若无，可以同值${loanApplyNo}
     */
    private String partnerLoanNo;

    /**
     * 结果
     * S 成功 F 失败
     */
    private String result;

    /**
     * 原因码
     * 失败有值
     */
    private String reasonCode;

    /**
     * 原因描述
     * 失败有值
     */
    private String reasonMsg;

    /**
     * 出借机构
     * 该笔借款对应出借机构名称
     */
    private String lender;

    /**
     * 增信机构
     * 担保/保险公司名称
     */
    private String enhancer;

    /**
     * 增信链接
     * 担保页面链接，链接需至少保 证 1 小时内有效
     */
    private String enhancerUrl;

    /**
     * 鉴权代码
     * 多出借机构时用于绑卡补鉴权，直接返回loanApplyNo
     */
    private String certificationCode;

    /**
     * 利率
     * 年化利率，浮点数，如利率为 5‰，则传 0.005，精度最大 6位,不传则为授信产品为准
     */
    private String yearRate;

    /**
     * 利率类型
     * 0 单利 1 复利,不传则为授信产品为准
     */
    private String rateType;

    /**
     * 协议参数
     * 试算成功后必填
     */
    private List<Agreement> agreementList;

    /**
     * 还款计划列表
     * 试算成功后必填，列表中为复 杂对象planInfo
     * 智信系统会计算剩余待还=应还-实还，并且会在前端展示给用户。因此对于每个费用项，请 返回满足以下条件的数据：
     * 1. 还款计划未结清时，应还 >= 实还
     * 2. 还款计划已结清时，应还 = 实还
     */
    private List<PlanInfo> planInfoList;


    /**
     * 支持模式
     * <p>
     * OB:新模式 OP:传统模式 BP: 新模式+传统模式
     * <p>
     * 客户无法售卖权益：OP
     * 客户允许售卖权益卡：BP
     * 只能路由权益模式：OB【暂时没有这个场景】
     */
    private String supportModel;

    /**
     * 权益信息
     */
    private MemBenefits memBenefits;

    /**
     * 新模式还款计划列表，即24%+权益的还款计划
     */
    private List<PlanInfo> benPlanInfoList;

    /**
     * 权益模式下借据年利率，支持权益模式下必填，浮点数，如利率为5‰，则传0.005，精度最大6位
     */
    private String benLoanYearRate;

    /**
     * 权益还款计划
     */
    private List<ServiceFeePlanInfo> serviceFeePlanInfoList;
}
