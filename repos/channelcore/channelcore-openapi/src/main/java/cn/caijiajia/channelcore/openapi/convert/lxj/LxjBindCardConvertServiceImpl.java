package cn.caijiajia.channelcore.openapi.convert.lxj;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.*;
import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.CREDIT_INFO_MISS;


/**
 * 绑卡
 */
@Service
public class LxjBindCardConvertServiceImpl implements IConvertService {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public String scene() {
        return RouteKey.BIND_CARD;
    }


    /**
     * 将内部请求对象转换为对外的请求对象。
     * 此方法主要用于在请求绑定银行卡操作前，通过银行卡号查询银行相关信息，并更新请求对象中的银行信息字段。
     *
     * @param req         内部请求对象，不直接使用，用于实现接口规范。
     * @param requestBody 绑定银行卡的请求体，包含用户提交的银行卡信息。
     * @return RestFulRequestBody 经过转换后的请求体，包含了从银行卡号查询到的银行信息。
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        // 将接口参数类型转换为具体的绑定银行卡请求类型
        BindCardRequest bindCardRequest = (BindCardRequest) requestBody;
        //查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(bindCardRequest.getUserId(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(CREDIT_NOT_EXIST);
        }
        //用户姓名
        UserInfo userInfo=userInfoWrapMapper.queryByUidAndChannel(userApply.getUid(),HttpReqContextLocal.getChannel());
        if(userInfo==null || StringUtils.isEmpty(userInfo.getName())){
            throw new ServiceException(USER_NOT_EXIST);
        }

        //身份证号
        UserApplyLog userApplyLog=userApplyLogWrapMapper.getUserApplyLogByUidLatest(userApply.getUid(),HttpReqContextLocal.getChannel());
        if(userApplyLog==null || StringUtils.isEmpty(userApplyLog.getApplyInfo())){
            throw new ServiceException(CREDIT_NOT_EXIST);
        }
        CreditApplyRequest creditApplyRequest= JSONObject.parseObject(userApplyLog.getApplyInfo(),CreditApplyRequest.class);
        if(null ==creditApplyRequest
                || null==creditApplyRequest.getIdentificationInfoBO()
                || StringUtils.isEmpty(creditApplyRequest.getIdentificationInfoBO().getIdentificationNo())){
            throw new ServiceException(CREDIT_INFO_MISS);
        }
        String idNumber=creditApplyRequest.getIdentificationInfoBO().getIdentificationNo();
        if(StringUtils.isEmpty(idNumber)){
            throw new ServiceException(CREDIT_INFO_MISS);
        }

        return BindCardRequest.builder()
                .requestNo(bindCardRequest.getRequestNo())
                .cardType(CardType.DEBIT.name())
                .bankCard(bindCardRequest.getBankCard())
                .bankNo(bindCardRequest.getBankNo())
                .bankName(bindCardRequest.getBankName())
                .userMobile(bindCardRequest.getUserMobile())
                .userId(userApply.getCuid())
                .userName(userInfo.getName())
                .idNumber(idNumber)
                .build();
    }


    /**
     * 将业务对象转换为DTO（数据传输对象），用于绑定银行卡接口的响应数据处理。
     * 该方法主要负责根据请求中的用户ID和银行卡信息，查询已绑定的银行卡详情，并将银行卡ID和银行名称回填到响应数据中。
     *
     * @param responseBody 接口的响应体，用于存放返回的数据。
     * @param resp         原始的响应对象，需要在这个对象中填充银行卡信息。
     * @param request      接口的请求对象，包含用户ID和银行卡信息等。
     * @return 返回处理后的响应对象。
     */
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {

        // 返回处理后的响应对象
        return resp;
    }

    /**
     * 获取渠道名称
     *
     * @return String 返回渠道名称
     */
    @Override
    public String channel() {
        return SystemConstant.LXJ_ROUTENAME;
    }
}
