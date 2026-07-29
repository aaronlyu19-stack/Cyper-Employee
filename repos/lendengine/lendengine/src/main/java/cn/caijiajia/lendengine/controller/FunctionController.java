package cn.caijiajia.lendengine.controller;

import cn.caijiajia.auditcore.common.constant.LawStatusEnum;
import cn.caijiajia.auditcore.common.req.AuditReq;
import cn.caijiajia.auditcore.common.resp.AuditResp;
import cn.caijiajia.bankgateway.common.bo.NeedFaceDetectReq;
import cn.caijiajia.bankgateway.common.bo.PreLendReq;
import cn.caijiajia.bankgateway.common.bo.PreLendResp;
import cn.caijiajia.bankgateway.common.resp.NeedFaceDetectResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.lendengine.base.LELogger;
import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.bo.PayBo;
import cn.caijiajia.lendengine.client.delegator.AntiFraudFeignClientDelegator;
import cn.caijiajia.lendengine.common.bo.LendPurpose;
import cn.caijiajia.lendengine.common.bo.SimpleValueResp;
import cn.caijiajia.lendengine.common.bo.StrategyItemBo;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.req.*;
import cn.caijiajia.lendengine.common.resp.*;
import cn.caijiajia.lendengine.configuration.BankMappingConfig;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.lendconfig.ILendFuseConfigService;
import cn.caijiajia.lendengine.lendcommonservice.service.lendconfig.ILendHoldConfigService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.availablelimit.AvailableLimitInput;
import cn.caijiajia.lendengine.service.availablelimit.AvailableLimitOutput;
import cn.caijiajia.lendengine.service.availablelimit.IAvailableLimitService;
import cn.caijiajia.lendengine.service.availablelimit.LimitDetailOutput;
import cn.caijiajia.lendengine.service.impl.function.LendFunctionService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.impl.lendrecord.LendRecordServiceImpl;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.logmonitor.LogMonitorService;
import cn.caijiajia.lendengine.service.rebuild.RebuildService;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.ERROR_TT_NO_CREDIT;
import static cn.caijiajia.lendengine.constant.LendengineConstants.*;
import static cn.caijiajia.lendengine.controller.util.LERespUtil.respSuccess;

/**
 * le对外提供account、actualAccountType...
 */
@Slf4j
@RestController
@RequestMapping("/function")
@Api(tags = {"零散功能"})
public class FunctionController {

    private static Map<String, String> strategyKeyMap;

    static {
        strategyKeyMap = ImmutableMap.<String, String>builder().put("TRADE", SAFE_ACCOUNT_STRATEGY_ID).build();
    }

    private final String focusloan_balance_biz_key = "focusloan_balance";
    @Autowired
    private LendengineFunctions functions;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private IAvailableLimitService availableLimitService;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private ILendHoldConfigService lendHoldConfigService;
    @Autowired
    private ILendFuseConfigService lendFuseConfigService;
    @Autowired
    private LendFunctionService lendFunctionService;
    @Autowired
    private AntiFraudFeignClientDelegator antiFraudFeignClientDelegator;
    @Autowired
    private Configs configs;
    @Autowired
    private LogMonitorService logMonitorService;
    @Autowired
    private RebuildService rebuildService;
    @Autowired
    private LendRecordServiceImpl lendRecordService;
    @Autowired
    private FundConfigUtilService fundConfigUtilService;

    private static AvailableLimitResp buildAvailableLimitResp(AvailableLimitOutput availableLimitOutput) {
        return AvailableLimitResp.builder()
                .availableLimit(availableLimitOutput.getAvailableLimit())
                .assetAvailableLimit(availableLimitOutput.getAssetAvailableLimit())
                .build();
    }

    /**
     * 计算全局各账户额度详细信息
     *
     * @param limitDetailReq
     * @return
     */
    @RequestMapping(value = "/limit_detail", method = RequestMethod.GET)
    public LimitDetailResp calcLimitDetail(@Valid LimitDetailReq limitDetailReq) {
        LimitDetailOutput limitDetailOutput = availableLimitService.calcLimitDetail(limitDetailReq);
        return respSuccess(LimitDetailResp.builder()
                .bizTypeLimitMap(limitDetailOutput.getBizTypeLimitMap())
                .totalLimit(limitDetailOutput.getTotalLimit())
                .build());
    }

