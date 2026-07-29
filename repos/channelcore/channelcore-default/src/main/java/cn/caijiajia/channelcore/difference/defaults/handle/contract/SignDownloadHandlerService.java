package cn.caijiajia.channelcore.difference.defaults.handle.contract;

import cn.caijiajia.channelcore.entity.webvo.defaults.SignDownloadRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SignDownloadResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.contract.ISignService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * @author by XYQ
 * @Classname SignUrlHandlerService
 * @Description 在线签章协议下载处理类
 * @Date 20211013
 */
@RestFulHandler(name = "signDownload", describe = "【接口】在线签章协议下载服务")
@Slf4j
public class SignDownloadHandlerService extends AbsRestFulHandlerService<SignDownloadRequest,SignDownloadResponse> {
    @Autowired
    private ISignService signService;

    @Override
    public void verifyParameter(SignDownloadRequest request) throws BizException {

    }

    @Override
    public SignDownloadResponse handle(SignDownloadRequest request) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();
        return SignDownloadResponse.builder()
                .contract(
                        signService.contractDownLoad(
                        channel,
                        request.getUid(),
                        request.getContractNo(),
                        request.getSceneCode(),
                        request.getOrderNo()
                        )
                ).build();
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }

}
