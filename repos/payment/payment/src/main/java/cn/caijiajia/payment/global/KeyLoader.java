/**
 *
 */
package cn.caijiajia.payment.global;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.chinapay.client.global.Constants;
import cn.caijiajia.framework.global.Env;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.channel.ChannelConfigService;
import cn.caijiajia.payment.service.manage.payconfig.impl.FileLoader;
import cn.caijiajia.payment.service.paychannel.baofoo.client.delegator.constants.BaoFooConstants;
import cn.caijiajia.payment.util.PayLog;
import com.amazonaws.util.IOUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.Map;
import java.util.Set;

/**
 * @author gogogo
 */
@Slf4j
@Component
public class KeyLoader implements InitializingBean {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private S3Service s3Service;

    @Autowired
    private String keyBucketName;

    @Autowired
    private Configs configs;

    @Value("${chinaPay.keyPath}")
    private String chinaPayKeyPath;

    @Value("${bf.path}")
    private String baofooPath;

    @Autowired
    private ChannelConfigService channelConfigService;

    @Autowired
    private FileLoader fileLoader;

    @Override
    public void afterPropertiesSet() throws Exception {
        /**
         * 为了方便本地调试时临注释,测试环境和生产环境不会注释掉,
         *  开发环境 启动时有bucket 找不到问题无法启动，几次没有解决之后采用临时方法注释掉这里之后可以启动
         *  用来本地调试
         */
        // local 和 dev 环境缺 bucket 采用临时办法不加载下面的证书可以正常启动
        if (Env.local.equals(EnvUtil.getEnv())
                || Env.dev.equals(EnvUtil.getEnv())
                || Env.sit.equals(EnvUtil.getEnv())) {
            return;
        }
        //加载chinapay证书
        loadChinapayKeyFiles();
        //加载京东证书
        commonLoadJdKeyFiles();
        //加载宝付证书
        commonLoadBaoFooKeyFiles();
        //加载通联证书
        commonLoadAllinKeyFiles();
    }

    private void commonLoadAllinKeyFiles() {
        fileLoader.loadAllInPayKeyFile();
    }

    private void commonLoadBaoFooKeyFiles() throws IOException {
        loadBaofooKeyFiles();
        fileLoader.loadBaoFooPayKeyFile();
    }

    private void commonLoadJdKeyFiles() {
        fileLoader.loadJdPayKeyFile();
    }

    private void loadBaofooKeyFiles() throws IOException {
        File file = new File(baofooPath);
        if(!file.exists() && !file.isDirectory()){
            file.mkdirs();
        }
        Set<String> keyNames = channelConfigService.queryBaofooKeysName();
        for (String keyName : keyNames) {
            loadKeyFile(baofooPath+keyName, BaoFooConstants.BAOFOO_FILE_FOLDER_NAME+keyName);
        }
    }
    private void loadChinapayKeyFiles() throws IOException {
        File file = new File(chinaPayKeyPath);
        if(!file.exists() && !file.isDirectory()){
            file.mkdirs();
        }
        Map<String, Map<String, String>> bizTypeInfo=configs.getBizTypeInfo();
        if (MapUtils.isEmpty(bizTypeInfo)) {
            PAY_LOG.warn(null, "由于配置不存在，无法初始化银联支付的私钥文件");
            return;
        }
        for (Map.Entry<String, Map<String, String>> entry : bizTypeInfo.entrySet()) {
            Map<String, String> value = entry.getValue();
            if(value.containsKey("merchIdMerchPay")){
                loadKeyFile(chinaPayKeyPath+value.get("merchIdMerchPay")+Constants.MERCH_PAY_PRIVATE_KEY,value.get("merchIdMerchPay")+Constants.MERCH_PAY_PRIVATE_KEY);
                loadKeyFile(chinaPayKeyPath+value.get("merchIdMerchPay")+Constants.MERCH_PAY_PUBLIC_KEY,value.get("merchIdMerchPay")+Constants.MERCH_PAY_PUBLIC_KEY);
            }
            if(value.containsKey("merchIdUserPay")){
                loadKeyFile(chinaPayKeyPath+value.get("merchIdUserPay")+Constants.USER_PAY_PRIVATE_KEY,value.get("merchIdUserPay")+Constants.USER_PAY_PRIVATE_KEY);
                loadKeyFile(chinaPayKeyPath+value.get("merchIdUserPay")+Constants.USER_PAY_PUBLIC_KEY,value.get("merchIdUserPay")+Constants.USER_PAY_PUBLIC_KEY);
            }
            if(value.containsKey("merchIdBatchUserPay")){
                loadKeyFile(chinaPayKeyPath+value.get("merchIdBatchUserPay")+Constants.BATCH_USER_PAY_PUBLIC_KEY,value.get("merchIdBatchUserPay")+Constants.BATCH_USER_PAY_PUBLIC_KEY);
                loadKeyFile(chinaPayKeyPath+value.get("merchIdBatchUserPay")+Constants.BATCH_USER_PAY_PRIVATE_KEY,value.get("merchIdBatchUserPay")+Constants.BATCH_USER_PAY_PRIVATE_KEY);
            }
        }
    }

    public void loadKeyFile(String cpKeyPath, String cpKeyName) throws IOException {
        InputStream is = null;
        OutputStream os = null;
        try {
            is = s3Service.downloadFile(keyBucketName, cpKeyName);
            os = new FileOutputStream(cpKeyPath);
            IOUtils.copy(is, os);
        } finally {
            if (is != null) {
                is.close();
            }
            if (os != null) {
                os.close();
            }
        }
    }
}
