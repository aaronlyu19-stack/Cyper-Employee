package cn.caijiajia.channelcoreapi.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 职业
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/10/9
 */
@Getter
@AllArgsConstructor
public enum Profession {

    /**
     * 国家机关、党群组织、企业、事业单位负责人
     */
    EXECUTIVES(cn.caijiajia.tradengine.apply.common.constant.Profession.EXECUTIVES),
    /**
     * 专业技术人员
     */
    PROFESSIONALS(cn.caijiajia.tradengine.apply.common.constant.Profession.PROFESSIONALS),
    /**
     * 办事人员和有关人员
     */
    CLERICA_STAFF(cn.caijiajia.tradengine.apply.common.constant.Profession.CLERICA_STAFF),
    /**
     * 商业、服务业人员
     */
    SALES_OR_SERVICE_WORKERS(cn.caijiajia.tradengine.apply.common.constant.Profession.SALES_OR_SERVICE_WORKERS),
    /**
     * 农、林、牧、渔、水利业生产人员
     */
    AGRICULTURAL_WORKERS(cn.caijiajia.tradengine.apply.common.constant.Profession.AGRICULTURAL_WORKERS),
    /**
     * 生产、运输设备操作人员及有关人员
     */
    OPERATORS_OR_DRIVERS(cn.caijiajia.tradengine.apply.common.constant.Profession.OPERATORS_OR_DRIVERS),
    /**
     * 军人
     */
    MILITARY(cn.caijiajia.tradengine.apply.common.constant.Profession.MILITARY),
    /**
     * 不便分类的其他从业人员
     */
    OTHERS(cn.caijiajia.tradengine.apply.common.constant.Profession.OTHERS);

    private final cn.caijiajia.tradengine.apply.common.constant.Profession profession;
}
