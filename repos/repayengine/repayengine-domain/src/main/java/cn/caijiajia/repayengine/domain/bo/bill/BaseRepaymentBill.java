package cn.caijiajia.repayengine.domain.bo.bill;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepaymentBillType;
import cn.caijiajia.repayengine.common.vo.DeductDetailInfo;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.route.RepayChannelStrategyResp;
import cn.caijiajia.repayengine.domain.bo.strategy.DeductStrategyOutputBo;
import cn.caijiajia.repayengine.domain.bo.strategy.RepayStrategyOutputBo;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2018/12/13
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaseRepaymentBill {

    private Map<String, List<StagePlanItem>> stageOrderItemMap;

    /**
     * 匹配的订单、分期信息
     */
    private List<StageOrderItem> stageOrderItemList;

    /**
     * 蚁盾决策结果
     */
    private RepayChannelStrategyResp repayChannelStrategyResp;

    /**
     * 扣款渠道策略结果
     */
    private List<DeductStrategyOutputBo> deductChannelStrategyBoList;

    /**
     * 资方
     */
    public BankEnum assetBank;

    /**
     * 资产包
     */
    public String assetId;

    /**
     * 用户 ID
     */
    private String uid;

    /**
     * 还款申请号
     */
    private String repayApplyNo;

    /**
     * 还款单号
     */
    private String repaymentBillNo;

    /**
     * 第一次生成还款单时的还款单号
     * 使用场景：
     * 还款单和还款试算单关联关系
     * 生命周期：初始化-首次生成还款单生成后续一直存放在 bizflow 上下文中，销毁-bizflow 执行结束
     */
    private String repaymentBillBaseNo;

    /**
     * 还款单顺序号，默认1，按照还款模式拆单后递增
     */
    private Integer repaymentBillSeqNo;

    /**
     * 还款单原始拆分金额
     */
    private int repayAmount;

    /**
     * 当前还款单已拆分金额(扣款单拆分使用)
     */
    private int splitAmount;

    /**
     * 是否已拆分deductbill bizflow 流程使用
     */
    private Boolean splitDeduct;

    /**
     * 是否已进行扣款渠道选择流程(通过策略或非策略方式)
     * null - 尚未执行渠道选择流程
     * False - 正在进行渠道选择流程
     * True - 已完成渠道选择流程
     */
    private Boolean decisionRoute;

    /**
     * 当前还款单待拆分金额(扣款单拆分使用)
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private int unSplitAmount;
    /**
     * 当前还款单已扣款金额(扣款使用)
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    private int deductAmount;

    /**
     * 当前还款单待扣款金额(扣款使用)
     */
    private int unDeductAmount;

    /**
     * 还款单类型:byStagePlan,byAmount
     */
    private RepayCategory repayType;

    /**
     * 是否要按顺序执行，按照还款模式策略拆分的还款单该值为true
     */
    private Boolean repayBySeq;

    /**
     * 处理理状态:
     */
    private RepayStatus repayStatus;

    /**
     * 操作应用
     */
    private String operator;

    /**
     * bill类型:代偿，本息担保费，正常的
     */
    private RepaymentBillType repaymentBillType;

    /**
     * 扣款单列表
     */
    private List<BaseDeductBill> deductBillList;
    /**
     * 线下还款扣款明细
     */
    private List<DeductDetailInfo> deductDetailInfos;

    /**
     * 还款项集合
     */
    private List<RepaymentStagePlanItem> stagePlanItemList;

    /**
     * 扣款单扩展项
     */
    private DeductBillExtInfo deductBillExtInfo;

    public DeductBillExtInfo fetchExtInfo() {
        if (deductBillExtInfo == null) {
            deductBillExtInfo = DeductBillExtInfo.deepClone(null);
        }
        return deductBillExtInfo;
    }

    /**
     * 安全获取扣款单列表
     * 已废弃：Vh3.1.0
     */
    @Deprecated
    public List<BaseDeductBill> fetchExtInfos() {
        if (deductBillList == null) {
            deductBillList = Lists.newArrayList();
        }
        return deductBillList;
    }

    /**
     * 轻资产打包还款新增
     * 并发处理时单还款单完成标识，true，处理失败则为false
     * 打包还款时，部分订单成功就进行还款，失败的不进行还款。避免打包还款因一个订单有问题导致所有订单都失败。
     */
    private Boolean lightAssetFinishedflag;

    /**
     * 重资产v4.0.0新增
     * 是否处理失败：true，false
     * preRepay拦截、还款试算失败时为true
     */
    private Boolean heavyAssetFailedflag;

    /**
     * 还款模式策略执行阶段标识，
     * false - 未执行
     * true - 执行完成
     */
    private Boolean repayStrategyFinished = Boolean.FALSE;


    /**
     * 还款模式策略结果，过程中数据，即 repayStrategyFinished 为false时才可能会有值
     */
    private List<RepayStrategyOutputBo> strategyRespBoList;
}
