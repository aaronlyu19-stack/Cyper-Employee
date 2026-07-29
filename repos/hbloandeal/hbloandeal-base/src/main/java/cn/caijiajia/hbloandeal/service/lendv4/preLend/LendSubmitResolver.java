package cn.caijiajia.hbloandeal.service.lendv4.preLend;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.BusinessSupplementRecord;
import cn.caijiajia.hbloandeal.bo.ConvenientLendConfig;
import cn.caijiajia.hbloandeal.bo.IpAssetBo;
import cn.caijiajia.hbloandeal.bo.LendV4SubmitBo;
import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.bo.convenient.ConvenientV4ShowConfigBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.enums.JudgeEnum;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.constants.SwitchConstant;
import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import cn.caijiajia.hbloandeal.delegator.CardDelegator;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.lend.msg.LendSubmitExceptionMsg;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.MatchErrorCodeMsgInfo;
import cn.caijiajia.hbloandeal.lend.v4.LendLimitCacheBo;
import cn.caijiajia.hbloandeal.service.BusinessSupplementRecordService;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.LogMonitorService;
import cn.caijiajia.hbloandeal.service.lendApplet.AppletSupportService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.prelend.PreLendManage;
import cn.caijiajia.hbloandeal.service.lendv4.LoanProductCdService;
import cn.caijiajia.hbloandeal.service.lendv4.riskBlock.LendBlockService;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.hbloandeal.util.ExceptionUtils;
import cn.caijiajia.hbloandeal.util.LendSupplementGrayUtils;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.hbloandeal.util.util.LendAmountUtils;
import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.common.req.LendSubmitReq;
import cn.caijiajia.lendengine.common.resp.LendSubmitResp;
import cn.caijiajia.lendfacade.common.resp.LendSubmitResponse;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import cn.caijiajia.switchs.starter.core.SwitchContext;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.common.LogMonitorUtil.CONVENIENT_LEND_LEND_SUBMIT_BLOCK;
import static cn.caijiajia.hbloandeal.common.LogMonitorUtil.CONVENIENT_LEND_LEND_SUBMIT_SUPPLEMENT;
import static cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants.*;
import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.CODE_MSG_TYPE_CONFIRM;
import static cn.caijiajia.hbloandeal.common.constants.ErrorResponseConstants.*;

/**
 * 借款4.0 借款提交
 *
 * @author gyk
 * @date 2022/02/24 12:18
 *
 * @author: gyk
 **/
@Slf4j
@Service
public class LendSubmitResolver implements LendResolver<PreLendV2Req, PreLendV2Resp> {

    @Autowired
    private Configs configs;

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private LendBlockService lendBlockService;

    @Autowired
    private LendSupplementGrayUtils lendSupplementGrayUtils;

    @Autowired
    private LendPrepositionRecordService recordService;

    @Autowired
    private AppletSupportService appletSupportService;

    @Autowired
    private LogMonitorService logMonitorService;

    @Autowired
    private PreLendManage preLendManage;

    @Autowired
    private TryLendV4Manage tryLendV4Manage;

    @Autowired
    private LoanProductCdService loanProductCdService;

    @Autowired
    private LendUpgradeConfigs lendUpgradeConfigs;

    @Autowired
    private SwitchContext switchContext;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private BusinessSupplementRecordService businessSupplementRecordService;




    private static final String IS_CONTINUE = "isContinue";

    private static final String APPLET_RESP = "resp";

