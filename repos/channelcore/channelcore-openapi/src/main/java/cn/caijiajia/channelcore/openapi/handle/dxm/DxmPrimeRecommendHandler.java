package cn.caijiajia.channelcore.openapi.handle.dxm;

import cn.caijiajia.channelcore.constants.ChannelParamConstants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRightRecommendRequest;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRightRecommendResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * @author lianting
 * @date 2025/0715 16:50
 */
@RestFulHandler(name = "dxmPrimeRecommend", describe = "【接口】度小满权益推荐查询")
public class DxmPrimeRecommendHandler extends AbsRestFulHandlerService<DxmRightRecommendRequest, DxmRightRecommendResponse> {
    @Autowired
    private ICreditQueryService creditQueryService;


    @Override
    public void verifyParameter(DxmRightRecommendRequest request) throws BizException {

    }

    @Override
    public DxmRightRecommendResponse handle(DxmRightRecommendRequest request) throws ServiceException {
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        DxmRightRecommendResponse rightRecommendResponse = new DxmRightRecommendResponse();
        final boolean creditPass = creditQueryService.isCreditPass(request.getUserId(), channel);
        rightRecommendResponse.setRecommendPrime(creditPass ? ChannelParamConstants.USE_EQUITY : ChannelParamConstants.NO_USE_EQUITY);
        return rightRecommendResponse;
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
