package cn.caijiajia.hbloandeal.common.enums;

/**
 * 极速借款-下一步枚举
 * @author 郭永康
 * @date 2021/12/07
 */
public enum NextStepConvenientEnum {

    NEXT_STEP_NORMAL("正式借款"), NEXT_STEP_OVER("终止且后续不用调用"), NEXT_STEP_NOT_SHOW("终止且不显示");

    private String desc;

    NextStepConvenientEnum(String desc) {
        this.desc = desc;
    }

}
