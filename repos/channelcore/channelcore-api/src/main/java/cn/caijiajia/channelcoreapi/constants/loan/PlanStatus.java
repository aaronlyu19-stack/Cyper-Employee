package cn.caijiajia.channelcoreapi.constants.loan;

import lombok.Getter;

/**
 * 分期状态
 *
 * @author: wuqingwu
 * @create: 2025/03/06 16:45
 */
@Getter
public enum PlanStatus {

    CREATED("放款中",false),
    LENDING("还款中",false),
    THIRD_PAYING("还款中",false),
    PAY_OFF("已结清",true),
    FAILED("已失败",true),
    WRITING_OFF("核销处理中", false),
    WRITE_OFF("核销",  false),
    SOLD("出让",  true);

    private String describe;
    private boolean finished;

    PlanStatus(String describe,boolean finished) {
        this.describe = describe;
        this.finished = finished;
    }
}
