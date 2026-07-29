package cn.caijiajia.channelcore.service.common.equity;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.service.bo.contract.ContractVo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialReq;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.equity.EquityStatusEnum;
import cn.caijiajia.channelcoreapi.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcoreapi.domain.contract.ContractListQueryBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityLendTrialBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityOrderInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityUserUrlInfoBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialApplyBO;
import cn.caijiajia.channelcoreapi.repository.po.LendTrialRecord;
import cn.caijiajia.channelcoreapi.service.equity.EquityService;
import cn.caijiajia.channelcoreapi.service.lend.LendTrialRecordService;
import cn.caijiajia.channelcoreapi.service.lend.LendTrialService;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 权益相关代理类
 *
 * @author liuchenglong
 * @date 2025-02-18 17:34
 */
@Slf4j
@Service
public class EquityServiceProxy {

    @Autowired
    private EquityService equityService;

    @Autowired
    private LendTrialService lendTrialService;

    @Autowired
    private LendTrialRecordService lendTrialRecordService;

    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Resource
    private ConfigsUtil configsUtil;

    /**
     * 获取权益信息
     *
     * @param channel                  channel
     * @param uid                      uid
     * @param channelSupportEquityLend 是否支持权益
     * @param lendConfig       借款配置
     * @return 权益信息
     */
    public Indicator canUseEquityLend(String channel, String uid, Indicator channelSupportEquityLend, cn.caijiajia.channelcoreapi.config.LendConfig lendConfig) {
        // 白名单配置
        Indicator inEquityWhiteList = configsUtil.inEquityWhiteList(uid);
        if (channelSupportEquityLend == Indicator.Y && Indicator.isTrue(inEquityWhiteList)) {
            log.info("用户{}在渠道{}下使用权益, 白名单通过", uid, channel);
            return Indicator.Y;
        }
        if (channelSupportEquityLend == null || lendConfig == null) {
            return Indicator.N;
        }
        cn.caijiajia.channelcoreapi.constants.Indicator judgeEquityPermitByGrayConfig = equityService.judgeEquityPermitByGrayConfig(cn.caijiajia.channelcoreapi.constants.Indicator.getByName(channelSupportEquityLend.name()), lendConfig, uid);
        Indicator equityPermitFlag = Indicator.getByName(judgeEquityPermitByGrayConfig.name());
        if (!Indicator.isTrue(equityPermitFlag)) {
            return Indicator.N;
        }
        // 判断N天内是否有权益放款失败
        return checkOutEquityCoolTime(channel, uid, lendConfig);

    }

    private Indicator checkOutEquityCoolTime(String channel, String uid, LendConfig lendConfig) {
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryEquityLendOrdersByChannelAndUid(channel, uid, LendOrderExtStatusEnum.FAIL.name());
        Integer equityCoolTime = lendConfig.getEquityCoolTime();
        if (lendOrderExt != null && equityCoolTime > 0) {
            long l = lendOrderExt.getUpdatedAt().getTime() + equityCoolTime * 24 * 60 * 60 * 1000L;
            if (System.currentTimeMillis() < l) {
                log.info("用户{}在渠道{}下存在权益放款失败记录,  coolingTime:{}", uid, channel, equityCoolTime);
                return Indicator.N;
            }
        }
        return Indicator.Y;
    }

    /**
     * 获取权益信息
     *
     * @param lendTrialReq   试算请求
     * @param lendConfig     借款配置
     * @param lendRouteOutBo 路由信息
     * @return 权益信息
     */
    public EquityLendTrialBO getEquityLendTrialBO(LendTrialReq lendTrialReq, cn.caijiajia.channelcoreapi.config.LendConfig lendConfig, LendRouteOutBo lendRouteOutBo) {
        LendTrialApplyBO lendTrialApplyBO = getLendTrialApplyBO(lendTrialReq);
        return lendTrialService.getEquityLendTrialInfo(lendTrialApplyBO, lendConfig, lendRouteOutBo.getAssetBank(), lendRouteOutBo.getAssetProductId(), cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum.valueOf(lendTrialReq.getPrePayType()));
    }


