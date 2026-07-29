package cn.caijiajia.channelcore.difference.jingdong.handle;

import cn.caijiajia.channelcore.difference.jingdong.config.CRPLSecurityManagerV2;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import cn.caijiajia.channelcore.difference.jingdong.config.CRPLSecurityManager;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.safety.JingdongPublicKeyRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.safety.JingdongPublicKeyResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;

import javax.annotation.Resource;

@RestFulHandler(name = "jingdongPublicKey", describe = "【接口】京东公钥获取服务")
public class JingdongPublicKeyHandlerService extends AbsRestFulHandlerService<JingdongPublicKeyRequest, JingdongPublicKeyResponse> {
    @Autowired
    private CRPLSecurityManager cRPLSecurityManager;
    @Autowired
    private CRPLSecurityManagerV2 crplSecurityManagerV2;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public void verifyParameter(JingdongPublicKeyRequest request) throws BizException {
        logger.info("-----京东获取还呗端公钥信息------");
    }

    @Override
    public JingdongPublicKeyResponse handle(JingdongPublicKeyRequest request) throws ServiceException {
        return (JingdongPublicKeyResponse) convertToDto(null);
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        JingdongPublicKeyResponse response = new JingdongPublicKeyResponse();
        if (BooleanUtils.isTrue(configsUtil.jdCertVersionSwitch())) {
            response.setCert(crplSecurityManagerV2.getPublicCert());
        } else {
            response.setCert(cRPLSecurityManager.getPublicCert());
        }
        return response;
    }

}
