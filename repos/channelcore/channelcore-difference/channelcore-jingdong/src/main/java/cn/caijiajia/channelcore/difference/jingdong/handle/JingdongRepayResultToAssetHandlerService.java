package cn.caijiajia.channelcore.difference.jingdong.handle;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepayResultToAssetRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepayResultToAssetResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;

/**
 * @author by XYQ
 * @Classname RepayResultToAssetHandlerService
 * @Description 平台还款结果通知(平台 TO 资方) --> 空方法，配合渠道串联流程使用
 * @Date 2022/7/09
 */
@RestFulHandler(name = "jingdongRepayResultToAsset", describe = "【接口】平台还款结果通知(平台 TO 资方)服务")
public class JingdongRepayResultToAssetHandlerService extends AbsRestFulHandlerService<JingdongRepayResultToAssetRequest, JingdongRepayResultToAssetResponse> {

    @Override
    public void verifyParameter(JingdongRepayResultToAssetRequest request) throws BizException {

    }

    @Override
    public JingdongRepayResultToAssetResponse handle(JingdongRepayResultToAssetRequest request) throws ServiceException {
        return new JingdongRepayResultToAssetResponse();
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
