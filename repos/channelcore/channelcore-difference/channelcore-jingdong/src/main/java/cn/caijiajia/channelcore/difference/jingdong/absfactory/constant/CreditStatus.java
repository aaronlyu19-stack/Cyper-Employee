package cn.caijiajia.channelcore.difference.jingdong.absfactory.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 授信状态枚举类，用于定义和管理授信业务处理过程中的不同状态。
 *
 * @author wangtaotao
 * @version 1.0
 */
@Getter
@AllArgsConstructor
public enum CreditStatus {
    /**
     * 授信处理中状态，状态码为 10。
     * 表示当前授信申请正在处理流程中，尚未得出最终结果。
     */
    PROCESSING("10", "授信处理中"),
    /**
     * 授信拒绝状态，状态码为 11。
     * 表示授信申请已被拒绝，未通过审核。
     */
    REJECTED("11", "授信拒绝"),
    /**
     * 授信通过状态，状态码为 12。
     * 表示授信申请已成功通过审核，获得授信。
     */
    APPROVED("12", "授信通过");

    /**
     * 授信状态码，用于唯一标识不同的授信状态。
     */
    private final String code;
    /**
     * 授信状态的描述信息，用于直观展示状态的含义。
     */
    private final String description;

}