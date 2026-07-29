package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongLimitChangeNotifyBo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.entity.mqdto.BlockCodeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.dict.ApiDictService;
import cn.caijiajia.channelcore.service.difference.lend.IBlockCodeService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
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
 * 京东管制码变更回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/8
 */
@Slf4j
@Service
public class JingDongBlockCodeServiceImpl implements IBlockCodeService {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private RiskAccountService riskAccountService;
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
    public void blockCodeNotify(BlockCodeRabbitMqRequest request) {
        UserApply userApply = userApplyWrapMapper.getUserApply(request.getUid(), channel());
        if (Objects.isNull(userApply) || !CreditStatusEnum.isAccepted(userApply.getStatus())) {
            log.info("JingDong blockCodeNotify user illegal");
            return;
        }
        String notifyType = null;
        List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(request.getUid());
        if ("ADD".equals(request.getOperateType())) {
            if (CollectionUtils.isNotEmpty(blockCodeBOList)) {
                // 用户被管制
                notifyType = "FROZEN";
            }
        } else {
            if (CollectionUtils.isEmpty(blockCodeBOList)) {
                // 用户解除管制
                notifyType = "UNFROZEN";
            }
        }
        if (StringUtils.isBlank(notifyType)) {
            log.info("JingDong blockCodeNotify ignore");
            return;
        }
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid(), channel());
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
                .expiryTime(DateUtil.convertSimpleTimeString(queryCreditResponse.getExpiryTime()))
                .build();
        commonService.egressPost(channel(), "availableQuotaChangeNotify", notify, JingdongResponseBody.class);
    }
}
