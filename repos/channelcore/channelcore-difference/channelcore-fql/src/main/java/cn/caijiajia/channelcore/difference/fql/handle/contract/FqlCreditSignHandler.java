package cn.caijiajia.channelcore.difference.fql.handle.contract;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.contract.SceneAgreeHandlerService;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.contract.FqlCreditSignRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.contract.FqlSignResponse;
import cn.caijiajia.channelcore.difference.fql.exception.FqlBizException;
import cn.caijiajia.channelcore.difference.fql.service.contract.FqlSignService;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:50
 */
@RestFulHandler(name = "creditSign", describe = "【接口】授信签章")
public class FqlCreditSignHandler extends AbsRestFulHandlerService<FqlCreditSignRequest, FqlSignResponse> {

    @Resource
    private SceneAgreeHandlerService sceneAgreeHandlerService;

    @Resource
    private IUserService userService;

    @Autowired
    private FqlSignService fqlSignService;

    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public void verifyParameter(FqlCreditSignRequest request) throws BizException {
        return;
    }

    @Override
    public FqlSignResponse handle(FqlCreditSignRequest request) throws ServiceException {
        String userId = StringUtils.EMPTY;
        String uid = StringUtils.EMPTY;
        UserInfo userInfo = userService.queryByCuidAndChannel(request.getOpenId(), SystemConstant.FQL_ROUTENAME);
        if (null != userInfo) {
            userId = userInfo.getCuid();
            uid = userInfo.getUid();
        }

        List<LendOrder> lendOrderList = lendBasicService.queryLendSuccessOrdersByCuidAndChannel(request.getOpenId(), FQL_ROUTENAME);

        if(CollectionUtils.isEmpty(lendOrderList)){
            throw new FqlBizException("无借款成功订单");
        }

        SceneAgreeRequest sceneAgreeRequest = new SceneAgreeRequest();
        sceneAgreeRequest.setUserId(userId);
        sceneAgreeRequest.setUid(uid);
        sceneAgreeRequest.setScenes(Lists.newArrayList(SceneCodeEnum.APPLY_STEP.name()));
        sceneAgreeRequest.setOuterCreditApplyNo(request.getCreditFlowId());
        sceneAgreeRequest.setOrderNo(lendOrderList.get(0).getOrderNo());
        SceneAgreeResponse sceneAgreeResponse = sceneAgreeHandlerService.handle(sceneAgreeRequest);
        return fqlSignService.buildFqlSignResponse(sceneAgreeResponse);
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
