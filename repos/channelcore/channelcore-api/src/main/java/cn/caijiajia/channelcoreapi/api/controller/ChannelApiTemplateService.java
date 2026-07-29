package cn.caijiajia.channelcoreapi.api.controller;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.common.encrypt.SecurityService;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.ValidationGroups;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

import static cn.caijiajia.channelcoreapi.constants.DateStyle.YYYY_MM_DD_HH_MM_SS;

/**
 * @author xiayu
 */
@Component
@Slf4j
public class ChannelApiTemplateService {
    @Autowired
    private SecurityService securityService;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;

    public static final String CHAR_ENCODING = "UTF-8";

    public <REQ extends BaseReq, RES extends BaseResp> ChannelResp execute(ChannelRequest channelRequest, Function<REQ, RES> function,
                                                                           Class<REQ> clazzReq, Class<RES> clazzRes) {
        ChannelResp channelResp = null;
        String channel = channelRequest.getChannel();
        try {
            // 渠道转换
            channel = transferChannel(channelRequest.getChannel());
            // 验签解密
            String planText = securityService.decrypt(channelRequest, channel);
            REQ bizReq = JSON.parseObject(planText, clazzReq);
            ValidateUtil.checkArgument(bizReq != null, ResponseEnum.PARAM_ERROR);
            bizReq.setChannel(channel);
            final List<String> groups = channelApiConfigs.getChannelValidationGroups().get(channel);
            final Class<?>[] groupClasses = ValidationGroups.getGroupClassByName(groups);
            ValidateUtil.validate(bizReq, groupClasses);
            RES res = function.apply(bizReq);
            // 封装正常响应
            channelResp = buildChannelResp(res);
        } catch (ApiBizException exception) {
            // 参数加解密等异常
            channelResp = buildChannelResp(exception);
        } catch (Exception exception) {
            log.error("未知异常", exception);
            channelResp = buildChannelResp(exception);
        } finally {
            // 加密加签
            channelResp = securityService.encrypt(channelResp, channel, ChannelResp.class);
        }
        return channelResp;
    }


    private String transferChannel(String channel) {
        return channel;
    }


    private ChannelResp buildChannelResp(BaseResp baseResp) {
        return new ChannelResp()
                .setCode(baseResp.getCode())
                .setMessage(baseResp.getMsg())
                .setData(JSON.toJSONString(baseResp))
                .setVersion("1.0.0")
                .setCharSet(CHAR_ENCODING)
                .setTransDate(DateUtil.currentTime(YYYY_MM_DD_HH_MM_SS));
    }


    private ChannelResp buildChannelResp(Exception exception) {
        BaseResp baseResp = new BaseResp();
        baseResp.setCode(ResponseEnum.SYS_ERROR.getCode());
        baseResp.setMsg(exception.getMessage());
        return buildChannelResp(baseResp);
    }

    private ChannelResp buildChannelResp(ApiBizException exception) {
        BaseResp baseResp = new BaseResp();
        baseResp.setCode(exception.getCode());
        baseResp.setMsg(exception.getMessage());
        return buildChannelResp(baseResp);
    }


}