    @RequestMapping(value = "/actual_account", method = RequestMethod.GET)
    public ActualAccountResp getActualAccount(@Valid FunctionReq functionReq) {
        String accountType = functions.calcActualAccType(functionReq.getUid(), functionReq.getBizType(), functionReq.getAssetBank(), functionReq.getAssetProductId());
        Account account = functions.getActualAccount(functionReq.getUid(), accountType);
        return respSuccess(buildActualAccountResp(account, accountType));
    }

    @RequestMapping(value = "/availableLimit", method = RequestMethod.GET)
    public AvailableLimitResp getAvailableLimit(@Valid AvailableLimitReq availableLimitReq) {
        AvailableLimitInput availableLimitInput = new AvailableLimitInput();
        availableLimitInput.setAccountType(availableLimitReq.getAccountType());
        availableLimitInput.setUid(availableLimitReq.getUid());
        availableLimitInput.setLendSource(LendSourceService.forName(availableLimitReq.getLendSource()));
        availableLimitInput.setBizType(BizTypeCode.valueOf(availableLimitReq.getBizType()));
        availableLimitInput.setAssetBank(availableLimitReq.getAssetBank());
        availableLimitInput.setAssetProductId(availableLimitReq.getAssetProductId());
        AvailableLimitOutput availableLimitOutput = availableLimitService.calcAvailableLimit(availableLimitInput);
        return respSuccess(buildAvailableLimitResp(availableLimitOutput));
    }

    @RequestMapping(value = "/productId", method = RequestMethod.GET)
    public Integer getProductId(@Valid FunctionReq functionReq) {
        return functions.getProductId(functionReq.getBizType(), functionReq.getAccountType(), functionReq.getAssetProductId(), functionReq.getAssetBank());
    }

    @RequestMapping(value = "/groupId", method = RequestMethod.GET)
    public Integer getGroupId(@Valid FunctionReq functionReq) {
        return functions.getGroupId(functionReq.getAccountType(), functionReq.getStage());
    }

    @RequestMapping(value = "/actualAccType", method = RequestMethod.GET)
    public String getActualAccType(@Valid FunctionReq functionReq) {
        if (!EnumUtils.getIfPresent(BizTypeCode.class, functionReq.getBizType()).isPresent()) {
            throw new CjjClientException();
        }
        return functions.calcActualAccType(functionReq.getUid(), functionReq.getBizType(), functionReq.getAssetBank(), functionReq.getAssetProductId());
    }

    /**
     * 计算红包返现金额
     *
     * @param calcRewardAmountReq
     * @return
     */
    @RequestMapping(value = "/calcRewardAmount", method = RequestMethod.GET)
    public Integer calcRewardAmount(@Valid CalcRewardAmountReq calcRewardAmountReq) {
        return functions.calcRewardAmount(calcRewardAmountReq.getLendFeeRate(), calcRewardAmountReq.getFee(), calcRewardAmountReq.getCustomerIRR());
    }

    /**
     * 查询借款用途
     *
     * @param assetBank
     * @return
     */
    @RequestMapping(value = "/getLendPurpose/{assetBank}", method = RequestMethod.GET)
    public List<LendPurpose> getLendPurpose(@PathVariable String assetBank) {
        return functions.getLendPurpose(assetBank);
    }

    @RequestMapping(value = "/check_open_account", method = RequestMethod.POST)
    public CheckOpenAccountResp checkOpenAccount(@RequestBody CheckOpenAccountReq req) {
        return functions.checkOpenAccount(req);
    }

    /**
     * 查询banks对应关系
     *
     * @return
     */
    @RequestMapping(value = "/banks_mapping", method = RequestMethod.GET)
    public List<BankMappingConfig> queryBanksMapping() {
        return functions.queryBanksMapping();
    }

    private ActualAccountResp buildActualAccountResp(Account account, String accountType) {
        cn.caijiajia.lendengine.common.bo.Account accountResp = null;
        if (account != null) {
            accountResp = new cn.caijiajia.lendengine.common.bo.Account();
            modelMapper.map(account, accountResp);
        }
        return ActualAccountResp.builder()
                .account(accountResp)
                .actualAccountType(accountType)
                .build();
    }

    /**
     * 查询banks对应关系
     *
     * @return
     */
    @RequestMapping(value = "/banks", method = RequestMethod.GET)
    public List<BankMappingConfig> queryBanks() {
        return functions.queryBanks();
    }

