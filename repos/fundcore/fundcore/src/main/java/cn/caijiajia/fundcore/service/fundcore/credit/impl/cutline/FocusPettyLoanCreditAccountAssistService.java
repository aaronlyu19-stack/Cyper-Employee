package cn.caijiajia.fundcore.service.fundcore.credit.impl.cutline;

import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.common.req.ApplyCreditReq;
import cn.caijiajia.bankgateway.common.req.CreditAccountReq;
import cn.caijiajia.bankgateway.common.resp.ApplyCreditResp;
import cn.caijiajia.bankgateway.common.resp.CreditAccountResp;
import cn.caijiajia.feignclient.focusloanengine.FocusLoanCutLineClient;
import cn.caijiajia.focusloancore.common.req.ApplyResultReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.account.AccountInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CreditAccountRespExtend;
import cn.caijiajia.fundcore.bo.credit.CreditCacheBo;
import cn.caijiajia.fundcore.bo.cutline.focusloan.ApplyCreditInfoBo;
import cn.caijiajia.fundcore.bo.cutline.focusloan.CreditInfoResp;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.constant.cutline.CutLineErrorResponse;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.credit.ICreditAccountService;
import cn.caijiajia.fundcore.service.fundcore.credit.impl.CommonCreditAccountService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundriskbizcore.common.constant.AuditStatusEnum;
import cn.caijiajia.fundriskbizcore.common.resp.LbRiskAuditResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 断直连授信结果
 *
 * @author chenyeting
 * @date 2022-11-21
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.FOCUS_PETTY_LOAN)
public class FocusPettyLoanCreditAccountAssistService implements ICreditAccountService {
    @Autowired
    protected CreditInfoService creditInfoService;

    @Autowired
    private CommonCreditAccountService commonCreditAccountService;

    public static final String UNDERLINE = "_";
    public static final String CASH = "CASH";

    @Autowired
    protected RedisSerivce redisSerivce;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private FocusLoanCutLineClient focusLoanCutLineClient;

    @Override
    public ApplyCreditResp applyCredit(ApplyCreditReq applyCreditReq) {
        return commonCreditAccountService.applyCredit(applyCreditReq);
    }

