package cn.caijiajia.fundcore.bo.trans;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import cn.caijiajia.fundcore.enums.BizSupportEnum;

/**
 * 当前处理的业务
 */
public interface IBankBizSupport extends IBankAware {

    BizSupportEnum getBizSupport();

    void setBizSupport(BizSupportEnum supportEnum);
}
