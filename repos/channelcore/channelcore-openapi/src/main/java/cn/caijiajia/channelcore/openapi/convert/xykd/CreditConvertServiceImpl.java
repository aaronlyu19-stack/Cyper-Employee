package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.constant.xykd.CreditStatus;
import cn.caijiajia.channelcore.openapi.entity.xykd.CreditApplyResponse;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;


/**
 * <pre>
 * 小赢快贷用户进件
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service("xykdCreditConvertServiceImpl")
public class CreditConvertServiceImpl extends BaseConvertService implements IConvertService {

    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public String scene() {
        return RouteKey.CREDIT_APPLY;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        CreditApplyRequest creditApplyRequest = (CreditApplyRequest) request;
        final String applyNo = creditApplyRequest.getApplyNo();
        final String channel = creditApplyRequest.getChannel();
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(applyNo, channel);
            CreditApplyResponse applyResponse = CreditApplyResponse.builder()
                    .result(CreditStatus.AUDITING.name())
                    .openId(Optional.ofNullable(userApplyLog).map(UserApplyLog::getUid).orElse(null))
                    .build();
            return super.success(applyResponse);
        }
        CreditApplyResponse applyResponse = CreditApplyResponse.builder()
                .result(CreditStatus.REFUSE.name())
                .openId(creditApplyRequest.getLawId())
                .refuseMsg(StringUtils.defaultIfBlank(responseBody.getReasonMsg(), CreditStatus.REFUSE.getMsg()))
                .build();
        return super.success(applyResponse);
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }
}
