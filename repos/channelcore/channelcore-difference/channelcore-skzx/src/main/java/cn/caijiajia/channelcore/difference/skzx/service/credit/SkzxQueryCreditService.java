package cn.caijiajia.channelcore.difference.skzx.service.credit;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.skzx.constants.credit.CreditReasonCode;
import cn.caijiajia.channelcore.difference.skzx.constants.credit.CreditResult;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxCreditInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxProductInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxCreditApplyRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditResponse;
import cn.caijiajia.channelcore.difference.skzx.util.StringUtil;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.bo.account.FeeRateOutBo;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.defaults.IAssetAccountService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 360数科智信查询授信
 *
 * @author wangtaotao
 */
@Slf4j
@Service
public class SkzxQueryCreditService {

    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private IAssetAccountService assetAccountService;
    @Autowired
    private RiskAccountService riskAccountService;


    public SkzxQueryCreditResponse handle(QueryCreditRequest queryCreditRequest) throws ServiceException {
        String cuid = queryCreditRequest.getUserId();
        String applyNo = queryCreditRequest.getApplyNo();
        String channel = HttpReqContextLocal.getChannel();
        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(applyNo, channel);
        SkzxCreditApplyRequest skzxCreditApplyRequest = this.parseSkzxCreditApplyRequest(userApplyLog);
        UserApply ua = userApplyWrapMapper.getUserApplyByCuidAndSerial(cuid, applyNo, channel);
        if (ua == null) {
            if (userApplyLog != null) {
                final String userApplyLogStatus = userApplyLog.getStatus();
                if (SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLogStatus)) {
                    return this.buildQueryCreditResponse(skzxCreditApplyRequest)
                            .partnerCreditNo(userApplyLog.getLawId())
                            .status(CreditResult.F.name())
                            .statusTime(DateUtil.formatDate(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE))
                            .resultCode(CreditReasonCode.ICE3297.name())
                            .resultMsg(userApplyLog.getMessage())
                            .build();
                }
                return this.buildQueryCreditResponse(skzxCreditApplyRequest)
                        .partnerCreditNo(userApplyLog.getLawId())
                        .statusTime(DateUtil.formatDate(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE))
                        .status(CreditResult.P.name())
                        .build();
            }
            log.warn("授信查询uid:{} serial:{} 不存在..", cuid, queryCreditRequest.getApplyNo());
            return this.buildQueryCreditResponse(skzxCreditApplyRequest)
                    .partnerCreditNo(applyNo)
                    .status(CreditResult.U.name())
                    .statusTime(DateUtil.formatDate(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE))
                    .build();
        }
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, ua.getUid());
        // 授信提交成功
        if (CreditStatusEnum.isAccepted(ua.getStatus())) {
            QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(ua.getUid(), channel);
            return this.buildQueryCreditResponse(skzxCreditApplyRequest)
                    .partnerCreditNo(ua.getLawid())
                    .status(CreditResult.S.name())
                    .statusTime(DateUtil.formatDate(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE))
                    .creditInfo(this.buildCreditInfo(ua, queryCreditResponse))
                    .productInfoList(this.buildProductInfoList(queryCreditResponse))
                    .build();
        }
        // 授信拒绝
        if (CreditStatusEnum.isDenied(ua.getStatus())) {
            return this.buildQueryCreditResponse(skzxCreditApplyRequest)
                    .partnerCreditNo(ua.getLawid())
                    .status(CreditResult.R.name())
                    .statusTime(DateUtil.formatDate(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE))
                    .resultCode(CreditReasonCode.ICE3298.name())
                    .resultMsg(ua.getMessage())
                    .build();
        }
        // 授信审核中
        return this.buildQueryCreditResponse(skzxCreditApplyRequest)
                .partnerCreditNo(userApplyLog.getLawId())
                .status(CreditResult.P.name())
                .statusTime(DateUtil.formatDate(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE))
                .build();
    }

    private List<SkzxProductInfo> buildProductInfoList(QueryCreditResponse queryCreditResponse) {
        List<SkzxProductInfo> skzxProductInfos = Lists.newArrayList();
        final List<Integer> loanTerm = queryCreditResponse.getLoanTerm();
        HttpReqContextLocal.creation();
        Object userApiAccountOut = HttpReqContextLocal.getArgs().get("userApiAccountOutBo");
        if (userApiAccountOut != null) {
            UserApiAccountOutBo userApiAccountOutBo = (UserApiAccountOutBo) userApiAccountOut;
            Map<Integer, List<PFProductSubItem>> pfProductSubItemMap = this.getPFProductSubItems(userApiAccountOutBo.getBusinessType(), loanTerm);
            if (pfProductSubItemMap != null && !pfProductSubItemMap.isEmpty()) {
                List<FeeRateOutBo> aclFeeRates = userApiAccountOutBo.getAclFeeRates();
                for (FeeRateOutBo aclFeeRate : aclFeeRates) {
                    if (!loanTerm.contains(aclFeeRate.getStage()) || !pfProductSubItemMap.containsKey(aclFeeRate.getStage())) {
                        continue;
                    }
                    Optional<PFProductSubItem> pfProductSubItemOptional = pfProductSubItemMap.get(aclFeeRate.getStage()).stream().findFirst();
                    skzxProductInfos.add(SkzxProductInfo.builder()
                            .term(String.valueOf(aclFeeRate.getStage()))
                            .intRate(BigDecimal.valueOf(aclFeeRate.getAnnualFeeRate()).divide(new BigDecimal(365),4, RoundingMode.DOWN).floatValue())
                            .yearRate(aclFeeRate.getAnnualFeeRate())
                            .maxLoanAmt(StringUtil.amtParseStr(pfProductSubItemOptional.map(PFProductSubItem::getMaxAmt).orElse(null)))
                            .minLoanAmt(StringUtil.amtParseStr(pfProductSubItemOptional.map(PFProductSubItem::getMinAmt).orElse(null)))
                            .build());
                }
            }
        }
        return skzxProductInfos;
    }

    private Map<Integer, List<PFProductSubItem>> getPFProductSubItems(String businessType, List<Integer> term) {
        List<PFProductSubItem> pfProductSubItems = assetAccountService.queryProductSub(businessType);
        if (CollectionUtils.isNotEmpty(term) && CollectionUtils.isNotEmpty(pfProductSubItems)) {
            return pfProductSubItems.stream()
                    .filter(pfProductSubItem -> term.contains(pfProductSubItem.getCycleCnt()))
                    .filter(pfProductSubItem -> pfProductSubItem.getMaxAmt() != null && pfProductSubItem.getMinAmt() != null)
                    .collect(Collectors.groupingBy(PFProductSubItem::getCycleCnt));
        }
        return Maps.newHashMap();
    }

    private SkzxCreditInfo buildCreditInfo(UserApply ua, QueryCreditResponse queryCreditResponse) {
        HttpReqContextLocal.creation();
        Object account = HttpReqContextLocal.getArgs().get("account");
        AccountsResp accountResp = null;
        if (account != null) {
            accountResp = (AccountsResp) account;
        }

        List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(ua.getUid());
        // 计算已用额度
        Integer limit = null;
        Integer usedLimit = null;
        Date expire = null;
        if (accountResp != null && queryCreditResponse != null) {
            usedLimit = accountResp.getUsedLimit();
            limit = queryCreditResponse.getLimit();
            expire = queryCreditResponse.getExpiryTime();
            final Integer availableLimit = queryCreditResponse.getMaxAmount();
            if (limit != null && availableLimit != null) {
                usedLimit = limit - availableLimit;
            }
        }
        return SkzxCreditInfo.builder()
                .creditTime(DateUtil.formatDate(ua.getUpdatedAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE))
                .creditAmt(StringUtil.amtParseStr(limit))
                .usedAmt(StringUtil.amtParseStr(usedLimit))
                .beginDate(DateUtil.formatDefault(ua.getUpdatedAt(), DateUtil.SECOND_DATE_FORMAT))
                .endDate(Optional.ofNullable(expire)
                        .map(time -> DateUtil.formatDefault(time, DateUtil.SECOND_DATE_FORMAT))
                        .orElse(DateUtil.LONG_TERM_VALUE))
                .status(CollectionUtils.isNotEmpty(blockCodeBOList) ? "TF" : "NR")
                .build();
    }

    private SkzxQueryCreditResponse.SkzxQueryCreditResponseBuilder buildQueryCreditResponse(SkzxCreditApplyRequest creditApplyRequest) {
        return SkzxQueryCreditResponse.builder()
                .userId(Optional.ofNullable(creditApplyRequest).map(SkzxCreditApplyRequest::getUserId).orElse(null))
                .creditApplyNo(Optional.ofNullable(creditApplyRequest).map(SkzxCreditApplyRequest::getCreditApplyNo).orElse(null));
    }

    private SkzxCreditApplyRequest parseSkzxCreditApplyRequest(UserApplyLog userApplyLog) {
        if (userApplyLog != null && StringUtils.isNotBlank(userApplyLog.getApplyInfo())) {
            final String applyInfo = userApplyLog.getApplyInfo();
            final CreditApplyRequest creditApplyRequest = JSONObject.parseObject(applyInfo, CreditApplyRequest.class);
            final Map<String, Object> extendData = creditApplyRequest.getExtendData();
            if (extendData != null && !extendData.isEmpty() && extendData.containsKey("originRequest")) {
                final String originRequest = JSONUtil.toJsonStr(extendData.get("originRequest"));
                return JSONUtil.toBean(originRequest, SkzxCreditApplyRequest.class);
            }
        }
        return null;
    }
}
