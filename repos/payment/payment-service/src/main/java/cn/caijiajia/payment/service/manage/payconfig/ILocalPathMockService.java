package cn.caijiajia.payment.service.manage.payconfig;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.manage.field.FileField;

/**
 * @author liMingLiang
 * @date 2019-07-04
 */
public interface ILocalPathMockService {

    void replaceLocalPath(PayChannelEnum payChannel, FileField field);
}
