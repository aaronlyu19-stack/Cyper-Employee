package cn.caijiajia.channelcoreapi.api.handler.riskaccount;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.LimitRecoverReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.LimitRecoverResp;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.RiskAccountMapping;
import cn.caijiajia.channelcoreapi.domain.riskaccount.LimitRecoverBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 融担额度恢复
 *
 * @author wangtaotao
 * @date 2025/10/01 16:37
 */
@Service
public class GuaranteeLimitRecoverApiHandlerImpl implements IApiHandler<LimitRecoverReq, LimitRecoverResp> {

    @Autowired
    private RiskAccountOperationService riskAccountOperationService;

    @Override
    public String method() {
        return Method.GUARANTEE_ACCOUNT_LIMIT_RECOVER.getMethod();
    }

    @Override
    public LimitRecoverResp handle(LimitRecoverReq limitRecoverReq) {
        ValidateUtil.checkArgument(CollectionUtils.isNotEmpty(limitRecoverReq.getLimitRecoverDetailList()), ResponseEnum.PARAM_ERROR, "恢复额度明细列表不能为空");
        // 多明细遍历处理
        final List<LimitRecoverBO> limitRecoverBOList = limitRecoverReq.getLimitRecoverDetailList().stream()
                // 参数转换
                .map(detail -> RiskAccountMapping.INSTANCE.convertLimitRecoverBo(limitRecoverReq, detail))
                // 执行额度恢复
                .map(riskAccountOperationService::limitRecover)
                .collect(Collectors.toList());

        // 存在执行失败记录
        final LimitRecoverBO limitRecoverFailedBO = limitRecoverBOList.stream()
                .filter(it -> !ResponseEnum.SUCCESS.equals(it.getCode()))
                .findFirst().orElse(null);
        if (limitRecoverFailedBO != null) {
            return RiskAccountMapping.INSTANCE.convertLimitRecoverResp(limitRecoverFailedBO);
        }

        // 全部执行成功
        return RespUtil.createSuccessResp(new LimitRecoverResp());
    }


    @Override
    public Class<LimitRecoverReq> requestClass() {
        return LimitRecoverReq.class;
    }
}
