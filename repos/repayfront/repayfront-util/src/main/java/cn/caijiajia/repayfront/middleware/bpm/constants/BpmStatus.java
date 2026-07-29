package cn.caijiajia.repayfront.middleware.bpm.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/3/16
 */
public enum BpmStatus {

    /**
     * bpmStatus
     */
    STATUS_APPROVING("流程中"),
    STATUS_APPROVED("审批全部通过"),
    STATUS_EXPIRED("已过期"),
    STATUS_REJECTED("被踢退"),
    ;

    @Getter
    private String caption;

    BpmStatus(String caption) {
        this.caption = caption;
    }
}
