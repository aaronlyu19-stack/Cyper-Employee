package cn.caijiajia.payment.service.middleware.confplus;

import cn.caijiajia.payment.service.middleware.confplus.constants.ConfplusConfigCode;

/**
 * @author liMingLiang
 * @date 2019-04-28
 */
public interface IConfplusClientService {

    <T> T fetchSimple(ConfplusConfigCode configCode, Class<T> clz);

    void refreshConfigCache();

    <T> void saveSimple(ConfplusConfigCode configCode, T object, String note);
}
