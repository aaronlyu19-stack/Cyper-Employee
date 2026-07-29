package cn.caijiajia.channelcoreapi.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 工作类型枚举
 *
 * @author wangtaotao
 */

@Getter
@AllArgsConstructor
public enum WorkType {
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
     * 商业、服务业人员
     */
    WORK04("商业、服务业人员"),
    /**
     * 农、林、牧、渔、水利业生产人员
     */
    WORK05("农、林、牧、渔、水利业生产人员"),
    /**
     * 生产、运输设备操作人员及有关人员
     */
    WORK06("生产、运输设备操作人员及有关人员"),
    /**
     * 军人
     */
    WORK07("军人"),
    /**
     * 不便分类的其他从业人员
     */
    OTHER("不便分类的其他从业人员");

    private final String desc;
}