    @RequestMapping(value = "/preLend", method = RequestMethod.POST)
    public PreLendApplyResp preLend(@RequestBody PreLendApplyReq preLendReq) {
        PreLendApplyResp preLendApplyResp = new PreLendApplyResp();
        if (Strings.isNullOrEmpty(preLendReq.getBank())) {
            preLendApplyResp.setRespCode(500);
            preLendApplyResp.setRespMsg("资方不能为空");
            preLendApplyResp.setStatus(TransResultStatus.FAILED.name());
            return preLendApplyResp;
        }

        PreLendReq lendReq = PreLendReq.builder()
                .uid(preLendReq.getUid())
                .amount(preLendReq.getAmount())
                .stage(preLendReq.getStage())
                .bizSerial(preLendReq.getBizSerial())
                .bankEnum(BankEnum.valueOf(preLendReq.getBank()))
                .build();
        // 扩展字段
        Map<String, Object> extMap = preLendReq.getExtMap();
        if (MapUtils.isNotEmpty(extMap)) {
            lendReq.setLendType(LEUtils.valueOf(extMap.get("lendType")));
            // 马消贷前协议增加lendCardNo
            lendReq.setLendCardNo(LEUtils.valueOf(extMap.get("lendCardNo")));
        }
        try {
            PreLendResp preLendResp = bankGatewayProxyService.preLend(lendReq);
            preLendApplyResp.setStatus(preLendResp.getStatus());
            preLendApplyResp.setUrl(preLendResp.getUrl());
            preLendApplyResp.setAssetId(preLendResp.getAssetId());
            preLendApplyResp.setPopupProtocolUrl(preLendResp.getPopupProtocolUrl());
        } catch (Exception e) {
            preLendApplyResp.setStatus(TransResultStatus.FAILED.name());
        }

        return preLendApplyResp;
    }

    /**
     * 判断是否需要
     *
     * @param needFaceDetectReq
     * @return
     */
    @RequestMapping(value = "/needFaceDetect", method = RequestMethod.POST)
    public LendNeedFaceDetectResp needFaceDetect(@RequestBody LendNeedFaceDetectReq needFaceDetectReq) {
        NeedFaceDetectReq req = modelMapper.map(needFaceDetectReq, NeedFaceDetectReq.class);
        NeedFaceDetectResp needFaceDetectResp = bankGatewayProxyService.needFaceDetect(req);

        return LendNeedFaceDetectResp.builder()
                .needFaceDetect(needFaceDetectResp.getNeedFaceDetect())
                .build();
    }

    @RequestMapping(value = "/rebuild", method = RequestMethod.POST)
    public LendengineBaseResp rebuildOrder(@RequestBody RebuildOrderReq rebuildOrderReq) {
        return rebuildService.rebuildOrder(rebuildOrderReq);
    }

    @RequestMapping(value = "/ignoreLimit/{orderNo}", method = RequestMethod.GET)
    public Boolean getIgnoreLimit(@PathVariable("orderNo") String orderNo) {
        LendRecord lendRecord = lendRecordService.getByOrderNo(orderNo, "lent");

        if (lendRecord != null) {
            String payBoJsonStr = lendRecord.getLendSnapshot();
            if (LendApplyEntranceBuilder.useBizFlow(payBoJsonStr)) {
                return true;
            }
            if (StringUtils.isBlank(payBoJsonStr)) {
                LELogger.getInstance().logWarn("必要参数不存在，忽略处理 orderNo is {}", JSONObject.toJSONString(orderNo));

                return false;
            }

            PayBo payBo = JSONObject.parseObject(payBoJsonStr, PayBo.class);
            return payBo.isIgnoreLimit();
        }
        return false;
    }

    @RequestMapping(value = "/generateOrderNo/{payBusinessType}", method = RequestMethod.GET)
    public String generateOrderNo(@PathVariable("payBusinessType") String payBusinessType) {
        return functions.generateOrderNo(payBusinessType);
    }

    @RequestMapping(value = "/generateCusOrderNo/{uid}", method = RequestMethod.GET)
    public String generateCusOrderNo(@PathVariable("uid") String uid) {
        return functions.generateCusOrderNo(uid);
    }

    @RequestMapping(value = "/hold_switch_byAssetId", method = RequestMethod.POST)
    public void holdSwitchForDocking(@RequestBody HoldAndFuseBaseReq baseReq) {
        lendHoldConfigService.holdByAssetId(baseReq);
    }

