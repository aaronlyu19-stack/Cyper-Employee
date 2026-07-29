package cn.caijiajia.loancore.component.bo.common;

import cn.caijiajia.loancore.common.type.*;
import lombok.*;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/18 6:12 PM
 */
@Getter
@AllArgsConstructor
@Builder
@NoArgsConstructor
@Setter
public class TermChangeBO {

    /**
     * 借据号
     */
    private String billNo;

    /**
     * 期数
     */
    private int termNo;

    /**
     * 分期号
     */
    private String termId;

    /**
     * 出账状态
     */
    private Indicator preOutAccountStatus;

    /**
     * 出账状态
     */
    private Indicator postOutAccountStatus;

    public boolean isOutStatusChange() {
        return preOutAccountStatus != postOutAccountStatus;
    }

    /**
     * 代偿状态
     */
    private CompensateStatus preCompensatedStatus;
    /**
     * 代偿状态
     */
    private CompensateStatus postCompensatedStatus;
    /**
     * 回购状态
     */
    private BuybackStatus preBuybackStatus;
    /**
     * 回购状态
     */
    private BuybackStatus postBuybackStatus;

    /**
     * 归属主体前值
     */
    private String preOwnedOrg;
    /**
     * 归属主体后值
     */
    private String postOwnedOrg;

    /**
     * 应打标，应代偿应分润 前值
     */
    private ActualLabelEnum preDueLabel;
    /**
     * 实打标，实代偿实分润 前值
     */
    private ActualLabelEnum preActualLabel;

    /**
     * 应打标，应代偿应分润 后值
     */
    private ActualLabelEnum postDueLabel;
    /**
     * 实打标，实代偿实分润 后值
     */
    private ActualLabelEnum postActualLabel;

    public boolean isCompensateStatusChange() {
        return preCompensatedStatus != postCompensatedStatus;
    }

    public boolean isBuybackChange() {
        return preBuybackStatus != postBuybackStatus;
    }

    /**
     * 分期维度金额变更结果值
     */
    private List<TermComponentChangeBO> termComponentChangeBOS;

    /**
     * 标签变更结果值
     */
    private List<TagChangeBO> termTagChangeBOS;


    /**
     * 分期状态是否发生变更
     *
     * @return boolean
     */
    public boolean isTermStatusChange() {
        return isOutStatusChange() || isCompensateStatusChange() || isBuybackChange();
    }

    /**
     * 分期是否发生变更（金额或状态）
     *
     * @return boolean
     */
    public boolean isTermChange() {
        return isTermStatusChange() || termComponentChangeBOS.stream().anyMatch(TermComponentChangeBO::isAmountChange);
    }

    /**
     * 分期标签是否发生变更
     * @param tagKind 标签种类
     * @return boolean
     */
    public boolean isTermTagChange(TagKind tagKind) {
        if(CollectionUtils.isEmpty(termTagChangeBOS) || tagKind ==null){
            return false;
        }
        return termTagChangeBOS.stream()
                .anyMatch(tagChangeBO -> tagChangeBO.getTagKind() == tagKind
                        && tagChangeBO.getPreTagType() != tagChangeBO.getPostTagType());

    }


}
