package cn.caijiajia.channelcore.components.common;

import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.req.ChannelRequest;
import cn.caijiajia.channelcore.resp.BaseResp;
import cn.caijiajia.channelcore.resp.ChannelResp;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;
import java.util.function.Function;

/**
 * <pre>
 * api模版服务
 * </pre>
 *
 * @author 夏宇
 * @date 2021/4/8
 */
@Component
@Slf4j
public class ChannelApiTemplateService {
    public static final String CHAR_ENCODING = "UTF-8";
    @Autowired
    private SecurityService securityService;
    @Autowired
    private HibernateValidateService hibernateValidateService;

    /**
     * api模版服务
     *
     * @param channelRequest 请求
     * @param clazzReq       请求对象
     * @param converterReq   请求转换对象
     * @param service        服务对象
     * @param converterRes   响应转换对象
     * @param <REQ>          请求泛型
     * @param <BO>           对象泛型
     * @param <RES>          响应泛型
     * @return ChannelResp
     */
    public <REQ, BO extends BaseInfoBo, RES extends BaseResp> ChannelResp execute(ChannelRequest channelRequest,
                                                                                  Class<REQ> clazzReq,
                                                                                  Function<REQ, BO> converterReq,
                                                                                  Function<BO, BO> service,
                                                                                  Function<BO, RES> converterRes) {
        ChannelResp channelResp = null;
        BO bizData = null;
        try {
            // 验签解密
            String planText = securityService.decrypt(channelRequest, Constants.HB_ROUTENAME);
            REQ bizReq = JSON.parseObject(planText, clazzReq);
            //校验
            hibernateValidateService.validate(bizReq);
            //转BO
            bizData = converterReq.apply(bizReq);
            bizData.setChannel(Constants.HB_ROUTENAME);
            //执行业务逻辑
            bizData = service.apply(bizData);
            RES res = converterRes.apply(bizData);
            // 封装正常响应
            channelResp = buildChannelResp(res);
        } catch (CjjClientException exception) {
            // 参数校验异常
            channelResp = buildChannelResp(exception);
        } catch (CjjServerException exception) {
            // 系统异常
            channelResp = buildChannelResp(exception, bizData);
        } catch (Exception exception) {
            log.error("未知异常", exception);
            channelResp = buildChannelResp(exception);
        } finally {
            // 加密加签
            channelResp = securityService.encrypt(channelResp, Constants.HB_ROUTENAME, ChannelResp.class);
        }
        return channelResp;
    }


    private ChannelResp buildChannelResp(BaseResp baseResp) {
        return new ChannelResp()
                .setCode(baseResp.getCode())
                .setMessage(baseResp.getMsg())
                .setData(JSON.toJSONString(baseResp))
                .setVersion("1.0.0")
                .setCharSet(CHAR_ENCODING)
                .setTransDate(DateUtil.convertStandardString(new Date()));
    }


    private ChannelResp buildChannelResp(CjjClientException exception) {
        int code = exception.getCode();
        String message = exception.getMessage();
        message = message.replace("业务流执行process用户主动设置状态为ERROR，原因：", "");
        ChannelBusinessErrorEnum channelBusinessErrorEnum = ChannelBusinessErrorEnum.instance(code);
        BaseInfoBo baseInfoBo = new BaseInfoBo();
        baseInfoBo.setErrorEnum(channelBusinessErrorEnum);
        baseInfoBo.setErrorMessage(message);
        return buildChannelResp(baseInfoBo);
    }

    private ChannelResp buildChannelResp(Exception exception) {
        BaseInfoBo baseInfoBo = new BaseInfoBo();
        baseInfoBo.setErrorEnum(ChannelBusinessErrorEnum.SERVICE_ERROR);
        baseInfoBo.setErrorMessage(exception.getMessage());
        return buildChannelResp(baseInfoBo);
    }

    private ChannelResp buildChannelResp(BaseInfoBo bizData) {
        BaseResp baseResp = new BaseResp();
        String code = Optional.ofNullable(bizData).map(BaseInfoBo::getErrorEnum)
                .map(ChannelBusinessErrorEnum::getCode)
                .orElse(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode());
        String message = Optional.ofNullable(bizData).map(BaseInfoBo::getErrorMessage)
                .orElse(null);
        if (StringUtil.isBlank(message)) {
            message = Optional.ofNullable(bizData).map(BaseInfoBo::getErrorEnum)
                    .map(ChannelBusinessErrorEnum::getMsg)
                    .orElse(ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
        }
        baseResp.setCode(code);
        baseResp.setMsg(message);
        return buildChannelResp(baseResp);
    }

    private ChannelResp buildChannelResp(CjjServerException exception, BaseInfoBo bizData) {
        if (bizData == null || bizData.getErrorEnum() == null) {
            if (bizData == null) {
                bizData = new BaseInfoBo();
            }
            ChannelBusinessErrorEnum channelBusinessErrorEnum = ChannelBusinessErrorEnum.instance(exception.getCode());
            bizData.setErrorEnum(channelBusinessErrorEnum);
            bizData.setErrorMessage(exception.getMessage());
        }

        return buildChannelResp(bizData);
    }
}
