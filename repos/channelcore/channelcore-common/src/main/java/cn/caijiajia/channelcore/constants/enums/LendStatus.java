package cn.caijiajia.channelcore.constants.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 借款状态枚举
 *
 * @author 林选伟
 * @date 2024/8/21 19:38
 */
@Getter
@AllArgsConstructor
public enum LendStatus {
    not_found("未找到"),

    init("初始"),
    auditing("风控审核中"),

    audited("风控审核通过"),
    rejected("审核拒绝"),


    lending("放款中"),
    lent("已放款"),
    lendFailed("放款失败");

    private final String caption;

}
