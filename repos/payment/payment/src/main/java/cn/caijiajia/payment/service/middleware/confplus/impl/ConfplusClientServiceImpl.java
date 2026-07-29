package cn.caijiajia.payment.service.middleware.confplus.impl;

import cn.caijiajia.confplus.starter.ConfClient;
import cn.caijiajia.confplus.starter.beans.AppConfigVersion;
import cn.caijiajia.confplus.starter.global.ConfVersionType;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.constant.PayInnerCode;
import cn.caijiajia.payment.service.middleware.confplus.IConfplusClientService;
import cn.caijiajia.payment.service.middleware.confplus.constants.ConfplusConfigCode;
import cn.caijiajia.payment.util.PayExceptionUtils;
import com.alibaba.fastjson.JSON;
import org.apache.http.util.Args;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-04-28
 */
@Service
public class ConfplusClientServiceImpl implements IConfplusClientService {

    @Autowired
    private ConfClient confClient;

    private DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("「yyyy-MM-dd HH:mm:ss」");

    @Override
    public <T> T fetchSimple(ConfplusConfigCode configCode, Class<T> clz) {
        return confClient.getValueByKey(configCode.getName(), clz);
    }

    @Override
    public void refreshConfigCache() {
        confClient.refreshConfig(PayInnerCode.PAYMENT);
    }

    @Override
    public <T> void saveSimple(ConfplusConfigCode configCode, T object, String note) {
        AppConfigVersion appConfigVersion = AppConfigVersion.builder()
                .type(ConfVersionType.MAP)
                .value(object)
                .note(note)
                .version(1)
                .build();
        saveOneElegant(configCode, Lists.newArrayList(appConfigVersion));
    }

    /**
     * @param configCode           配置项枚举，不为空
     * @param appConfigVersionList 配置内容，不为空
     */
    private void saveOneElegant(ConfplusConfigCode configCode, List<AppConfigVersion> appConfigVersionList) {
        Args.notNull(configCode, "configCode 不为空");
        Args.notEmpty(appConfigVersionList, "appConfigVersionList 不为空");

        if (appConfigVersionList.size() != 1) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.SERVICE_CONFPLUS_PARAMETER_NOT_ONE_ITEM_ERROR, configCode.getName() + ":" + JSON.toJSONString(appConfigVersionList));
        }

        String timeStr = LocalDateTime.now().format(dateTimeFormatter);

        AppConfigVersion appConfigVersion = appConfigVersionList.get(0);
        appConfigVersion.setNote(appConfigVersion.getNote() + timeStr);
        confClient.saveAppConfig(PayInnerCode.PAYMENT, configCode.getName(), null, null, configCode.getCaption() + timeStr, appConfigVersionList);
    }
}
