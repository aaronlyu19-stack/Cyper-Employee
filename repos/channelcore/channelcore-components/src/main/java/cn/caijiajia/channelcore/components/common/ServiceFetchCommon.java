package cn.caijiajia.channelcore.components.common;

import cn.caijiajia.channelcore.components.common.encrypt.IEncryptService;
import cn.caijiajia.channelcore.components.common.handle.service.IFieldHandleService;
import cn.caijiajia.channelcore.components.common.sign.ISignService;
import cn.caijiajia.channelcore.components.common.validate.item.service.IValidateService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 参数服务
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
 */
@Service
public class ServiceFetchCommon {
    @Autowired
    private List<ISignService> signServiceList;
    @Autowired
    private List<IEncryptService> encryptServiceList;

    @Autowired
    private List<IValidateService> validateServiceList;
    @Autowired
    private List<IFieldHandleService> fieldHandleServiceList;

    /**
     * 获取参数服务
     *
     * @param handleType 处理类型
     * @return 服务
     */

    public IFieldHandleService fetchParamHandleService(String handleType) {
        if (CollectionUtils.isEmpty(fieldHandleServiceList)) {
            return null;
        }
        for (IFieldHandleService paramHandleService : fieldHandleServiceList) {
            if (handleType.equals(paramHandleService.getHandleType())) {
                return paramHandleService;
            }
        }
        return null;
    }

    /**
     * 获取服务
     *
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
     *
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

    /**
     * 获取检查服务
     *
     * @param validateType 检查类型
     * @return 检查服务
     */
    public IValidateService fetchValidateService(String validateType) {
        if (CollectionUtils.isEmpty(validateServiceList)) {
            return null;
        }
        for (IValidateService validateService : validateServiceList) {
            if (validateType.equals(validateService.getValidateType())) {
                return validateService;
            }
        }
        return null;
    }
}