    /**
     * 借款提交主逻辑
     *
     * @param req 客户端请求
     * @return 客户端返回
     */
    @Override
    public PreLendV2Resp resolveLendProcess(PreLendV2Req req){
        //借款提交到LE
        LendV4SubmitBo lendV4SubmitBo = lendSubmit(req);
        if (null != lendV4SubmitBo.getPreLendV2Resp()){
            return lendV4SubmitBo.getPreLendV2Resp();
        }
        LendSubmitResp lendSubmitResp = lendV4SubmitBo.getLendSubmitResp();
        //转化成借款3.0响应体
        LendSubmitResponse response = JSON.parseObject(JSON.toJSONString(lendSubmitResp),LendSubmitResponse.class);
        //后置补件
        PreLendV2Resp blockResp = postSupplement(req,lendSubmitResp, LendTypeEnum.LOAN.name());
        //极速借款判断
        PreLendV2Resp convenientBlockResp = convenientSubmitCheck(req,blockResp);
        if (null != convenientBlockResp ){
            return convenientBlockResp;
        }
        //主营补件阻断返回
        if (null != blockResp && BooleanUtils.isFalse(LendSubmitNextStep.TRANSACTION_CODE.equals(blockResp.getLendSubmitNextStep()))){
            return blockResp;
        }
        // 提交成功打点，埋点到hive
        sendLogMonitorSuccess();

        // 同程：缓存同程资方的参数
        cacheTongchengParams(req);

        // 构建客户端请求返回体
        PreLendV2Resp resp = buildLendV4PreLendResp(blockResp,req,response);

        // 网络加速代理：根据资方是否需要by地域代理
        needZoneProxy(req, response, resp);

        // 借款反欺诈
        generateTradeSafeToken(req, resp);

        //借款4.0支持极速借款相关
        if (null != req.getScene()
                && LendSchemeSceneEnum.isConvenientLend(req.getScene().name())
                && 0 == configs.getConvenientNeedSendVCodeGray() ){
            resp.setLendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_SECURITY_LEND);
        }
        return resp;
    }

    /**
     * 向le发起借款提交请求
     *
     * @param preLendV2Req 客户端请求
     * @return le返回
     */
    @Nullable
    private LendV4SubmitBo lendSubmit(PreLendV2Req preLendV2Req) {
        LendSubmitResp lendSubmitResp = null;
        //实时调用
        String loanLifeToken = preLendV2Req.getLoanLifeToken();
        String assetBank = lendV2CacheService.getAssetBank(loanLifeToken);
        LendSubmitReq lendSubmitReq = buildLendV4SubmitRequest(preLendV2Req);
        try {
            lendSubmitResp = lendEngineFeignClient.submitLend(lendSubmitReq);
        } catch (Exception e) {
            PreLendV2Resp resp = handLendSubmitException(assetBank, loanLifeToken, e, preLendV2Req.getScene());
            return LendV4SubmitBo.builder().preLendV2Resp(resp).build();
        }
        //记录le调用成功日志
        recordService.lendSubmitLeRecord("success",preLendV2Req.getLoanLifeToken(),true);
        return LendV4SubmitBo.builder().lendSubmitResp(lendSubmitResp).build();
    }

    /**
     * 借款4.0 - 处理le提交异常
     *
     * @param assetBank     资方
     * @param loanLifeToken loanLifeToken
     * @param e             异常
     * @param scene         借款场景
     */
    public PreLendV2Resp handLendSubmitException(String assetBank, String loanLifeToken, Exception e, LendSchemeSceneEnum scene) {
        log.info("handLendSubmitException-error:{}",JSON.toJSONString(e));
        if (e instanceof HttpClientException){
            if (((HttpClientException) e).getErrorResponse().getCode() == 8428 && BankEnum.MSXF.name().equals(assetBank)){
                // 单独处理马上错误对客话术
                sendLogMonitorException(LendSubmitExceptionMsg.LEND_NEW_SUBMIT_MSXF_EXCEPTION_MSG, configs.getPreLendAccountTip(), loanLifeToken,"8428");
                throw new CjjClientException(ErrorResponseConstants.MSXF_LEND_SUBMIT_ACCOUNT_ERROR_CORDE, configs.getPreLendAccountTip());
            }
            if (null != configs.getLendV4SupplementControlBo() && 1 == configs.getLendV4SupplementControlBo().getLendV4SupportLendSubmitExceptionAlert()){
                //获取错误码映射话术配置
                Map<String, MatchErrorCodeMsgInfo> errorCodeMessage = configs.getLendV3ErrorCodeMessage();
                Integer errCode = ((HttpClientException)e).getErrorResponse().getCode();
                String errMsg = ((HttpClientException)e).getErrorResponse().getMessage();
                // 借款路由失败专项处理
                PreLendV2Resp limitLessProcess = dealLimitLessProcess(errCode, errMsg, errorCodeMessage, scene, loanLifeToken);
                if (null != limitLessProcess) {
                    return limitLessProcess;
                }
                MatchErrorCodeMsgInfo errorCodeMsgInfo = errorCodeMessage.get(String.valueOf(errCode));
                //这里没有code码话术映射，直接使用le的错误描述
                if (null == errorCodeMsgInfo){
                    sendLogMonitorException(LendSubmitExceptionMsg.LEND_OLD_SUBMIT_COMMON_EXCEPTION_MSG, recordService.buildErrorMsg(e, null), loanLifeToken,String.valueOf(errCode));
                    throw new CjjClientException(422, ExceptionUtils.analysisHttpClientExceptionMessage(e.getMessage(),e));
                }
                //确认框
                if (errorCodeMsgInfo.getType().equals(CODE_MSG_TYPE_CONFIRM)) {
                    return buildLendSubmitExceptionConfirm(errorCodeMsgInfo, errCode, loanLifeToken, scene);
                }
                return buildLendSubmitExceptionAlert(errorCodeMsgInfo, errCode, loanLifeToken, scene);
            }
        }
        // 这里没有code码话术映射，直接使用le的错误描述
        log.info("借款提交拦截不属于HttpClientException异常:{}",JSON.toJSONString(e));
        sendLogMonitorException(LendSubmitExceptionMsg.LEND_OLD_SUBMIT_COMMON_EXCEPTION_MSG, recordService.buildErrorMsg(e, null), loanLifeToken,String.valueOf(422));
        throw new CjjClientException(422, ExceptionUtils.analysisHttpClientExceptionMessage(e.getMessage(),e));
    }

    /**
     * 构建请求le的参数
     *
     * @param preLendV2Req 客户端req
     * @return LendSubmitReq
     */
    private LendSubmitReq buildLendV4SubmitRequest(PreLendV2Req preLendV2Req) {
        String loanLifeToken = preLendV2Req.getLoanLifeToken();
        String couponId = preLendV2Req.getCouponId();
        LendSubmitReq req = new LendSubmitReq();
        req.setUid(preLendV2Req.getUid());
        req.setBizType(lendV2CacheService.getBizType(loanLifeToken));
        req.setLendSource(tryLendV4Manage.buildLendSource());
        req.setLendCardId(preLendV2Req.getLendCardId());
        req.setRepayCardId(preLendV2Req.getRepayCardId());
        req.setAssetBank(lendV2CacheService.getAssetBank(loanLifeToken));
        req.setAssetProductId(lendV2CacheService.getAssetProductId(loanLifeToken));
        req.setLendAmount(preLendV2Req.getLendAmount());
        req.setStage(preLendV2Req.getStage());
        req.setBizSerial(loanLifeToken);
        req.setLendType(lendV2CacheService.getLendType(loanLifeToken));
        // 单独兼容安卓的逻辑，安卓如果传0会有问题，这段兼容代码很恶心
        if (StringUtils.isNotBlank(couponId) && !StringUtils.equals(couponId, "0")) {
            req.setCouponId(couponId);
        }
        //灵活还款需求后-优先判断le路由返回的
        String productCd = loanProductCdService.buildProductCd(loanLifeToken);
        if (StringUtils.isNotEmpty(productCd)){
            req.setProductCd(productCd);
        }
        //电销在线借款标识
        if (BooleanUtils.isTrue(lendV2CacheService.queryOnLineLendFlag(loanLifeToken))){
            req.setBizTypeTag(BizTypeTagCode.CALLBOX.name());
        }
        // 借款路由失败-降额开关 排除极速借款
        if (!(null != preLendV2Req.getScene() && LendSchemeSceneEnum.isConvenientLend(preLendV2Req.getScene().name()))){
            req.setLimitLessGrayFlag(1 == configs.getLimitLessGrayConfig());
        }
        return req;
    }

    /**
     * 处理后置补件
     *
     * @param lendSubmitResp LE返回的借款提交信息
     * @return LendSubmitReq
     */
    public PreLendV2Resp postSupplement(PreLendV2Req preLendV2Req, LendSubmitResp lendSubmitResp,String lendType){
        log.info("LE返回的借款提交信息:{}",JSON.toJSONString(lendSubmitResp));
        if (null == lendSubmitResp){
            return null;
        }
        //获取后置风险阻断信息
        LendSubmitResp.LendRiskBlockRespForLendSubmit lendRiskBlockResp = lendSubmitResp.getLendRiskBlockResp();
        if (null == lendRiskBlockResp){
            return null;
        }
        String riskBlockType = lendRiskBlockResp.getRiskBlockType();

        //获取后置补件列表
        List<ExecutionItemV2> executionItemV2List = lendRiskBlockResp.getExecutionItemV2List();

        //过滤获取风险补件列表
        executionItemV2List = lendBlockService.filterGetRiskItems(executionItemV2List);

        // 借款5.0标识为true，则支持通讯录, 否则不支持
        if (BooleanUtils.isNotTrue(preLendV2Req.getLendV5Flag())){
            executionItemV2List = executionItemV2List.stream().filter(x -> !BlockSupplementInfoType.CONTACT_INFO.name().equals(x.getCode())).collect(Collectors.toList());
        }

        lendRiskBlockResp.setExecutionItemV2List(executionItemV2List);

        //补件-校验补件类型
        if (!lendBlockService.isSupportRiskAndBlock(executionItemV2List,riskBlockType)){
            return null;
        }

        //判断是否是轻资产阻断（需要告警）
        logMonitorService.preLendLightSupplementException(riskBlockType,preLendV2Req.getLoanLifeToken());

        //不需要补件
        if (CollectionUtils.isEmpty(executionItemV2List)){
            if (LendRiskBlockType.PASS.name().equals(riskBlockType)){
                return null;
            }
            //强制阻断
            if (LendRiskBlockType.BLOCK.name().equals(riskBlockType)){
                if (0 == lendSupplementGrayUtils.getLendV4SupportPostBlock()){
                    return null;
                }
                return lendBlockService.dealPostForceBlock(preLendV2Req.getUid(),lendRiskBlockResp,preLendV2Req.getLoanLifeToken());
            }
        }

        //小程序后置补件不支持通讯录相关(兜底逻辑，正常风险不会返回)
        try{
            Map<String,Object> appletResult = dealAppletPostContactRiskBlock(lendRiskBlockResp,preLendV2Req,executionItemV2List,riskBlockType);
            Boolean isContinue = (Boolean) appletResult.get(IS_CONTINUE);
            if (BooleanUtils.isFalse(isContinue)){
                Object resp = appletResult.get(APPLET_RESP);
                if (null == resp){
                    return null;
                }
                return (PreLendV2Resp)resp;
            }
        }catch (Exception e){
            log.info("小程序后置补件不支持通讯录相关异常:{}",e);
        }
        //需要补件
        return lendBlockService.dealPostRiskBlock(preLendV2Req,lendRiskBlockResp,lendSubmitResp,lendType);
    }

    /**
     * 构建客户端请求返回体
     *
     * @param blockResp 风险阻断返回
     * @param req 借款第三步请求
     * @param response 借款3.0Le提交响应
     * @return PreLendV2Resp
     */
    private PreLendV2Resp buildLendV4PreLendResp(PreLendV2Resp blockResp,PreLendV2Req req,LendSubmitResponse response){
        PreLendV2Resp resp = PreLendV2Resp.builder().build();
        if (null == blockResp){
            resp.setLendSubmitNextStep(LendSubmitNextStep.TRANSACTION_CODE);
            resp.setTransactionCode(buildTransactionCodeParams(req, response));
            return resp;
        }
        return blockResp;
    }

    /**
     * 小程序后置补件不支持通讯录相关
     *
     * @param executionItemV2List 补件列表
     *
     * @return PreLendV2Resp
     */
    public Map<String,Object> dealAppletPostContactRiskBlock(LendSubmitResp.LendRiskBlockRespForLendSubmit lendRiskBlockResp,PreLendV2Req preLendV2Req,List<ExecutionItemV2> executionItemV2List,String riskBlockType){
        Map<String,Object> result = Maps.newHashMap();
        //不是小程序的话，继续往下走
        if (BooleanUtils.isFalse(appletSupportService.isHitGray())){
            result.put(IS_CONTINUE,true);
            return result;
        }
        //单一补件
       if (executionItemV2List.size() == 1){
           boolean isContact = BlockSupplementInfoType.CONTACT_INFO.name().equals(executionItemV2List.get(0).getCode());
           boolean isBlock =  LendRiskBlockType.BLOCK.name().equals(riskBlockType);
            //通讯录 + block
           if (isContact && isBlock){
               if (0 == lendSupplementGrayUtils.getLendV4SupportPostBlock()){
                   //整体不能继续往下走
                   result.put(IS_CONTINUE,false);
                   result.put(APPLET_RESP,null);
                   return result;
               }
               //当成纯阻断处理
               PreLendV2Resp appletBlockResp = lendBlockService.dealPostForceBlock(preLendV2Req.getUid(),lendRiskBlockResp,preLendV2Req.getLoanLifeToken());
               result.put(IS_CONTINUE,false);
               result.put(APPLET_RESP,appletBlockResp);
               return result;
           }
           //通讯录补件
           if (isContact){
               //当成通过处理，整体不能继续往下走
               result.put(IS_CONTINUE,false);
               result.put(APPLET_RESP,null);
               return result;
           }
           //继续往下走
           result.put(IS_CONTINUE,true);
           return result;
       }else {
           //补件列表
           boolean isContainContact = executionItemV2List.stream().anyMatch(x -> BlockSupplementInfoType.CONTACT_INFO.name().equals(x.getCode()));
          //包含通讯录补件
          if (isContainContact){
              //剔除通讯录，整体继续往下走
              executionItemV2List = executionItemV2List.stream().filter(x -> !BlockSupplementInfoType.CONTACT_INFO.name().equals(x.getCode())).collect(Collectors.toList());
              lendRiskBlockResp.setExecutionItemV2List(executionItemV2List);
          }
           //整体继续往下走
           result.put(IS_CONTINUE,true);
           return result;
       }
    }

    /**
     * 极速借款支持借款4.0提交校验
     *
     * @param req       客户端请求
     * @param blockResp 风险后置补件返回
     * @return 客户端返回
     */
    public PreLendV2Resp convenientSubmitCheck(PreLendV2Req req, PreLendV2Resp blockResp) {
        try {
            if (null == req.getScene()) {
                return null;
            }
            if (BooleanUtils.isFalse(LendSchemeSceneEnum.isConvenientLend(req.getScene().name()))) {
                return null;
            }
            if (null == blockResp) {
                return null;
            }
            ConfirmInfo convenientConfirm = buildConvenientConfirmInfo(req.getScene());

            //极速借款被阻断
            PreLendV2Resp blockOverInfo = dealBlockOver(blockResp, convenientConfirm);
            if (null != blockOverInfo) {
                return blockOverInfo;
            }
            //极速借款未成功(当成拦截处理)
            PreLendV2Resp failOverInfo = dealFailOver(blockResp, convenientConfirm);
            if (null != failOverInfo) {
                return failOverInfo;
            }

        } catch (Exception e) {
            log.info("极速借款-处理4.0流程返回异常");
        }
        return null;
    }

    /**
     * 根据场景构建确认弹框对客信息
     *
     * @param scene 极速借款场景
     * @return 确认框信息
     */
    private ConfirmInfo buildConvenientConfirmInfo(LendSchemeSceneEnum scene) {
        // 极速三期
        if (LendSchemeSceneEnum.isConvenientLendV3(scene)) {
            ConvenientV4ShowConfigBo convenientV4ShowConfigBo = lendUpgradeConfigs.getConvenientV4ShowConfigBo();
            return preLendManage.buildConvenientConfirm(convenientV4ShowConfigBo.getConvenientConfirmConfig());
        } else {
            ConvenientLendConfig config = configs.getConvenientLendInfo();
            return preLendManage.buildConvenientConfirm(config.getConvenientConfirmConfig());
        }
    }

    /**
     * 处理因阻断导致的返回
     *
     * @param blockResp         阻断信息
     * @param convenientConfirm 确认弹框
     * @return 返回
     */
    private PreLendV2Resp dealBlockOver(PreLendV2Resp blockResp, ConfirmInfo convenientConfirm) {
        if (LendSubmitNextStep.NEXT_STEP_BLOCK_ALERT_TOOLTIP.equals(blockResp.getLendSubmitNextStep())
                || LendSubmitNextStep.NEXT_STEP_BLOCK_CONFIRM_TOOLTIP.equals(blockResp.getLendSubmitNextStep())) {
            //记录日志
            logMonitorService.metricsLogJson(CONVENIENT_LEND_LEND_SUBMIT_BLOCK);
            return PreLendV2Resp.builder()
                    .confirmInfo(convenientConfirm)
                    .lendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                    .reasonCode(CONVENIENT_LEND_LEND_SUBMIT_BLOCK_ERROR_CODE)
                    .reasonDesc(convenientConfirm.getMessage())
                    .build();
        }
        return null;
    }

    /**
     * 处理因失败导致的返回
     *
     * @param blockResp         阻断信息
     * @param convenientConfirm 确认弹框
     * @return 返回
     */
    private PreLendV2Resp dealFailOver(PreLendV2Resp blockResp, ConfirmInfo convenientConfirm) {
        if (BooleanUtils.isFalse(LendSubmitNextStep.TRANSACTION_CODE.equals(blockResp.getLendSubmitNextStep()))) {
            //记录日志
            logMonitorService.metricsLogJson(CONVENIENT_LEND_LEND_SUBMIT_SUPPLEMENT);
            return PreLendV2Resp.builder()
                    .confirmInfo(convenientConfirm)
                    .lendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                    .reasonCode(CONVENIENT_LEND_LEND_SUBMIT_SUPPLEMENT_ERROR_CODE)
                    .reasonDesc(convenientConfirm.getMessage())
                    .build();
        }
        return null;
    }

    /**
     * 借款提交异常code码处理 - confirm
     *
     * @param errorCodeMsgInfo 配置信息
     * @param errCode          错误码
     * @param loanLifeToken    借款生命周期
     * @return 借款提交返回
     */
    private PreLendV2Resp buildLendSubmitExceptionConfirm(MatchErrorCodeMsgInfo errorCodeMsgInfo, Integer errCode, String loanLifeToken, LendSchemeSceneEnum scene) {
        // 极速借款场景
        if (null != scene && LendSchemeSceneEnum.isConvenientLend(scene.name())){
            sendLogMonitorException(LendSubmitExceptionMsg.LEND_OLD_SUBMIT_COMMON_EXCEPTION_MSG, errorCodeMsgInfo.getConfirmInfo().getMessage(), loanLifeToken, String.valueOf(errCode));
            return PreLendV2Resp.builder()
                    .confirmInfo(errorCodeMsgInfo.getConfirmInfo())
                    .lendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                    .build();
        }
        //借款试算重试处理
        String customerMessage = errorCodeMsgInfo.getConfirmInfo().getMessage();
        LendSubmitNextStep lendSubmitNextStep = LendSubmitNextStep.NEXT_STEP_BLOCK_CONFIRM_TOOLTIP;
        if (LEND_AMOUNT_GREATER_THAN_USER_AVAILABLE_LESS_MIN_CUSTOMER_CODE.equals(String.valueOf(errCode))) {
            LendLimitCacheBo lendLimitCacheBo = lendV2CacheService.queryLendLimitCache(loanLifeToken);
            String message = errorCodeMsgInfo.getConfirmInfo().getMessage();
            customerMessage = String.format(message, MoneyUtil.fenInteger2YuanBigDecimal(lendLimitCacheBo.getAvailableLimit()));
            errorCodeMsgInfo.getConfirmInfo().setMessage(customerMessage);
            lendSubmitNextStep = LendSubmitNextStep.NEXT_STEP_RETRY_CONFIRM_TOOLTIP;
            sendLogMonitorException(LendSubmitExceptionMsg.LEND_OLD_SUBMIT_COMMON_EXCEPTION_MSG, customerMessage, loanLifeToken, String.valueOf(errCode));
            return PreLendV2Resp.builder().confirmInfo(errorCodeMsgInfo.getConfirmInfo())
                    .lendSubmitNextStep(lendSubmitNextStep)
                    .build();
        }
        //记录前置表
        sendLogMonitorException(LendSubmitExceptionMsg.LEND_OLD_SUBMIT_COMMON_EXCEPTION_MSG, customerMessage, loanLifeToken, String.valueOf(errCode));
        //返回
        return PreLendV2Resp.builder().blockConfirmInfo(errorCodeMsgInfo.getConfirmInfo())
                .lendSubmitNextStep(lendSubmitNextStep)
                .build();
    }

    /**
     * 借款提交异常code码处理 - alert
     *
     * @param errorCodeMsgInfo 配置信息
     * @param errCode          错误码
     * @param loanLifeToken    借款生命周期
     * @return 借款提交返回
     */
    private PreLendV2Resp buildLendSubmitExceptionAlert(MatchErrorCodeMsgInfo errorCodeMsgInfo, Integer errCode, String loanLifeToken, LendSchemeSceneEnum scene) {
        //记录前置表
        sendLogMonitorException(LendSubmitExceptionMsg.LEND_NEW_SUBMIT_COMMON_EXCEPTION_MSG, errorCodeMsgInfo.getAlertInfo().getMessage(), loanLifeToken, String.valueOf(errCode));
        // 极速借款识别枚举替换
        if (null != scene && LendSchemeSceneEnum.isConvenientLend(scene.name())) {
            return PreLendV2Resp.builder()
                    .lendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_ALERT_TOOLTIP)
                    .alertInfo(errorCodeMsgInfo.getAlertInfo())
                    .build();
        }
        //默认阻断提示框
        return PreLendV2Resp.builder()
                .lendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_BLOCK_ALERT_TOOLTIP)
                .blockAlertInfo(errorCodeMsgInfo.getAlertInfo())
                .build();
    }


    /**
     * 处理额度不足
     *
     * @param errCode 错误码，用于判断错误类型。
     * @param errMsg 错误信息，包含具体的错误详情，格式可能为"错误描述:可用限额"。
     * @param errorCodeMessage 错误码和错误信息的映射，用于根据错误码获取对应的错误提示信息。
     * @param scene 借款场景
     * @return 返回响应对象，包含下一步操作提示和可用最大借贷额等信息；若不满足特定错误码，则返回null。
     */
    private PreLendV2Resp dealLimitLessProcess(Integer errCode, String errMsg, Map<String, MatchErrorCodeMsgInfo> errorCodeMessage, LendSchemeSceneEnum scene, String loanLifeToken) {
        try {
            // 极速借款不支持
            if (null != scene && LendSchemeSceneEnum.isConvenientLend(scene.name())) {
                return null;
            }
            // 轻资产不支持
            if (AccountType.ACCOUNT_TYPE_LIGHT.equals(lendV2CacheService.getAccountType(loanLifeToken))){
                return null;
            }
            if (!LEND_AMOUNT_ROUTE_ERROR_LESS_AVAILABLE_CODE.equals(String.valueOf(errCode))) {
                return null;
            }
            if (StringUtil.isNotEmpty(errMsg)) {
                errMsg = StringUtil.isNullOrEmpty(errMsg) ? LendSubmitExceptionMsg.LEND_SUBMIT_LIMIT_LESS_EXCEPTION_MSG : errMsg;
                sendLogMonitorException(LendSubmitExceptionMsg.LEND_OLD_SUBMIT_COMMON_EXCEPTION_MSG, errMsg, loanLifeToken, String.valueOf(errCode));
                return buildPreLendV2Resp(parseAvailableLimit(errMsg));
            }
        } catch (Exception e) {
            log.warn(BUILD_LIMIT_LESS_RE_ROUTE_EXCEPTION_MSG, e);
            return createErrorResp(errorCodeMessage);
        }
        return null;
    }


    /**
     * 解析可用额度
     * 该方法将错误消息字符串分割并解析，以获取可用限制的值。
     *
     * @param errMsg 错误消息字符串，预期格式为"错误信息:可用限制"，其中"可用限制"为整数。
     * @return 返回解析后的可用限制值，该值经过LendAmountUtils.floorBai方法处理。
     * @throws IndexOutOfBoundsException 如果错误消息格式不正确（不包含冒号），将抛出此异常。
     */
    private Integer parseAvailableLimit(String errMsg){
        List<String> errorListMsg = Arrays.asList(errMsg.split(":"));
        if (errorListMsg.size() < 2) {
            throw new IndexOutOfBoundsException("Error message format is incorrect.");
        }
        return LendAmountUtils.floorBai(Integer.parseInt(errorListMsg.get(errorListMsg.size() - 1)));
    }


    /**
     * 获取错误码对客信息
     *
     * @param errorCodeMessage 错误码信息的映射，键为错误码字符串，值为MatchErrorCodeMsgInfo对象。
     * @return 返回匹配到的错误码信息对象，如果没有匹配到任何信息，则返回一个空的MatchErrorCodeMsgInfo实例。
     */
    private MatchErrorCodeMsgInfo getErrorCodeMsgInfo(Map<String, MatchErrorCodeMsgInfo> errorCodeMessage) {
        return null != errorCodeMessage.get(LEND_LESS_AVAILABLE_CODE) ? errorCodeMessage.get(LEND_LESS_AVAILABLE_CODE) : errorCodeMessage.getOrDefault("default", new MatchErrorCodeMsgInfo());
    }

    /**
     * 构建成功响应对象
     *
     * @param availableLimit 可借额度
     * @return PreLendV2Resp 预借呗V2的响应对象，包含借呗下一步操作提示、可借最大额度和是否超过二次路由标志
     */
    private PreLendV2Resp buildPreLendV2Resp(Integer availableLimit) {
        return PreLendV2Resp.builder()
                .lendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_AUTO_RETRY_TRIAL_SCHEME)
                .availableMaxLend(availableLimit)
                .amountOverSecondReRouteFlag(true)
                .build();
    }

    /**
     * 构建异常响应对象
     * 该方法用于根据给定的错误代码信息，构建并返回一个预借阅V2版本的错误响应对象。
     *
     * @param errorCodeMessage 包含错误代码及其对应消息信息的映射。键为错误代码字符串，值为错误代码消息信息对象。
     * @return 返回构建好的PreLendV2Resp错误响应对象。该对象包含了下一步操作提示以及错误警报信息。
     */
    private PreLendV2Resp createErrorResp(Map<String, MatchErrorCodeMsgInfo> errorCodeMessage) {
        return PreLendV2Resp.builder()
                .lendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_BLOCK_ALERT_TOOLTIP)
                .blockAlertInfo(getErrorCodeMsgInfo(errorCodeMessage).getAlertInfo())
                .build();
    }

    /**
     * 资方是否需要代理域名
     *
     * @param preLendV2Req   借款提交请求
     * @param lendSubmitResp 借款提交返回
     */
    public void needZoneProxy(PreLendV2Req preLendV2Req, LendSubmitResponse lendSubmitResp, PreLendV2Resp resp) {
        Integer dataCollectSwitch = switchContext.getSwitch(SwitchConstant.LEND_ZONE_PROXY_SWITCH, Integer.class, SwitchConstant.OFF);
        if (dataCollectSwitch == 0) {
            return;
        }
        // 是否是随机网络加速代理的资方（不走网络加速代理后续流程，但是要落表）
        List<IpAssetBo> proxyRandomBankList = lendUpgradeConfigs.getProxyRandomBankEndList();
        String assetBank = lendV2CacheService.getAssetBank(preLendV2Req.getLoanLifeToken());
        IpAssetBo ipAssetBo = proxyRandomBankList.stream().filter(x -> x.getAssetBank().equals(assetBank)).findFirst().orElse(null);
        if (null != ipAssetBo){
            lendV2CacheService.cacheZoneProxyTagV2(preLendV2Req.getUid(), ipAssetBo.getProxyCode());
            return;
        }

        if (lendSubmitResp.getNetworkProxy() == null) {
            return;
        }

        if (lendSubmitResp.getNetworkProxy().getEnabled() == null) {
            return;
        }

        //资方不需要代理
        if (Boolean.FALSE.equals(lendSubmitResp.getNetworkProxy().getEnabled())) {
            return;
        }

        String zoneProxyTag = lendSubmitResp.getNetworkProxy().getProxyCode();
        String ipProxyAddress = fetchProxyAddress(zoneProxyTag);

        if (StringUtils.isEmpty(ipProxyAddress)) {
            return;
        }

        resp.setAssetBankProxyTag(ipProxyAddress);
        //做缓存标记
        lendV2CacheService.cacheZoneProxyTag(preLendV2Req.getUid(), zoneProxyTag);
    }

    /**
     * 根据商务返回的地域标志，获取代理域名, 还呗和小店邦代理域名不同，默认给还呗的代理域名
     *
     * @param zoneProxyTag 商务地域标识
     * @return 代理域名
     */
    public String fetchProxyAddress(String zoneProxyTag) {
        String requestChannel = ParameterThreadLocal.getRequestChannel();
        Map<String,Map<String, String>> ipv6ProxyAddressTheEnd = configs.getIpv6ProxyAddressTheEnd();
        Map<String, String> ipv6ProxyMap = ipv6ProxyAddressTheEnd.get(requestChannel);
        //默认还呗
        if (MapUtils.isEmpty(ipv6ProxyMap)){
            return ipv6ProxyAddressTheEnd.get("hb").get(zoneProxyTag);
        }
        return ipv6ProxyMap.get(zoneProxyTag);
    }

    /**
     * 发送成功借款确认信息到sls
     **/
    public void sendLogMonitorSuccess() {
        sendLogMonitor(JudgeEnum.YES.name(), null);
    }

    /**
     * 发送埋点日志到sls->hive
     *
     * @param result 借款确认结果（失败or成功）
     * @param reason 失败原因
     */
    private void sendLogMonitor(String result, String reason) {
        BusinessSupplementRecord metrics = businessSupplementRecordService.queryRecord();
        metrics.setNeedExecuteSubmitLoan(result);
        if (StringUtils.isNotBlank(reason)) {
            metrics.setExceptionSceneReason(reason);
        }
        businessSupplementRecordService.sendMetricsLogger(metrics);
    }

    /**
     * 发送异常借款确认信息到sls
     *
     * @param reason        失败原因
     * @param tips          描述
     * @param loanLifeToken loanLifeToken
     */
    public void sendLogMonitorException(String reason, String tips, String loanLifeToken,String reasonCode) {
        sendLogMonitor(JudgeEnum.NO.name(), reason);
        recordService.lendSubmitInterceptRecord(tips, loanLifeToken, true,reasonCode);
    }

    /**
     * 为下一步是否发送动码准备参数
     *
     * @param preLendV2Req   客户端请求
     * @param lendSubmitResp le返回
     * @return TransactionCode
     */
    public PreLendV2Resp.TransactionCode buildTransactionCodeParams(PreLendV2Req preLendV2Req, LendSubmitResponse lendSubmitResp) {
        String cardMobile = getCardMobile(preLendV2Req.getRepayCardId());
        return PreLendV2Resp.TransactionCode.builder()
                .mobile(cardMobile)
                .scene(VCodeSceneCode.LEND.name())
                .assetIds(lendSubmitResp.getAssetProductId())
                .banks(lendSubmitResp.getAssetBank())
                .build();
    }


    /**
     * 根据 CardId 获取卡中记录的手机号
     *
     * @param cardId 卡ID
     * @return mobile 卡中记录的手机号
     */
    private String getCardMobile(String cardId) {
        if (StringUtils.isBlank(cardId)) {
            return null;
        }
        CardBo card = cardDelegator.getCardsByCardId(cardId);

        if (card == null) {
            throw new CjjClientException(ErrorResponseConstants.CAN_NOT_FIND_CARD_CODE, ErrorResponseConstants.CAN_NOT_FIND_CARD_MSG);
        }
        return card.getMobile();
    }

    /**
     * 缓存同程资方需要的参数：期数+借款金额
     *
     * @param preLendV2Req 客户端请求
     */
    public void cacheTongchengParams(PreLendV2Req preLendV2Req) {
        //在发送动码前缓存一下期数和金额，同程资方需要在发动码时带入这俩参数
        lendV2CacheService.cacheStage(preLendV2Req.getLoanLifeToken(), preLendV2Req.getStage());
        lendV2CacheService.cacheLendAmount(preLendV2Req.getLoanLifeToken(), preLendV2Req.getLendAmount());
    }

    /**
     * 生成反欺诈token
     *
     * @param req  客户端请求
     * @param resp 客户端返回值
     */
    public void generateTradeSafeToken(PreLendV2Req req, PreLendV2Resp resp) {
        if (1 == configs.getAntiFraudTradeSafeSwitchConfig()) {
            log.info("反欺诈生成tradeSafeToken: uid-{},配置-{}", req.getUid(), configs.getAntiFraudTradeSafeSwitchConfig());
            resp.setTradeSafeToken(UUID.randomUUID().toString());
        }
    }
}
