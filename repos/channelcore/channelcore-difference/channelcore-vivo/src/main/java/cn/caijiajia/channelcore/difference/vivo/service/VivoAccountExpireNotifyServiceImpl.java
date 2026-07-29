package cn.caijiajia.channelcore.difference.vivo.service;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.VivoNotifOutDTO;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.credit.VivoCreditResultNotifyBo;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.credit.VivoCreditResultNotifyRequest;
import cn.caijiajia.channelcore.difference.vivo.util.VivoCreditUtil;
import cn.caijiajia.channelcore.entity.mqdto.AccountExpireRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.difference.credit.IAccountExpireNotifyService;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant.RouteName_Code;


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
public class VivoAccountExpireNotifyServiceImpl implements IAccountExpireNotifyService {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private CommonService commonService;

    @Override
    public String channel() {
        return RouteName_Code;
    }

    @Override
    public void notify(AccountExpireRabbitMqRequest request) {
        log.info("VIVO重资产账户有效期消息:{}", JSONObject.toJSON(request));

        UserApply userApply = userApplyWrapMapper.getUserApply(request.getUid(), channel());
        if (Objects.isNull(userApply) || !CreditStatusEnum.isAccepted(userApply.getStatus())) {
            log.info("vivo AccountExpire user illegal");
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
            log.info("vivo AccountExpireNotify ignore");
            return;
        }

        //调额通知第三方
        List<String> loanTerms = queryCreditResponse.getLoanTerm().stream().map(String::valueOf).collect(Collectors.toList());
        List<Float> loanRates = queryCreditResponse.getLoanRate();
        Float yearRate = loanRates.get(loanTerms.size() - 1);
        VivoCreditResultNotifyBo.LoanUserInfo loanUserInfo = VivoCreditResultNotifyBo.LoanUserInfo.builder()
                .dayInterest(String.format("%.6f", yearRate / 360))
                .monthInterest(String.format("%.6f", yearRate / 12))
                .yearInterest(String.format("%.6f", yearRate))
                .limitType("1")
                .accountStatus(2)
                .repaymentDateType(1)
                .limitInfo(
                        VivoCreditResultNotifyBo.LimitInfo.builder()
                                .limitStatus(VivoCreditUtil.getLimitStatus(queryCreditResponse.getExpiryTime()))
                                .totalLimit(queryCreditResponse.getLimit())
                                .remainLimit(queryCreditResponse.getMaxAmount())
                                //1：循环额度   2：非循环额度
                                .limitType("1")
                                .expireDate(VivoCreditUtil.getCreditExpireDate(queryCreditResponse.getExpiryTime()))
                                .updateDate(DateUtil.convert2Str(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT))
                                .build()
                )
                .build();

        VivoCreditResultNotifyBo vivoCreditResultNotifyBo = VivoCreditResultNotifyBo.builder()
                .openId(userApply.getCuid())
                .partnerOpenId(userApply.getUid())
                // vivo提交申请时的流水号
                .creditRefNo(queryCreditResponse.getApplyNo())
                // 合作方申请流水号
                .partnerCreditRefNo(queryCreditResponse.getApplyNo())
                .partnerBusinessTime(DateUtil.convert2Str(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT))
                .loanUserInfo(loanUserInfo)
                .build();
        VivoCreditResultNotifyRequest vivoCreditResultNotifyRequest = VivoCreditResultNotifyRequest.success(vivoCreditResultNotifyBo);
        //调额通知第三方
        VivoNotifOutDTO notifOut = commonService.egressPost(request.getChannel(), "availableQuotaChangeNotify", vivoCreditResultNotifyRequest, VivoNotifOutDTO.class);
        if (notifOut == null || !Indicator.Y.name().equals(notifOut.getBizContent())) {
            throw new ServiceException(new RuntimeException(Optional.ofNullable(notifOut).map(VivoNotifOutDTO::getErrorMsg).orElse("vivo availableQuotaChangeNotify error")));
        }
    }

}
