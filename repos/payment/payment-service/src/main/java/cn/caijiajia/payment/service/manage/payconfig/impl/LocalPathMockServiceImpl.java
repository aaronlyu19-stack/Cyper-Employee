package cn.caijiajia.payment.service.manage.payconfig.impl;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.manage.field.FileField;
import cn.caijiajia.payment.service.manage.payconfig.ILocalPathMockService;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;

/**
 * @author liMingLiang
 * @date 2019-07-09
 */
@Slf4j
public class LocalPathMockServiceImpl implements ILocalPathMockService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Value("${spring.profiles.active}")
    private String env;

    @Value("${jd.keyStorePath}")
    private String jdPath;

    @Value("${bf.path}")
    private String bfPath;

    @Value("${allin.keyStorePath}")
    private String allInPath;

    @Override
    public void replaceLocalPath(PayChannelEnum payChannel, FileField field) {
        if (!StringUtils.equals(env, "local")) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_PAY_ACCESS_MOCK_BY_DOCKER, env);
        }
        switch (payChannel) {
            case ALLINPAY:
                field.getModule().setLocalPath(allInPath);
                break;
            case JDPAY:
                field.getModule().setLocalPath(jdPath);
                break;
            case BAOFOOPAY:
                field.getModule().setLocalPath(bfPath);
                break;
            default:
        }
        PAY_LOG.error(null, "本地路径mock已开启" + env);
    }
}
