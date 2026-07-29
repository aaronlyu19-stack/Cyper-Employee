package cn.caijiajia.payment.service.manage.payconfig.impl;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.domain.bo.manage.s3file.S3FilePath;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-06-25
 */
@Service
@Slf4j
public class FileLoader {

    @Autowired
    private IPayConfigCommonGather payConfigGather;

    @Autowired
    private PayConfigS3FileService s3FileService;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    public void loadAllInPayKeyFile() {
        baseLoadKeyFile(PayChannelEnum.ALLINPAY);
    }

    public void loadBaoFooPayKeyFile() {
        baseLoadKeyFile(PayChannelEnum.BAOFOOPAY);
    }

    public void loadJdPayKeyFile() {
        baseLoadKeyFile(PayChannelEnum.JDPAY);
    }

    private void baseLoadKeyFile(PayChannelEnum payChannel) {
        List<S3FilePath> s3FileList = payConfigGather.s3fileListByPayChannel(payChannel);
        for (S3FilePath s3FilePath : s3FileList) {
            if (configSmartFunctions.isSwitchOn(FunSwitchCode.LOAD_KMS_CERT_SWITCH, s3FilePath.getMerchantId())) {
                // todo-gzz: 灰度内，kms 证书
                s3FileService.downloadFileFromKms(s3FilePath);
            }

            // 加载老证书
            s3FileService.downloadFile(s3FilePath);
        }
    }
}
