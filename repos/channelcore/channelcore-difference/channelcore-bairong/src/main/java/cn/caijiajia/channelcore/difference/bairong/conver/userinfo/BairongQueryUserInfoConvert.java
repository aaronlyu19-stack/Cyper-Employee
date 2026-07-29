package cn.caijiajia.channelcore.difference.bairong.conver.userinfo;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.conver.BairongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.userinfo.BairongQueryUserInfoRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.userinfo.BairongQueryUserInfoResponse;
import cn.caijiajia.channelcore.difference.bairong.service.BairongCreditQueryService;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoResponse;
import cn.caijiajia.channelcore.enums.AccountStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@HttpHandlerConvertor(routeName = BairongSystemConstant.RouteName_Code, routeKey = "queryUserInfo")
public class BairongQueryUserInfoConvert extends BairongGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private BairongCreditQueryService bairongCreditQueryService;
    @Override
    public Request convertorToRequest(Object obj) {
        BairongQueryUserInfoRequest bairongAccessRequest = JSONObject.parseObject(obj.toString(), BairongQueryUserInfoRequest.class);
        ValidateUtil.validate(bairongAccessRequest);
        String channel = HttpReqContextLocal.getChannel();
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(String.valueOf(bairongAccessRequest.getApplyId()), channel);
        if (null == ua) {
            logger.warn("百融授信查询applyId:{}不存在..", bairongAccessRequest.getApplyId());
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        QueryUserInfoRequest qcr = new QueryUserInfoRequest();
        qcr.setUserId(ua.getCuid());
        qcr.setApplyNo(String.valueOf(bairongAccessRequest.getApplyId()));
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryUserInfoResponse queryUserInfoResponse = (QueryUserInfoResponse) obj;
        BairongQueryUserInfoResponse response = new BairongQueryUserInfoResponse();
        QueryCreditResponse creditResponse = queryUserInfoResponse.getCreditResponse();
        String uid = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER);
        Long blockExpireDate = bairongCreditQueryService.blockExpireDate(uid);
        if (queryUserInfoResponse.getAccountStatus() != AccountStatusEnum.NORMAL) {
            //账户不正常返回额度不可用
            response.setTotalAmount(creditResponse.getLimit());
            response.setSurplusAmount(0);
            response.setYearRate(String.format("%.4f", creditResponse.getLoanRate().get(0) * 100));
            response.setCreditUnfrozenTime(Objects.nonNull(blockExpireDate)?blockExpireDate:4070880000000L);
            response.setRemark(queryUserInfoResponse.getAccountStatus().getDescribe());
            response.setAmountOption(Lists.newArrayList());
            return response;
        }

        BairongQueryUserInfoResponse.AmountOption amountOption = new BairongQueryUserInfoResponse.AmountOption();
        amountOption.setMin(creditResponse.getMinAmount() / 100);
        amountOption.setMax(creditResponse.getMaxAmount() / 100);
        amountOption.setStep(creditResponse.getRangeAmount());
        //支持的期数
        JSONObject channelParam = configsUtil.getChannelParam(HttpReqContextLocal.getChannel());
        JSONArray jsonArray = channelParam.getJSONArray("stageList");
        //支持的期数
        List<Integer> stageList = jsonArray.toJavaList(Integer.class);
        amountOption.setPeriods(stageList);
        response.setAmountOption(Lists.newArrayList(amountOption));
        response.setTotalAmount(creditResponse.getLimit());
        response.setSurplusAmount(creditResponse.getMaxAmount());
        response.setYearRate(String.format("%.4f", creditResponse.getLoanRate().get(0) * 100));
        response.setCreditUnfrozenTime(blockExpireDate);
        response.setCreditEndTime(Optional.ofNullable(creditResponse.getExpiryTime()).map(Date::getTime).orElse(null));

        return response;
    }
}
