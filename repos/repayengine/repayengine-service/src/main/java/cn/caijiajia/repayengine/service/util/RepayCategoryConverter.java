package cn.caijiajia.repayengine.service.util;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/6/4
 */
@Slf4j
public class RepayCategoryConverter {

    private static final RELog RE_LOG = RELog.of(log);

    private RepayCategoryConverter() {
    }

    @Deprecated
    public static RepayCategory repayCategory(RepayType repayType) {
        if (repayType == null) {
            RE_LOG.warn(null, "当前RepayType为空，请排查业务逻辑是否正确");
        }
        if (RepayType.BY_AMOUNT == repayType) {
            return RepayCategory.BILL;
        }
        return RepayCategory.STAGE;
    }

    public static RepayCategory repayCategory(String repayType) {
        if (StringUtils.isBlank(repayType)) {
            RE_LOG.warn(null, "当前RepayType为空，请排查业务逻辑是否正确");
            return RepayCategory.STAGE;
        }
        if (RepayType.BY_AMOUNT.name().equals(repayType)) {
            return RepayCategory.BILL;
        }
        if (RepayType.BY_STAGE_PLAN.name().equals(repayType)) {
            return RepayCategory.STAGE;
        }
        return RepayCategory.valueOf(repayType);
    }

    public static RepayType repayType(RepayCategory repayCategory) {
        if (repayCategory == null) {
            RE_LOG.warn(null, "当前repayCategory为空，请排查业务逻辑是否正确");
        }
        if (RepayCategory.BILL == repayCategory) {
            return RepayType.BY_AMOUNT;
        }
        return RepayType.BY_STAGE_PLAN;
    }

    public static RepayType repayType(String value) {
        if (StringUtils.isBlank(value)) {
            RE_LOG.warn(null, "当前repayCategory为空，请排查业务逻辑是否正确");
        }

        if (StringUtils.equals(RepayCategory.STAGE.name(), value) || StringUtils.equals(RepayType.BY_STAGE_PLAN.name(), value)) {
            return RepayType.BY_STAGE_PLAN;
        }
        if (StringUtils.equals(RepayCategory.BILL.name(), value) || StringUtils.equals(RepayType.BY_AMOUNT.name(), value)) {
            return RepayType.BY_AMOUNT;
        }

        RE_LOG.warn(null, LogPayLoad.of("当前repayCategory有误，请排查业务逻辑是否正确", value));
        return RepayType.BY_STAGE_PLAN;
    }

    public static List<String> repayTypeStringList(List<RepayCategory> repayCategoryList) {
        List<String> repayTypeList = Lists.newArrayList();
        repayCategoryList.forEach(item -> {
            if(RepayCategory.STAGE == item){
                repayTypeList.add(RepayType.BY_STAGE_PLAN.name());
            }
            if(RepayCategory.BILL == item){
                repayTypeList.add(RepayType.BY_AMOUNT.name());
            }
            repayTypeList.add(item.name());
        });
        return repayTypeList;
    }

    public static List<String> repayTypeStringList(RepayType repayType) {
        if (repayType == null) {
            RE_LOG.warn(null, "当前RepayType为空，请排查业务逻辑是否正确");
            return Lists.newArrayList(RepayType.BY_STAGE_PLAN.name(), RepayCategory.STAGE.name());
        }
        switch (repayType) {
            case BY_STAGE_PLAN:
                return Lists.newArrayList(RepayType.BY_STAGE_PLAN.name(), RepayCategory.STAGE.name());
            case BY_AMOUNT:
                return Lists.newArrayList(RepayType.BY_AMOUNT.name(), RepayCategory.BILL.name());
            default:
                RE_LOG.warn(null, "当前RepayType有误，请排查业务逻辑是否正确");
                return Lists.newArrayList(RepayType.BY_STAGE_PLAN.name(), RepayCategory.STAGE.name());
        }
    }

    public static List<String> dedcutFailCode(List<DeductBill> deductBills){
        List<DeductBill> failDedcutBills = deductBills.stream().filter(item -> DeductStatus.RECORD_FAILED.equals(item.getDeductStatus())
                || DeductStatus.DEDUCT_FAILED.equals(item.getDeductStatus())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(failDedcutBills)){
            return Lists.newArrayList();
        }
        List<String> codeLists = Lists.newArrayList();
        failDedcutBills.forEach(item ->{
            if(StringUtils.isNotBlank(item.fetchExtInfo().getStandardCode())){
                codeLists.add(item.fetchExtInfo().getStandardCode());
            }
        });
        return codeLists;
    }

    /**
     * 获取扣款失败标准话术
     * @param deductBills 扣款单列表
     * @return 标准话术列表
     */
    public static List<String> dedcutFailMsg(List<DeductBill> deductBills){
        List<DeductBill> failDedcutBills = deductBills.stream().filter(item -> DeductStatus.RECORD_FAILED.equals(item.getDeductStatus())
                || DeductStatus.DEDUCT_FAILED.equals(item.getDeductStatus())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(failDedcutBills)){
            return Lists.newArrayList();
        }
        List<String> messageList = Lists.newArrayList();
        failDedcutBills.forEach(item ->{
            if(StringUtils.isNotBlank(item.fetchExtInfo().getStandardMessage())){
                messageList.add(item.fetchExtInfo().getStandardMessage());
            }
        });
        return messageList;
    }

}
