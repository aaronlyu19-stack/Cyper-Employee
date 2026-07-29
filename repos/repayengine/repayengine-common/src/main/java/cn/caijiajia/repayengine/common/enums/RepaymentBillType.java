package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * @author limingliang
 * @author lujie 后续还款单不区分类型，全部为 NORMAL 类型
 */
public enum RepaymentBillType {
    /**
     * RepaymentBillType
     */
    WARRANT_FEE("包含担保费"), NORMAL("正常");
    @Getter
    private String caption;

    RepaymentBillType(String caption) {
        this.caption = caption;
    }
}