    /**
     * 查询权益订单信息
     *
     * @param lendOrderExt 订单
     * @param lendOrder 订单
     * @return 权益订单信息
     */
    public EquityOrderInfoVO queryEquityOrderInfo(LendOrderExt lendOrderExt, LendOrder lendOrder) {
        if (lendOrderExt == null || lendOrderExt.getChannelEquityOrderNo() == null) {
            return null;
        }
        if (StringUtils.isBlank(lendOrderExt.getEquityOrderNo())) {
            EquityOrderInfoVO equityOrderInfoVO = new EquityOrderInfoVO();
            equityOrderInfoVO.setEquityOrderNo(lendOrderExt.getChannelEquityOrderNo());
            equityOrderInfoVO.setChannelEquityOrderNo(lendOrderExt.getChannelEquityOrderNo());
            String loanStatus = Optional.ofNullable(lendOrder).map(LendOrder::getLoanStatus).orElse(null);
            if (StringUtils.equals(loanStatus, LendOrderStatusEnum.SUBMIT_FAIL.name()) || StringUtils.equals(loanStatus, LendOrderStatusEnum.LEND_FAIL.name())) {
                equityOrderInfoVO.setEquityStatus(EquityStatusEnum.CLOSED.name());
            } else {
                equityOrderInfoVO.setEquityStatus(EquityStatusEnum.INIT.name());
            }
            return equityOrderInfoVO;
        }
        EquityOrderInfoBO equityOrderInfo = equityService.getEquityOrderInfo(lendOrderExt.getEquityOrderNo());
        if (equityOrderInfo != null) {
            equityOrderInfo.setEquityOrderNo(lendOrderExt.getEquityOrderNo());
            equityOrderInfo.setChannelEquityOrderNo(lendOrderExt.getChannelEquityOrderNo());
            equityOrderInfo.setLoanDate(lendOrder.getLentTime());
            EquityStatusEnum statusEnum = equityOrderInfo.getEquityStatus();
            // 查询行权url
            if (statusEnum == EquityStatusEnum.OPEN) {
                EquityUserUrlInfoBO equityUserUrlInfoBO = new EquityUserUrlInfoBO()
                        .setEquityOrderNo(lendOrderExt.getEquityOrderNo())
                        .setEquityCode(lendOrderExt.getEquityCode())
                        .setChannel(lendOrderExt.getChannel());
                equityService.enhanceEquityUseUrl(equityUserUrlInfoBO);
                equityOrderInfo.setEquityUserUrl(equityUserUrlInfoBO.getEquityUserUrl());
            }
        }
        return JSON.parseObject(JSON.toJSONString(equityOrderInfo), EquityOrderInfoVO.class);
    }

    /**
     * 获取权益信息
     *
     * @param channel 渠道名
     * @param uid     用户id
     * @param amount  金额
     * @return 权益信息
     */
    public EquityInfoBO getEquityInfo(String channel, String uid, Integer amount) {
        return equityService.getEquityInfoBO(channel, uid, amount);
    }

    /**
     * 获取行权url
     *
     * @param lendOrderExt 获取行权url
     * @return 行权url
     */
    public EquityUserUrlInfoBO getEquityUserUrlInfoBO(LendOrderExt lendOrderExt) {
        EquityUserUrlInfoBO equityUserUrlInfoBO = new EquityUserUrlInfoBO();
        equityUserUrlInfoBO.setEquityOrderNo(lendOrderExt.getEquityOrderNo());
        equityUserUrlInfoBO.setEquityCode(lendOrderExt.getEquityCode());
        equityUserUrlInfoBO.setChannel(lendOrderExt.getChannel());
        equityService.enhanceEquityUseUrl(equityUserUrlInfoBO);
        return equityUserUrlInfoBO;

    }

    private LendTrialApplyBO getLendTrialApplyBO(LendTrialReq lendTrialReq) {
        LendTrialApplyBO lendTrialApplyBO = new LendTrialApplyBO();
        lendTrialApplyBO.setChannel(lendTrialReq.getChannel());
        lendTrialApplyBO.setCuid(lendTrialReq.getCuid());
        lendTrialApplyBO.setUid(lendTrialReq.getUid());
        lendTrialApplyBO.setChannelLendTrialSerial(lendTrialReq.getSerial());
        lendTrialApplyBO.setAmount(lendTrialReq.getAmount());
        lendTrialApplyBO.setStage(lendTrialReq.getStage());
        lendTrialApplyBO.setCouponId(lendTrialReq.getCouponId());
        lendTrialApplyBO.setChannelSupportEquityLend(cn.caijiajia.channelcoreapi.constants.Indicator.Y);
        lendTrialApplyBO.setUseEquityLend(cn.caijiajia.channelcoreapi.constants.Indicator.Y);
        return lendTrialApplyBO;
    }

    /**
     * 获取权益合同列表
     * @param channel 渠道
     * @param amount 金额
     * @param uid 用户id
     * @param trailSerial 借款试算流水号
     * @return 合同列表
     */
    public List<ContractVo> getEquityContractList(String channel, Integer amount, String uid, String trailSerial) {
        ContractListQueryBO contractListQueryBO = new ContractListQueryBO()
                .setChannel(channel)
                .setAmount(amount)
                .setUid(uid);
        if (contractListQueryBO.getAmount() == null && StrUtil.isNotBlank(trailSerial)) {
            LendTrialRecord lendtrialRecord = lendTrialRecordService.findRecordByTrialSerial(trailSerial, channel);
            contractListQueryBO.setAmount(Optional.ofNullable(lendtrialRecord)
                                         .map(LendTrialRecord::getLendAmount)
                                         .orElse(null));
        }
        List<ContractInfoBO> equityContractList = equityService.getEquityContractList(contractListQueryBO);
        if(equityContractList != null) {
            return equityContractList.stream().map(this::convertContractInfoVo).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private ContractVo convertContractInfoVo(ContractInfoBO contractInfoBO) {
        ContractVo contractVo = new ContractVo();
        contractVo.setContractName(contractInfoBO.getTitle());
        contractVo.setContractUrl(contractInfoBO.getUrl());
        contractVo.setTemplateCode(contractInfoBO.getContractTemplateCode());
        contractVo.setForcePopup(cn.caijiajia.channelcoreapi.constants.Indicator.isTrue(contractInfoBO.getForcePopup()) ? 1 : 0 );
        contractVo.setEquityIndicator(Indicator.Y);
        return contractVo;
    }
}
