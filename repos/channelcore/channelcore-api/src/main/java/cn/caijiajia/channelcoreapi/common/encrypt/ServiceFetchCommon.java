package cn.caijiajia.channelcoreapi.common.encrypt;

import cn.caijiajia.channelcoreapi.common.sign.ISignService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/4/19 17:05
 */
@Service("apiServiceFetchCommon")
public class ServiceFetchCommon {
    @Autowired
    private List<ISignService> signServiceList;
    @Autowired
    private List<IEncryptService> encryptServiceList;


    /**
     * 获取服务
     * @param signType signType
     * @return 服务
     */
    public ISignService fetchSignService(String signType) {
        if (CollectionUtils.isEmpty(signServiceList)) {
            return null;
        }
        for (ISignService signService : signServiceList) {
            if (signType.equals(signService.getSignType())) {
                return signService;
            }
        }
        return null;
    }

    /**
     * 获取加密服务
     * @param signEncryptType 签名类型
     * @return 压缩服务
     */
    public IEncryptService fetchEncryptService(String signEncryptType) {
        if (CollectionUtils.isEmpty(encryptServiceList)) {
            return null;
        }
        for (IEncryptService encryptService : encryptServiceList) {
            if (signEncryptType.equals(encryptService.getSignEncryptType())) {
                return encryptService;
            }
        }
        return null;
    }

}
