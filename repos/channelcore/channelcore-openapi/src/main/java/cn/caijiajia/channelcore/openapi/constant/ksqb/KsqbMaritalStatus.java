package cn.caijiajia.channelcore.openapi.constant.ksqb;

import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 婚姻状态
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbMaritalStatus {
    MARRIED("已婚", ApplyMarriageEnum.MARRIAGED),
    UNMARRIED("未婚", ApplyMarriageEnum.UN_MARRIAGED),
    BEREAVE("丧偶", ApplyMarriageEnum.UN_MARRIAGED),
    DIVORCE("离异", ApplyMarriageEnum.UN_MARRIAGED),
    OTHER("其他", ApplyMarriageEnum.OTHERS),
    ;

    private String desc;

    private ApplyMarriageEnum applyMarriageEnum;

}