    @Override
    public CreditAccountResp getCreditAccountInfo(CreditAccountReq req) {
        // 用户的额度信息，先查询缓存中是否有，没有再调资方的接口查询最新额度
        String redisKey = req.getUid() + UNDERLINE + req.getBank();
        String creditCacheInfo = redisSerivce.cacheContain(redisKey) ? redisSerivce.get(redisKey) : null;
        if (StringUtils.isNotBlank(creditCacheInfo)) {
            return commonCreditAccountService.buildCreditAccountResp(req.getUid(), req.getBank(), req.getAssetId());
        } else {
            CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                    .uid(req.getUid()).bank(req.getBank())
                    .assetId(req.getAssetId()).build());
            if (creditInfo == null) {
                return commonCreditAccountService.buildCreditAccountResp(req.getUid(), req.getBank(), req.getAssetId());
            }
            setCreditCacheBo(creditInfo, false);
        }
        return commonCreditAccountService.buildCreditAccountResp(req.getUid(), req.getBank(), req.getAssetId());
    }

    /**
     * 获取授信账户信息
     *
     * @param req
     * @return
     */
    @Override
    public CreditAccountRespExtend getCreditAccountInfoCommon(@NotNull CreditAccountReq req) {
        try {
            return CreditAccountRespExtend.builder()
                    .uid(req.getUid())
                    .creditLimit(0)
                    .availableLimit(0)
                    .canLendMaxAmount(0)
                    .creditEndDate(null)
                    .accountStatus(null)
                    .build();
        } catch (Exception e) {
            log.warn("{} getCreditAccountInfoCommon message转换返回类异常,exception:{}", req, e.getMessage());
            return CreditAccountRespExtend.builder()
                    .uid(req.getUid())
                    .creditLimit(0)
                    .availableLimit(0)
                    .canLendMaxAmount(0)
                    .creditEndDate(null)
                    .accountStatus(null)
                    .build();
        }
    }

    @Override
    public CreditInfoMsg queryCreditInfo(CreditInfoDto creditInfoDto) {
        // 授信额度
        Integer creditLimit = 0;
        // 可用额度
        Integer creditAvailableLimit = 0;
        CreditInfoMsg creditInfoMsg;

        //如果ac传必须获取最新的参数值 则直接先取最新的授信数据
        if (MapUtil.isNotEmpty(creditInfoDto.getExtraData()) && Boolean.TRUE.equals(creditInfoDto.getExtraData().get(CutLineConstant.FORCE_QUERY))) {
            creditInfoMsg = getCreditInfoMsgFromFocusLoan(creditInfoDto, creditLimit, creditAvailableLimit, true);
        } else {
            // 从小贷系统获取最新的额度
            creditInfoMsg = getCreditInfoMsgFromFocusLoan(creditInfoDto, creditLimit, creditAvailableLimit, false);
        }
        return creditInfoMsg;
    }

    /**
     * 获取授信状态查询响应报文
     *
     * @param creditInfoDto        请求参数
     * @param creditLimit          授信额度
     * @param creditAvailableLimit 授信可用额度
     * @param creditCacheBo        缓存bo
     * @param creditStatus         授信状态
     * @param uid                  用户id
     * @param bankAccountNo        bank用户账号
     * @param accountStatus        用户状态
     * @param creditAt             授信完成时间
     * @param fundInterestRate     利率
     * @param userType             用户类型
     * @return
     */
    private CreditInfoMsg getCreditInfoMsg(CreditInfoDto creditInfoDto, Integer creditLimit, Integer creditAvailableLimit, CreditCacheBo creditCacheBo, String creditStatus, String uid, String bankAccountNo, String accountStatus, Date creditAt, BigDecimal fundInterestRate, String userType) {
        CreditInfoMsg creditInfoMsg = CreditStatusEnum.CREATED.toString().equals(creditStatus) ?
                commonCreditAccountService.buildCreditInfoMsg(creditLimit, creditAvailableLimit, CreditStatusEnum.PROCESSING,
                        creditInfoDto.getUid(), creditInfoDto.getChannel(), null, null, null, null, null, null) :
                commonCreditAccountService.buildCreditInfoMsg(creditCacheBo.getCreditLimitAmt(), creditCacheBo.getCreditAvailableAmt(),
                        CreditStatusEnum.valueOf(creditStatus), uid, creditInfoDto.getChannel(),
                        bankAccountNo, accountStatus, creditAt, null, fundInterestRate, userType, creditCacheBo.getExtParams());
        return creditInfoMsg;
    }

    /**
     * 获取最新的授信结果信息
     *
     * @param creditInfoDto        请求参数
     * @param creditLimit          额度
     * @param creditAvailableLimit 可用额度
     * @return 授信结果信息
     */
    private CreditInfoMsg getCreditInfoMsgFromFocusLoan(CreditInfoDto creditInfoDto, Integer creditLimit, Integer creditAvailableLimit, boolean isForceQuery) {
        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                .uid(creditInfoDto.getUid()).bank(creditInfoDto.getChannel())
                .assetId(creditInfoDto.getAssetId()).build());
        if (creditInfo != null) {
            // 小贷系统获取最新的额度数据
            CreditCacheBo creditCacheBo = setCreditCacheBo(creditInfo, isForceQuery);
            return getCreditInfoMsg(creditInfoDto, creditLimit, creditAvailableLimit, creditCacheBo, creditInfo.getCreditStatus(), creditInfo.getUid(), creditInfo.getBankAccountNo(), creditInfo.getAccountStatus(), creditInfo.getCreditAt(), creditInfo.getFundInterestRate(), creditInfo.getUserType());
        }
        return commonCreditAccountService.buildCreditInfoMsg(0, 0, CreditStatusEnum.PROCESSING,
                creditInfoDto.getUid(), creditInfoDto.getChannel(), null, null, null, null, null, null);
    }

    /**
     * 设置缓存要从小贷系统获取最新的额度数据
     *
     * @param creditInfo   授信数据
     * @param isForceQuery 是否强制查询focusLoan
     * @return 授信缓存bo
     */
    private CreditCacheBo setCreditCacheBo(CreditInfoWithBLOBs creditInfo, boolean isForceQuery) {
        // 如果非强制查询要根据状态去查focusLoan
        CreditCacheBo creditCacheBo = dealCreditFromFocusLoan(creditInfo, isForceQuery);
        return creditCacheBo;
    }


    /**
     * 获取小贷系统最新授信额度
     *
     * @param extraData creditInfo的扩展字段
     * @return 征信响应结果
     */
    public CreditInfoResp getCreditInfoFromFocusLoan(String extraData, boolean isForceQuery) {
        try {
            // 拿到授信申请的数据
            ApplyCreditInfoBo applyCreditInfoBo = getApplyCreditDataFromAc(extraData);

            if (applyCreditInfoBo == null) {
                log.warn(CutLineErrorResponse.ERROR_MSG_BY_QUERY_CREDIT_PARAMS);
                return null;
            }

            // 获取小贷系统中最新的额度数据  uid,lawId
            LbRiskAuditResp lbRiskAuditResp = focusLoanCutLineClient.applyResult(ApplyResultReq.builder()
                    .uid(applyCreditInfoBo.getUid())
                    .lawId(applyCreditInfoBo.getLawId())
                    .forceQuery(isForceQuery)
                    .build());

            if (lbRiskAuditResp == null) {
                log.warn(CutLineErrorResponse.ERROR_MSG_BY_QUERY_CREDIT_RESP_EMPTY);
                return null;
            }

            // 将结果映射成封装的结果
            CreditInfoResp creditInfoResp = modelMapper.map(lbRiskAuditResp, CreditInfoResp.class);

            if (creditInfoResp.getOuts() != null) {
                // 获取人审额度和系统审核额度
                Map<String, Object> finalResultResp = creditInfoResp.getOuts().getFinalResult();
                if (MapUtil.isNotEmpty(finalResultResp)) {
                    CreditInfoResp.FinalResult finalResult = JSON.parseObject(JSON.toJSONString(finalResultResp), CreditInfoResp.FinalResult.class);
                    creditInfoResp.setFinalResult(finalResult);
                    return creditInfoResp;
                }
                // 额度不能为空
                log.warn(CutLineErrorResponse.ERROR_MSG_BY_APPLY_CREDIT_LIMIT_RESP_EMPTY);
                return null;
            }
            return creditInfoResp;
        } catch (Exception e) {
            log.warn(CutLineErrorResponse.EXCEPTION_MSG_BY_QUERY_CREDIT_RESULT, e);
            return null;
        }
    }

    /**
     * 处理小贷征信结果数据
     *
     * @param creditInfo 表中征信数据
     * @return 缓存bo
     */
    private CreditCacheBo dealCreditFromFocusLoan(CreditInfoWithBLOBs creditInfo, boolean isForceQuery) {
        if (!isForceQuery) {
            if (!CreditStatusEnum.PROCESSING.name().equals(creditInfo.getCreditStatus()) && !CreditStatusEnum.CREATED.name().equals(creditInfo.getCreditStatus())) {
                CreditApplyResult applyResult = JSON.parseObject(creditInfo.getResponseInfo(), CreditApplyResult.class);
                return CreditCacheBo.builder()
                        .accountStatus(creditInfo.getAccountStatus())
                        .extParams(JSONObject.parseObject(applyResult.getRetMsg()))
                        .creditAt(creditInfo.getCreditAt())
                        .creditLimitAmt(creditInfo.getCreditLimit())
                        .creditAvailableAmt(creditInfo.getCreditAvailableLimit())
                        .creditStatus(creditInfo.getCreditStatus())
                        .build();
            } else {
                return commonCreditAccountService.buildCreditCacheBo(creditInfo.getUid(), 0, 0, null, null, creditInfo.getCreditStatus(), "", creditInfo);
            }
        } else {
            return dealRespFromFocusLoan(creditInfo, true);
        }
    }


    /**
     * 获取授信申请数据from applycenter
     *
     * @param extraData ac授信申请传的数据存在request_info
     * @return 申请授信bo
     */
    public ApplyCreditInfoBo getApplyCreditDataFromAc(String extraData) {
        // 取出授信申请的数据
        Map<String, Object> applyCreditMap = JSON.parseObject(extraData, new TypeReference<Map<String, Object>>() {
        });

        if (MapUtil.isEmpty(applyCreditMap)) {
            return null;
        }

        // 转成bo todo风险
        ApplyCreditInfoBo applyCreditInfoBo = JSON.parseObject((String) applyCreditMap.get(CutLineConstant.HEAVY_CREDIT_PARAM), ApplyCreditInfoBo.class);
        return applyCreditInfoBo;
    }

    /**
     * 处理小贷系统的返回结果
     *
     * @param creditInfo   资信数据
     * @param isForceQuery 是否强制查询
     * @return CreditCacheBo
     */
    public CreditCacheBo dealRespFromFocusLoan(CreditInfoWithBLOBs creditInfo, boolean isForceQuery) {
        CreditCacheBo creditCacheBo;
        // 获取小贷系统最新授信额度
        CreditInfoResp creditInfoResp = getCreditInfoFromFocusLoan(creditInfo.getRequestInfo(), isForceQuery);

        if (creditInfoResp != null) {
            // 小贷如果是审核中
            if (AuditStatusEnum.AUDITING.name().equals(creditInfoResp.getAuditStatus())) {
                if (!creditInfo.getCreditStatus().equals(CreditStatusEnum.PROCESSING.name())) {
                    creditInfo.setCreditStatus(CreditStatusEnum.PROCESSING.name());
                    creditInfoService.updateCreditInfoByBo(creditInfo);
                }
                return commonCreditAccountService.buildCreditCacheBo(creditInfo.getUid(), 0, 0, null, null, creditInfo.getCreditStatus(), "", creditInfo);
            }

            // 如果查出来的不等于授信失败则更新
            if (AuditStatusEnum.DENIED.name().equals(creditInfoResp.getAuditStatus())) {
                if (!creditInfo.getCreditStatus().equals(CreditStatusEnum.DENIED.name())) {
                    creditInfo.setCreditStatus(CreditStatusEnum.DENIED.name());
                    creditInfo.setResponseInfo(JSON.toJSONString(CreditApplyResult.builder().retMsg(JSON.toJSONString(creditInfoResp.getOuts())).build()));
                    creditInfoService.updateCreditInfoByBo(creditInfo);
                }
                // 策略结果
                creditCacheBo = commonCreditAccountService.buildCreditCacheBo(creditInfo.getUid(), 0, 0, null, null, creditInfo.getCreditStatus(), "", creditInfo);
                creditCacheBo.setExtParams(JSONObject.parseObject(JSON.toJSONString(creditInfoResp.getOuts())));
                return creditCacheBo;
            }

            // 获取贷前审核结果中的finalResult额度
            CreditInfoResp.FinalResult finalResult = creditInfoResp.getFinalResult();
            creditInfo.setCreditStatus(CreditStatusEnum.SUCCESS.name());
            if (finalResult != null) {
                int limit = org.apache.commons.lang3.StringUtils.isNotBlank(finalResult.getLimit()) ? Integer.parseInt(finalResult.getLimit()) : 0;
                creditCacheBo = commonCreditAccountService.buildCreditCacheBo(creditInfo.getUid(), limit * 100, limit * 100,
                        null, finalResult.getExpireDay(), creditInfo.getCreditStatus(), "", creditInfo);
                creditInfo.setCreditAvailableLimit(limit * 100);
                creditInfo.setCreditLimit(limit * 100);
            } else {
                creditCacheBo = commonCreditAccountService.buildCreditCacheBo(creditInfo.getUid(), 0, 0, null, null, creditInfo.getCreditStatus(), "", creditInfo);
            }
            creditInfo.setResponseInfo(JSON.toJSONString(CreditApplyResult.builder()
                    .applyNo(creditInfo.getRsv1())
                    .availLimitAmt(creditInfo.getCreditAvailableLimit())
                    .bank(creditInfo.getChannel())
                    .limitAmt(creditInfo.getCreditLimit())
                    .status(StatusEnum.SUCCESS)
                    .uid(creditInfo.getUid())
                    .retMsg(JSON.toJSONString(creditInfoResp.getOuts())).build()));

            // 如果查出来的不等于授信成功则更新
            creditInfoService.updateCreditInfoByBo(creditInfo);

            // 策略结果
            creditCacheBo.setExtParams(JSONObject.parseObject(JSON.toJSONString(creditInfoResp.getOuts())));
        } else {
            creditCacheBo = commonCreditAccountService.buildCreditCacheBo(creditInfo.getUid(), 0, 0, null, null, creditInfo.getCreditStatus(), "", creditInfo);
        }
        return creditCacheBo;
    }
}
