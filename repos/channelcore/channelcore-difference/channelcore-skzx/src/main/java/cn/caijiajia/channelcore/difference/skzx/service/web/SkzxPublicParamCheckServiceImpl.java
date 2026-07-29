package cn.caijiajia.channelcore.difference.skzx.service.web;

import cn.caijiajia.channelcore.difference.skzx.constants.ResCode;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxRequestWrapper;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.service.difference.http.IPublicParamCheckService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * <pre>
 * 公参校验
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/3
 */
@Slf4j
@Service
public class SkzxPublicParamCheckServiceImpl implements IPublicParamCheckService {

    @Autowired
    private SkzxResponseService skzxResponseService;

    @Override
    public String channel() {
        return SystemChannel.SKZX.getChannel();
    }

    @Override
    public void checkPublicParam(String requestBody) {
        SkzxRequestWrapper requestWrapper = JSONUtil.toBean(requestBody, SkzxRequestWrapper.class);
        try {
            ValidateUtil.validate(requestWrapper);
        } catch (BizException e) {
            log.warn("SkzxRequestWrapper param validate not pass by req {}", requestBody);
            throw new TerminationException(skzxResponseService.buildResponse(ResCode.PARAM_ERROR, e.getErrorMessage()));
        }
        // 检查时间戳
        boolean before = new Date(Long.parseLong(requestWrapper.getCt())).before(new DateTime().minusMinutes(30).toDate());
        if (before) {
            throw new TerminationException(skzxResponseService.buildResponse(ResCode.PARAM_ERROR, "req over time"));
        }
    }
}
