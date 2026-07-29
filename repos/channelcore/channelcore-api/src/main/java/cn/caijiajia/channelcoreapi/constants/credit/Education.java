package cn.caijiajia.channelcoreapi.constants.credit;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 学历
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum Education {
    /**
     * 小学
     */
    PRIMARY_SCHOOL(ApplyEducationEnum.PRIMARY_SCHOOL, cn.caijiajia.tradengine.apply.common.constant.ApplyEducationEnum.ELEMENTARY),
    /**
     * 初中
     */
    JUNIOR_SCHOOL(ApplyEducationEnum.JUNIOR_SCHOOL, cn.caijiajia.tradengine.apply.common.constant.ApplyEducationEnum.JUNIOR_HIGH),
    /**
     * 高中
     */
    SENIOR_SCHOOL(ApplyEducationEnum.SENIOR_SCHOOL, cn.caijiajia.tradengine.apply.common.constant.ApplyEducationEnum.HIGH),
    /**
     * 大专
     */
    JUNIOR_COLLEGE(ApplyEducationEnum.JUNIOR_COLLEGE, cn.caijiajia.tradengine.apply.common.constant.ApplyEducationEnum.POST_SECONDARY),
    /**
     * 中专
     */
    SECONDARY(ApplyEducationEnum.SECONDARY, cn.caijiajia.tradengine.apply.common.constant.ApplyEducationEnum.SECONDARY),
    /**
     * 本科
     */
    UNDERGRADUATE(ApplyEducationEnum.UNDERGRADUATE, cn.caijiajia.tradengine.apply.common.constant.ApplyEducationEnum.BACHELOR),
    /**
     * 硕士
     */
    POSTGRADUATE(ApplyEducationEnum.POSTGRADUATE, cn.caijiajia.tradengine.apply.common.constant.ApplyEducationEnum.MASTER),
    /**
     * 博士
     */
    DOCTOR(ApplyEducationEnum.DOCTOR, cn.caijiajia.tradengine.apply.common.constant.ApplyEducationEnum.DOCTOR);

    private final ApplyEducationEnum applyEducationEnum;

    private final cn.caijiajia.tradengine.apply.common.constant.ApplyEducationEnum zhxApplyEducationEnum;

}
