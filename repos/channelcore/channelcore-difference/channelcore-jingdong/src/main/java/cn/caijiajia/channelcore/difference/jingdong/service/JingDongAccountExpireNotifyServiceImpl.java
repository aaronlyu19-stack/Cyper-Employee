package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongLimitChangeNotifyBo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.mqdto.AccountExpireRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.dict.ApiDictService;
import cn.caijiajia.channelcore.service.difference.credit.IAccountExpireNotifyService;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant.RouteName_Code;

/**
 * <pre>
 * 重资产账户有效期过期回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/19
 */
@Slf4j
@Service
public class JingDongAccountExpireNotifyServiceImpl implements IAccountExpireNotifyService {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private CommonService commonService;
    @Autowired
    private ApiDictService apiDictService;

    @Override
    public String channel() {
        return RouteName_Code;
    }

    @Override
    public void notify(AccountExpireRabbitMqRequest request) {
        log.info("京东借钱智信重资产账户有效期消息:{}", JSONObject.toJSON(request));

        UserApply userApply = userApplyWrapMapper.getUserApply(request.getUid(), channel());
        if (Objects.isNull(userApply) || !CreditStatusEnum.isAccepted(userApply.getStatus())) {
            log.info("JingDong AccountExpire user illegal");
            return;
        }
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid(), channel());
        final Date expiryTime = queryCreditResponse.getExpiryTime();
        String notifyType = null;
        if (expiryTime != null && expiryTime.before(new Date())) {
            notifyType = "INVALID";
        }

        if (StringUtils.isBlank(notifyType)) {
            log.info("JingDong AccountExpireNotify ignore");
            return;
        }

        List<String> loanTerms = queryCreditResponse.getLoanTerm().stream().map(String::valueOf).collect(Collectors.toList());

        //调额通知第三方
        JingdongLimitChangeNotifyBo notify = JingdongLimitChangeNotifyBo.builder()
                .changeType(StringUtils.EMPTY)
                .applyNo(queryCreditResponse.getApplyNo())
                .userId(queryCreditResponse.getUserId())
                .supportPeriodBefore(String.join(",", loanTerms))
                .supportPeriodAfter(String.join(",", loanTerms))
                .totalAmountBefore(userApply.getCreditLimit())
                .totalAmount(queryCreditResponse.getLimit())
                .changeAmount(Math.abs(userApply.getCreditLimit() - queryCreditResponse.getLimit()))
                .loanSurplusAmount(queryCreditResponse.getMaxAmount())
                .notifyType(notifyType)
                .changeTime(DateUtil.convertSimpleTimeString(new Date()))
                .changeOperator("HB")
                .expiryTime(DateUtil.convertSimpleTimeString(expiryTime))
                .build();
        JingdongResponseBody notifOut = commonService.egressPost(channel(), "availableQuotaChangeNotify", notify, JingdongResponseBody.class);
        if (notifOut.getBizInfo() == null || !RespJingdongSysCode.SUCCESS.getCode().equals(notifOut.getBizInfo().getBizCode())) {
            final boolean errorIgnore = apiDictService.notifyErrorIgnore(this.channel(), notifOut.getBizInfo().getBizMsg());
            if (!errorIgnore) {
                throw new ServiceException(new RuntimeException(notifOut.getBizInfo().getBizMsg()));
            }
        }
    }
}
