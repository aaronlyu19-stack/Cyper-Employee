package cn.caijiajia.lendengine.lendapply;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.VcodeSceneCode;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.output.LendApplyCommitOutput;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceConvertUtils;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceHandler;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.LendApplyBizFlowRouteService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.bo.LendInput;
import cn.caijiajia.lendengine.service.lend.bo.LendResult;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.LeBizTypeTagUtils;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService.FEE_PACKAGE_PRODUCT_CLASS;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class LendApplyProxyCommitService {

    @Autowired
    private ILendApplyCommitService lendApplyCommitService;

    @Autowired
    private LendApplyEntranceHandler lendApplyEntranceHandler;

    @Autowired
    private LendApplyBizFlowRouteService lendApplyBizFlowRouteService;

    @Autowired
    private Configs configs;

    public LendApplyCommitInput buildLendApplyCommitInput(LendInput lendInput) {
        checkLendInput(lendInput);
        LendApplyCommitInput input = LendApplyEntranceConvertUtils.convert(lendInput);

        assembleRequestParameter(input);
        input.setBfLendApplyFlowEntranceEnum(lendApplyBizFlowRouteService.select(input.getBizType(), input.getBank()));
        input.setProductCd(BizTypeToProductCdConverter.calcProductCd(input.getProductCd(), input.getBizType(), lendInput.getProduct(), lendInput.getBizTypeTag(), input.getLendSource(), input.getBfLendApplyFlowEntranceEnum()));
        input.setLendType(TradeUtils.nvl(input.getLendType(), LendTypeCode.LOAN));
        checkForVerifyVcode(lendInput);

        // 执行出现异常时，方便切换到老流程
        lendApplyEntranceHandler.arrangeLendApplyCommitInput(input);
        return input;
    }

    private void assembleRequestParameter(LendApplyCommitInput input) {
        input.fetchParam().setOsType(ParameterThreadLocal.getOs());
    }

    private void checkForVerifyVcode(LendInput lendInput) {
        if (lendInput.isSkipVcode()) {
            return;
        }
        if (StringUtils.isBlank(lendInput.getVcodeSeqNo())) {
            return;
        }
        throw ExceptionUtils.newClientException(ErrorRspCode.VERIFY_VCODE_NOT_SUPPORTED);
    }

    public LendResult commit(LendApplyCommitInput lendApplyCommitInput) {
        LendApplyCommitOutput output = lendApplyCommitService.commit(lendApplyCommitInput);
        LendApplyEntranceConvertUtils.normalizeLendApplyCommitOutput(output);
        return LendApplyEntranceConvertUtils.convert(lendApplyCommitInput, output);
    }

    private void checkLendInput(LendInput lendInput) {
        if (lendInput.getOrderType() != null && !StringUtils.equals(OrderTypeEnum.NORMAL.name(), lendInput.getOrderType())) {
            LELog.warn(log, null, () -> LogPayLoad.of(String.format(ErrorRspCode.LEND_ENTRANCE_PARAM_NOT_SUPPORT.getMsg(), "orderType"), lendInput.getOrderType()));
            throw ExceptionUtils.newClientException(ErrorRspCode.LEND_ENTRANCE_PARAM_NOT_SUPPORT, "orderType");
        }
        if (lendInput.getBizType() == BizTypeCode.CREDIT_TRANSACTION || lendInput.getBizType() == BizTypeCode.ENJOY_PAY) {
            throw ExceptionUtils.newClientException(ErrorRspCode.LEND_ENTRANCE_PARAM_NOT_SUPPORT, lendInput.getBizType());
        }
    }

    public LendInput buildLendConfirmInput(LendConfirmReq req) {
        LendInput input = LendInput.builder()
                .bizSerial(req.getBizSerial())
                .lendCardId(req.getLendCardId())
                .assetBank(req.getAssetBank())
                .assetProductId(req.getAssetProductId())
                .couponId(req.getCouponId())
                .lendAmount(req.getLendAmount())
                .stage(req.getStage())
                .lendType(EnumUtils.getIfPresent(LendTypeCode.class, req.getLendType()).orElse(null))
                .vcode(req.getVcode())
                .vcodeSeqNo(req.getVcodeSeqNo())
                .skipVcode(req.getSkipVcode() == null ? (req.getVcodeScene() != null && !VcodeSceneCode.isNone(req.getVcodeScene())) : req.getSkipVcode())
                .uid(req.getUid())
                .productCd(req.getProductCd())
                .bizType(BizTypeCode.valueOf(req.getBizType()))
                .bizTypeTag(req.getBizTypeTag())
                .lendSource(LendSourceService.forName(LEGraySwitchUtil.convertLendSource(req.getLendSource(), req.getUid(), configs.getFunGraySwitchNew())))
                .lendPurpose(req.getLendPurpose())
                .lendAccountType(req.getLendAccountType())
                .extField(req.getExtField())
                .repayCardId(req.getRepayCardId())
                .orderType(req.getOrderType())
                .newRouteFlag(req.isNewRouteFlag())
                // version 3
                .routeVersion(LendRouteV3Utils.getRouteVersion(req))
                .merchantNo(req.getMerchantNo())
                .product(req.getProduct())
                .cycleInterval(req.getCycleInterval())
                .cycleType(req.getCycleType())
                .fundLendMode(req.getFundLendMode())
                .supportEquity(req.getSupportEquity())
                .canUseEquity(req.getCanUseEquity())
                .hasUsedEquity(req.getHasUsedEquity())
                .equityToken(req.getEquityToken())
                .equityProductCd(req.getEquityProductCd())
                .exposeEquityProductClass(req.getExposeEquityProductClass())
                .sceneType(req.getSceneType())
                .lendLocationLabel(req.getLendLocationLabel())
                .loanFundMode(req.getLoanFundMode())
                // REQ-34839 息费明细改造：透传支持路由的资金列表，供放款轮询白名单过滤
                .routableFundList(req.getRoutableFundList())
                .build();
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.APR_NEW_PRODUCT_SWITCH, input.getUid(), configs.getFunGraySwitchNew())) {
            input.setProduct(req.getProduct());
        }
        if (BooleanUtils.isTrue(req.getCanUseEquity()) && StringUtils.isBlank(req.getExposeEquityProductClass())) {
            // 兼容原接口不传曝光的权益类型场景，默认息费包（即原来权益，价值会员）
            input.setExposeEquityProductClass(FEE_PACKAGE_PRODUCT_CLASS);
        }
        input.setBizTypeTag(LeBizTypeTagUtils.fixBizTypeTag(input.getBizTypeTag()));
        return input;
    }


}