    @RequestMapping(value = "/fuse_switch_byAssetId", method = RequestMethod.POST)
    public void fuseSwitchForDocking(@RequestBody HoldAndFuseBaseReq baseReq) {
        lendFuseConfigService.fuseByAssetId(baseReq);
    }

    @RequestMapping(value = "/dockingResult/{orderNo}", method = RequestMethod.GET)
    public Object getDockingResult(@PathVariable("orderNo") String orderNo) {
        LendRecord lendRecord = lendRecordService.getByOrderNo(orderNo, "lent");

        if (lendRecord != null) {
            String payBoJsonStr = lendRecord.getLendSnapshot();
            if (StringUtils.isBlank(payBoJsonStr)) {
                LELogger.getInstance().logWarn("必要参数不存在，忽略处理 orderNo is {}", JSONObject.toJSONString(orderNo));
                return null;
            }

            PayBo payBo = null;
            try {
                payBo = JSON.parseObject(payBoJsonStr, PayBo.class);
                return payBo.getExtField();
            } catch (Exception e) {
                LELog.info(log, () -> "lendRecord.lendSnapshot反序列化为payBo失败");
            }
            if (payBo == null) {
                LendApplyBo lendApplyBo = JSON.parseObject(payBoJsonStr, LendApplyBo.class);
                return lendApplyBo.getExtField();
            }
        }
        return null;
    }

    @ApiOperation("百信闪付结果回调")
    @RequestMapping(value = "/bx_dcp_callback", method = RequestMethod.POST)
    public LendengineBaseResp BXDCPOrderCallback(@RequestBody BXOrderResult bxOrderResult) {
        LendengineBaseResp resp = new LendengineBaseResp();
        try {
            lendFunctionService.updateBxOrderEventStatus(bxOrderResult.getOrderNo(), bxOrderResult.getOrderStatus(), bxOrderResult.getBizSerial());
        } catch (Exception e) {
            LELog.warn(log, e, () -> "bx order callback error");
            resp.fail(e);
            throw e;
        }
        resp.success();
        return resp;
    }

    @ApiOperation("借款来源列表")
    @RequestMapping(value = "/enum/lendSourceCode", method = RequestMethod.GET)
    public LendSourceCodeQueryResp enumLendSourceCode() {
        return lendFunctionService.queryLendSource();
    }

    @RequestMapping(value = "/lend_strategy", method = RequestMethod.POST)
    public LendStrategyResp getLendTradeStrategy(@RequestBody LendStrategyReq req) {

        String strategyKey = Optional.ofNullable(strategyKeyMap).map(m -> MapUtils.getString(m, req.getScene())).orElse(SAFE_ACCOUNT_STRATEGY_ID);

        // 确保 facts 非空，并注入 assetType（轻重资产标识）
        // bnk_nam 为空时默认重资产（HEAVY）
        Map<String, Object> facts = Optional.ofNullable(req.getExtMap())
                .orElseGet(HashMap::new);
        if (!facts.containsKey("assetType")) {
            String bnkNam = MapUtils.getString(facts, "bnk_nam");
            String assetType = StringUtils.isNotBlank(bnkNam) && fundConfigUtilService.isLightAssetBank(bnkNam)
                    ? "LIGHT" : "HEAVY";
            facts.put("assetType", assetType);
        }

        AuditReq auditReq = AuditReq.builder()
                .uid(req.getUid())
                .reqSerialNo(req.getBizSerial())
                .bizSerialNo(req.getBizSerial())
                .channel(req.getLendSource())
                .product(req.getBizType())
                .bizType(strategyKey)
                .facts(facts)
                .build();
        //透传scene
        if (auditReq.getFacts() != null && !auditReq.getFacts().containsKey("scene")) {
            auditReq.getFacts().put("scene", req.getScene());
        }
        // 调用策略
        AuditResp auditResp = null;
        try {
            auditResp = antiFraudFeignClientDelegator.antiFraudTrade(auditReq);
        } catch (Exception e) {
            log.error("get strategy error", e);
        }

        LendStrategyResp lendStrategyResp = Optional.ofNullable(auditResp)
                .filter(resp -> LawStatusEnum.SUCCESS.name().equals(resp.getResult()) && MapUtils.isNotEmpty(resp.getOuts()))
                .map(m -> buildRespMap(m))
                .orElseGet(() -> defaultStrategyResp(strategyKey));

        return lendStrategyResp;
    }

