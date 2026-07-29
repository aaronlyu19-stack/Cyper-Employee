package cn.caijiajia.channelcore.difference.aqy.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 工作类型枚举
 *
 * @author wangtaotao
 */

@Getter
@AllArgsConstructor
public enum WorkTypeEnum {
    /**
     * 国家机关、党群组织、企业、事业单位负责人
     */
    WORK01("国家机关、党群组织、企业、事业单位负责人"),
    /**
     * 专业技术人员
     */
    WORK02("专业技术人员"),
    /**
     * 办事人员和有关人员
     */
    WORK03("办事人员和有关人员"),
    /**
     * 商业人员
     */
    WORK04("商业人员"),
    /**
     * 农林牧渔水利业生产人员
     */
    WORK05("农林牧渔水利业生产人员"),
    /**
     * 服务业人员
     */
    WORK06("服务业人员"),
    /**
     * 军人
     */
    WORK07("军人");

    private final String desc;
}
