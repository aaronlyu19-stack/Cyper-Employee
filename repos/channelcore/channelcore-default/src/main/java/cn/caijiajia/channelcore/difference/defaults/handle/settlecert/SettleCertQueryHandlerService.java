package cn.caijiajia.channelcore.difference.defaults.handle.settlecert;

import cn.caijiajia.channelcore.constants.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.constants.enums.SettleCertStatusEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertQueryResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertQueryResp;
import cn.caijiajia.channelcoreapi.api.handler.settlecert.SettleCertQueryApiHandlerImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 结清证明查询服务
 *
 * @author liuchenglong
 * @date 2025-09-03 11:21
 */
@RestFulHandler(name = "settleCertQuery", describe = "【接口】结清证明查询服务")
public class SettleCertQueryHandlerService extends AbsRestFulHandlerService<SettleCertQueryRequest, SettleCertQueryResponse> {

    @Autowired
    private SettleCertQueryApiHandlerImpl settleCertQueryApiHandler;

    @Override
    public void verifyParameter(SettleCertQueryRequest request) throws BizException {
        // do nothing
    }

    @Override
    public SettleCertQueryResponse handle(SettleCertQueryRequest request) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();

        // 设置通用参数
        SettleCertQueryReq settleCertQueryReq = new SettleCertQueryReq();
        settleCertQueryReq.setChannel(channel);
        settleCertQueryReq.setApplySerial(request.getApplySerial())
                .setChannelLoanId(request.getChannelLoanId())
                .setChannelLendSerial(request.getChannelLendSerial());

        // 调用 API 标准结清证明查询接口
        SettleCertQueryResp settleCertQueryResp = settleCertQueryApiHandler.handle(settleCertQueryReq);

        // 处理结果，并返回
        SettleCertQueryResponse response = new SettleCertQueryResponse();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        response.setUploadChannelPath(settleCertQueryResp.getUploadChannelPath());
        if (settleCertQueryResp.getSettleCertStatus() != null) {
            response.setSettleCertStatus(SettleCertStatusEnum.getByName(settleCertQueryResp.getSettleCertStatus().name()));
        }
        return response;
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