    private LendStrategyResp buildRespMap(AuditResp auditResp) {
        StrategyItemBo strategyItemBo = Optional.ofNullable(auditResp.getOuts()).map(m ->
                StrategyItemBo.builder()
                        .itemCode(MapUtils.getString(m, SAFE_ACCOUNT_STRATEGY_CHECK_CODE))
                        .remark(MapUtils.getString(m, SAFE_ACCOUNT_STRATEGY_REASON_CODE))
                        .extMap(resolveStrategyMap(m))
                        .build()
        ).get();

        return LendStrategyResp.builder()
                .executeItems(Lists.newArrayList(strategyItemBo))
                .build();
    }

    public Map<String, Object> resolveStrategyMap(Map<String, Object> m) {
        Map<String, Object> result = new HashMap<>();
        result.put("faceCheckFlag", StringUtils.indexOf("12", MapUtils.getString(m, SAFE_ACCOUNT_STRATEGY_CHECK_CODE)) > -1 ? "0"
                : MapUtils.getString(m, SAFE_ACCOUNT_STRATEGY_FACE_CHECK));
        result.put("faceOperateCount", MapUtils.getString(m, SAFE_ACCOUNT_STRATEGY_FACE_COUNT));
        result.put("reason", MapUtils.getString(m, SAFE_ACCOUNT_STRATEGY_REASON));
        return result;
    }

    /**
     * 策略兜底返回
     *
     * @param strategyKey   策略 key
     * @return  兜底结果
     */
    private LendStrategyResp defaultStrategyResp(String strategyKey) {
        if (SAFE_ACCOUNT_STRATEGY_ID.equals(strategyKey)) {
            StrategyItemBo strategyItemBo = StrategyItemBo.builder()
                    .itemCode(DEFAULT_STRATEGY_FACE)
                    .build();

            return LendStrategyResp.builder()
                    .executeItems(Lists.newArrayList(strategyItemBo))
                    .build();
        }

        throw ExceptionUtils.newClientException(ERROR_TT_NO_CREDIT);
    }

    @ApiModelProperty("冲正置失败")
    @RequestMapping(value = "/reverse_order", method = RequestMethod.POST)
    public LendengineBaseResp reverseOrder(@RequestBody BXOrderResult req) {
        LendengineBaseResp resp = new LendengineBaseResp();
        lendFunctionService.reverseOrder(req.getOrderNo());
        resp.success();
        return resp;
    }

    @ApiModelProperty("轻资产状态修复")
    @RequestMapping(value = "/light/repair", method = RequestMethod.POST)
    public LightStatusRepairResp lightRepair(@Valid @RequestBody LightStatusRepairReq repairReq) {
        lendFunctionService.lightRepair(repairReq);
        return LightStatusRepairResp.builder()
                .failRepairs(repairReq.getRepairBos().stream().filter(bo -> StringUtils.isNotBlank(bo.getFailReason())).collect(Collectors.toList()))
                .build();
    }

    @ApiModelProperty("小贷余额查询")
    @RequestMapping(value = "/focusLoanBalance/{payChannel}/{merchId}", method = RequestMethod.POST)
    public Long focusLoanBalance(@PathVariable("merchId") String merchId, @PathVariable("payChannel") String payChannel) {
        Map<String, Long> balances = lendFunctionService.queryFocusLoanBalance();
        if (balances.containsKey(payChannel + merchId)) {
            Long balance = balances.get(payChannel + merchId);
            logMonitorService.logJson(focusloan_balance_biz_key, "balance", balance);
            return balance;
        }
        LELog.warn(log, null, () -> LogPayLoad.of("小贷余额查询查询异常", merchId, payChannel, balances));
        return -1L;
    }

    @ApiOperation("查询用户ip代理code")
    @GetMapping(value = "/ip/proxy/code")
    public List<String> getIpv6ProxyCode(@RequestParam(name = "uid") String uid) {
        return lendFunctionService.getIpv6ProxyCode(uid);
    }

    @ApiOperation("查询用户ip代理code和IP对应关系")
    @GetMapping(value = "/ip/proxy/code/map")
    public Map<String, String> getIpv6ProxyCodeMap(@RequestParam(name = "uid") String uid) {
        return lendFunctionService.getIpv6ProxyCodeMap(uid);
    }

}
