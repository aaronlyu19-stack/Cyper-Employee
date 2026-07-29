package cn.sunline.cls.base.facility.manager;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.AmountSplitType;
import cn.caijiajia.loancore.function.bo.input.SplitData;
import cn.caijiajia.loancore.function.bo.input.SplitSubData;
import cn.caijiajia.loancore.function.fee.split.CalculateSplitFunction;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.DigitalUtils;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.ClsSubLoan;
import cn.sunline.yer.dictionary.api.pp.protocol.SubLoanReq;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SubLoanManager {

    @Autowired
    private SerialNumberManager serialNumberManager;

    /**
     * 初始化子单
     *
     * @param subLoanRechargeList 子单信息
     * @param clsLoan             主单信息
     * @return 子单信息
     */
    public Map<String, ClsSubLoan> initSubLoanList(List<SubLoanReq> subLoanRechargeList, ClsLoan clsLoan) {
       //to抽方法
        List<SubLoanReq> subLoanLeadReqs = subLoanRechargeList.stream()
                .filter(subLoanReq -> subLoanReq.getLeadBank().getBooleanValue())
                .collect(Collectors.toList());
        List<SubLoanReq> subLoanUnionReqs = subLoanRechargeList.stream()
                .filter(subLoanReq -> !subLoanReq.getLeadBank().getBooleanValue())
                .collect(Collectors.toList());
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(subLoanLeadReqs) && subLoanLeadReqs.size() == 1, "牵头行数量只能为1");
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(subLoanUnionReqs), "牵头行数量不能为空");
        List<ClsSubLoan> subLoanList = Lists.newArrayList();
        subLoanList.add(this.initSubLoan(subLoanLeadReqs.get(0), clsLoan, 1));
        for (int i = 0; i < subLoanUnionReqs.size(); i++) {
            subLoanList.add(this.initSubLoan(subLoanUnionReqs.get(i), clsLoan, i + 2));
        }
        return subLoanList.stream()
                .collect(Collectors.toMap(ClsSubLoan::getSubBillNo, clsSubLoan -> clsSubLoan));
    }

    /**
     * 更新子借据信息
     *
     * @param splitResult   拆分结果
     * @param clsSubLoanMap 子借据信息
     * @return 子借据信息
     */
    public Map<String, ClsSubLoan> updateSubLoanBySplitResults(Map<AmountSplitType, Map<String, AmountBO>> splitResult, Map<String, ClsSubLoan> clsSubLoanMap) {
        return clsSubLoanMap.values().stream()
                .peek(subLoan -> {
                    subLoan.setSchRefundAmt(DigitalUtils.plus(splitResult.get(AmountSplitType.REFUND).get(subLoan.getSubBillNo()).getPostVal(), subLoan.getSchRefundAmt()));
                    subLoan.setTotRefundAmt(DigitalUtils.plus(splitResult.get(AmountSplitType.REFUNDED).get(subLoan.getSubBillNo()).getPostVal(), subLoan.getTotRefundAmt()) );
                    //TODO 补偿退款
                })
                .collect(Collectors.toMap(ClsSubLoan::getSubBillNo, clsSubLoan -> clsSubLoan));

    }

    /**
     * 初始化子单
     *
     * @param subLoanRecharge 子单信息
     * @param clsLoan         主单信息
     * @param number          子单编号
     * @return 子单信息
     */
    public ClsSubLoan initSubLoan(SubLoanReq subLoanRecharge, ClsLoan clsLoan, int number) {
        ClsSubLoan clsSubLoan = new ClsSubLoan();
        clsSubLoan.setSubBillNo(StringUtils.isNotEmpty(subLoanRecharge.getSubBillNo()) ? subLoanRecharge.getSubBillNo() : serialNumberManager.generateSubBillNo(clsLoan.getBillNo(), number));
        clsSubLoan.setMainBillNo(clsLoan.getBillNo());
        clsSubLoan.setUid(clsLoan.getUid());
        clsSubLoan.setLoanTerm(clsLoan.getLoanTerm());
        clsSubLoan.setLoanPrin(subLoanRecharge.getLoanPrin());
        clsSubLoan.setBank(subLoanRecharge.getSubBank());
        clsSubLoan.setAssetId(subLoanRecharge.getSubAssetId());
        clsSubLoan.setContributionRatio(subLoanRecharge.getLoanRatio());
        clsSubLoan.setLeadBank(subLoanRecharge.getLeadBank().name());
        return clsSubLoan;
    }

    /**
     * copyClsSubLoanMap
     *
     * @param subLoanMap 子贷款信息
     * @return 变更前的子贷款信息
     */
    public Map<String, ClsSubLoan> copyClsSubLoanMap(Map<String, ClsSubLoan> subLoanMap) {
        return subLoanMap.values().stream()
                .map(this::copyClsSubLoan)
                .collect(Collectors.toMap(ClsSubLoan::getSubBillNo, Function.identity()));
    }

    /**
     * 借据拆分
     *
     * @param clsLoanLog 主借据日志
     * @param clsLoan    主借据
     * @param subLoanMap 子借据对象
     * @return 子借据拆分结果
     */
    public Map<AmountSplitType, Map<String, AmountBO>> jointLoanSplit(ClsLoanLog clsLoanLog, ClsLoan clsLoan,
                                                                      Map<String, ClsSubLoan> subLoanMap) {
        SplitData splitData = this.buildSplitDataMap(clsLoanLog, clsLoan, subLoanMap);
        return CalculateSplitFunction.splitLoanAmount(splitData);

    }

    /**
     * 构建拆分方法上下文
     *
     * @param clsLoanLog 主借据变更日志
     * @param clsLoan    借据
     * @param subLoanMap 子借据集合
     * @return 拆分方法上下文
     */
    private SplitData buildSplitDataMap(ClsLoanLog clsLoanLog, ClsLoan clsLoan,
                                        Map<String, ClsSubLoan> subLoanMap) {
        // ~ 构建主借金额
        Map<AmountSplitType, AmountBO> loanComponentAmountChangeMap = getTermComponentAmountChangeMap(clsLoanLog, clsLoan);
        // ~ 初始化子借据金额
        Map<String, Map<AmountSplitType, AmountBO>> subLoanComponentAmountMap = Maps.newHashMap();
        subLoanMap.forEach(
                (subBillNo, subLoan) -> {
                    subLoanComponentAmountMap.put(subBillNo, getsubComponentAmountChangeMap(subLoan));
                }
        );

        List<SplitSubData> subSplitDataList = subLoanMap.values().stream()
                .map(subLoan -> this.buildSplitSubData(subLoan, subLoanComponentAmountMap.get(subLoan.getSubBillNo())))
                .collect(Collectors.toList());

        return new SplitData(loanComponentAmountChangeMap, subSplitDataList);
    }

    /**
     * 构建子拆分对象
     *
     * @param subLoan             子借据信息
     * @param subTermComponentMap 子拆分金额
     * @return 子拆分对象
     */
    public SplitSubData buildSplitSubData(ClsSubLoan subLoan,
                                          Map<AmountSplitType, AmountBO> subTermComponentMap) {
        SplitSubData splitSubData = new SplitSubData();
        splitSubData.setSplitKey(subLoan.getSubBillNo());
        splitSubData.setLeadFlag(subLoan.getLeadBank());
        splitSubData.setSplitRatio(subLoan.getContributionRatio());
        splitSubData.setSubComponentAmount(subTermComponentMap);
        return splitSubData;
    }


    /**
     * 获取主金额成分
     *
     * @param clsLoanLog 主日志
     * @param clsLoan    子日志
     * @return Map<AmountSplitType, AmountBO>
     */
    private Map<AmountSplitType, AmountBO> getTermComponentAmountChangeMap(ClsLoanLog clsLoanLog, ClsLoan clsLoan) {
        Map<AmountSplitType, AmountBO> componentAmountChangeMap = new HashMap<>();
        if (AdjustType.REFUND_AMOUNT == clsLoanLog.getAdjustType()) {
            this.addComponentAmountChangeMap(componentAmountChangeMap, AmountSplitType.REFUND,
                    null, clsLoanLog.getRefundedAmount());
            // TODO 单独逻辑
            this.addComponentAmountChangeMap(componentAmountChangeMap, AmountSplitType.REFUNDED,
                    100, 0);
            this.addComponentAmountChangeMap(componentAmountChangeMap, AmountSplitType.COMPENSATE_REFUNDED,
                    null, clsLoan.getTotCompensateRefund());
        } else {
            this.addComponentAmountChangeMap(componentAmountChangeMap, AmountSplitType.REFUND,
                    100, 0);
            this.addComponentAmountChangeMap(componentAmountChangeMap, AmountSplitType.REFUNDED,
                    null, clsLoanLog.getRefundedAmount());
            this.addComponentAmountChangeMap(componentAmountChangeMap, AmountSplitType.COMPENSATE_REFUNDED,
                    null, clsLoan.getTotCompensateRefund());
        }
        return componentAmountChangeMap;
    }

    /**
     * 获取拆分后的组件金额变化
     *
     * @param subLoan 拆分前的组件金额
     * @return 组件金额变化
     */
    private Map<AmountSplitType, AmountBO> getsubComponentAmountChangeMap(ClsSubLoan subLoan) {
        Map<AmountSplitType, AmountBO> componentAmountChangeMap = new HashMap<>();
        this.addComponentAmountChangeMap(componentAmountChangeMap, AmountSplitType.REFUND,
                subLoan.getSchRefundAmt(), subLoan.getSchRefundAmt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, AmountSplitType.REFUNDED,
                subLoan.getTotRefundAmt(), subLoan.getTotRefundAmt());
        return componentAmountChangeMap;
    }

    /**
     * 添加变更金额
     *
     * @param componentAmountChangeMap 金额变更Map
     * @param componentAmountType      金额成分类型
     * @param preAmount                变更前金额
     * @param PostAmount               变更后金额
     */
    private void addComponentAmountChangeMap(Map<AmountSplitType, AmountBO> componentAmountChangeMap,
                                             AmountSplitType componentAmountType,
                                             BigDecimal preAmount, BigDecimal PostAmount) {
        AmountBO amountBO = AmountBO.builder()
                .preVal(BigDecimalUtil.null2Zero(preAmount).intValue())
                .postVal(BigDecimalUtil.null2Zero(PostAmount).intValue())
                .build();
        if (Objects.isNull(componentAmountChangeMap.get(componentAmountType))) {
            componentAmountChangeMap.put(componentAmountType, amountBO);
        }
    }

    /**
     * 添加变更金额
     *
     * @param componentAmountChangeMap 金额变更Map
     * @param componentAmountType      金额成分类型
     * @param preAmount                变更前金额
     * @param PostAmount               变更后金额
     */
    private void addComponentAmountChangeMap(Map<AmountSplitType, AmountBO> componentAmountChangeMap,
                                             AmountSplitType componentAmountType,
                                             Integer preAmount, Integer PostAmount) {
        AmountBO amountBO = AmountBO.builder()
                .preVal(DigitalUtils.nullIsZero(preAmount))
                .postVal(DigitalUtils.nullIsZero(PostAmount))
                .build();
        if (Objects.isNull(componentAmountChangeMap.get(componentAmountType))) {
            componentAmountChangeMap.put(componentAmountType, amountBO);
        }
    }


    /**
     * copyClsSubLoan
     *
     * @param clsSubLoan 子贷款信息
     * @return 变更前的子贷款信息
     */
    private ClsSubLoan copyClsSubLoan(ClsSubLoan clsSubLoan) {
        ClsSubLoan preSubLoan = new ClsSubLoan();
        preSubLoan.fillValueFromBO(clsSubLoan.toBO());
        return preSubLoan;
    }


}
