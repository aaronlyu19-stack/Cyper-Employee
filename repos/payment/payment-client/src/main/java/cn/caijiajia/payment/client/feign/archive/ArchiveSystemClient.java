package cn.caijiajia.payment.client.feign.archive;

import cn.caijiajia.feign.client.HttpClientTemplate;
import cn.caijiajia.payment.client.wrapper.archive.ElectronicBillPushRequest;
import cn.caijiajia.payment.client.wrapper.archive.ElectronicBillPushResponse;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.ElectronicBillArchiveConfig;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.tradecommon.tradeutil.ObjectCheckUtils;
import com.alibaba.fastjson.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import org.springframework.stereotype.Component;

/**
 * 档案系统接口
 *
 * @author Chongming Zhou
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ArchiveSystemClient {

    private final PaymentConfigs paymentConfigs;
    private final HttpClientTemplate httpClient;


    /**
     * 推送电子回单到档案系统
     *
     * @param request 推送请求
     * @return 推送响应
     */
    public ElectronicBillPushResponse pushElectronicBill(ElectronicBillPushRequest request) {
        if (log.isDebugEnabled()) {
            log.debug(JSON.toJSONString(request));
        }

        ElectronicBillArchiveConfig archiveConfig = paymentConfigs.getElectronicBillArchiveConfig();
        ObjectCheckUtils.requireNotEmpty(archiveConfig.getArchiveSystemUrl(), ErrorRspCodeEnum.ARCHIVE_SYSTEM_URL_NOT_CONFIG);

        String resp = httpClient.doPostJson(
                archiveConfig.getArchiveSystemUrl(),
                JSON.toJSONString(request),
                null,
                MediaType.parse("application/json;charset=UTF-8")
        );
        return JSON.parseObject(resp, ElectronicBillPushResponse.class);
    }

}
