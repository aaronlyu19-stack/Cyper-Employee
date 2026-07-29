package cn.caijiajia.channelcore.difference.yzf.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum WorkTypeEnum {
    WORK01("国家机关、党群组织、企业、事业单位负责人"),
    WORK02("专业技术人员"),
    WORK03("办事人员和有关人员"),
    WORK04("商业人员"),
    WORK05("农林牧渔水利业生产人员"),
    WORK06("服务业人员"),
    WORK07("军人");
    private String desc;
}
