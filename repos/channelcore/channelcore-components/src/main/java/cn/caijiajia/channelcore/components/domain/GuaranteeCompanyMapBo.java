package cn.caijiajia.channelcore.components.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * 担保公司映射信息
 * @author xiayu
 */
@Getter
@Setter
public class GuaranteeCompanyMapBo {
    /**
     * 渠道担保信息
     */
    private String outerGuaranteeCompany;

    /**
     * 描述
     */
    private String desc;

    /**
     * 小贷担保信息
     */
    private String xdGuaranteeCompany;
}
