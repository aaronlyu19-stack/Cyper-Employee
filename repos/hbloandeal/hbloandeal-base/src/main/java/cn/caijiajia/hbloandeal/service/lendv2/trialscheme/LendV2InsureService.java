package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.CardDelegator;
import cn.caijiajia.hbloandeal.delegator.InsureFeignClient;
import cn.caijiajia.hbloandeal.lend.v2.common.InsureDto;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.insure.common.Resp.InsureQueryResp;
import cn.caijiajia.loanutil.bo.CardBo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * LendV2InsureService - 借款2.0-保险信息；
 *
 * @author: huang_jiangling
 * @date: 2019/11/14
 **/
@Slf4j
@Service
public class LendV2InsureService {

    private static final String TYING_TC_CODE = "TYING";

    private static final String INSURE_TC_CODE = "INSURE";

    @Autowired
    private InsureFeignClient insureDelegator;

    @Autowired
    private Configs configs;

    @Autowired
    private CardDelegator cardDelegator;


    /**
     * 请求保险信息；
     *
     * @param uid        用户id；
     * @param lendAmount 借款金额；
     * @param stage      期数；
     * @param assetBank  资方；
     * @return 返回保险信息；
     */
    public InsureQueryResp requestInsureQueryResp(String uid, Integer lendAmount, Integer stage, String assetBank) {
        try {
            return insureDelegator.queryInsureChannels(uid,
                    Optional.ofNullable(lendAmount).map(Object::toString).orElse(null),
                    Optional.ofNullable(stage).map(Object::toString).orElse(null),
                    assetBank, null);
        } catch (Exception e) {
            log.warn("借款时获取保险信息异常，uid:{},lendAmount:{},stage:{},assetBank:{},e:{}", uid, lendAmount, stage, assetBank, e);
        }
        return null;
    }


    /**
     * 获取保险信息；
     * 从保险信息的channelList中过滤出TYING_TC_CODE数据，返回给客户端；
     *
     * @param insureQueryResp 保险信息；
     * @param bizType         业务类型；
     * @param assetBank       资方；
     * @param lendAmount      金额；
     * @param stage           分期；
     * @param lendCardId      借款卡；
     * @param repayCardId     还款卡；
     * @return 返回保险信息；
     */
    public InsureDto obtainInsureInfo(InsureQueryResp insureQueryResp, String bizType, String assetBank, Integer lendAmount, Integer stage, String lendCardId, String repayCardId) {

        // 不存在channelList，返回null；
        List<InsureQueryResp.InsureChannel> insureChannels = Optional.ofNullable(insureQueryResp).map(InsureQueryResp::getChannelList).orElse(null);
        if (CollectionUtils.isEmpty(insureChannels)) {
            return null;
        }
        // 旧逻辑，不存在businessType，仍用insureCode
        List<InsureQueryResp.InsureChannel> insures  = insureChannels.stream()
                .filter(insureChannel -> StringUtil.isNullOrEmpty(insureChannel.getBusinessType())
                        || INSURE_TC_CODE.equals(insureChannel.getBusinessType()))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(insures)) {
            return null;
        }

        // 拼接保险协议参数；
        for (InsureQueryResp.InsureChannel each : insures) {
            String protocolUrl = each.getProtocolUrl();
            if (StringUtils.isNotBlank(protocolUrl)) {
                String editProtocolUrl = buildInsureProtocolParams(protocolUrl, assetBank, lendAmount, stage, lendCardId, repayCardId);
                each.setProtocolUrl(editProtocolUrl);
            } else {
                log.info("protocolUrl为空，uid:{},InsureChannel：{}", ParameterThreadLocal.getUid(), JSON.toJSONString(each));
            }
        }

        LendV2PageBo lendV2PageBo = Optional.ofNullable(configs.getLendV2PageConfig()).map(e -> e.get(bizType)).orElse(new LendV2PageBo());
        return InsureDto.builder()
                .insureKey(lendV2PageBo.getInsureKey())
                .insureNotice(lendV2PageBo.getInsureNotice())
                .channelList(insures)
                .insureToken(insureQueryResp.getInsureToken())
                .message(insureQueryResp.getMessage())
                .build();
    }

    /**
     * 构造保险协议中的请求参数；
     */
    private String buildInsureProtocolParams(String protocolUrl, String assetBank, Integer lendAmount, Integer stage, String lendCardId, String repayCardId) {
        protocolUrl = StringUtil.addParamsForUrl(protocolUrl, "useStep", "LOAN_STEP");
        protocolUrl = StringUtil.addParamsForUrl(protocolUrl, "otherParams:", assetBank);
        protocolUrl = StringUtil.addParamsForUrl(protocolUrl, "protocolTrigger", "BORROWER_CASUALTY");
        protocolUrl = StringUtil.addParamsForUrl(protocolUrl, "principle", String.valueOf(lendAmount));
        protocolUrl = StringUtil.addParamsForUrl(protocolUrl, "stage", String.valueOf(stage));

        if (StringUtils.isNotBlank(lendCardId)) {
            CardBo lendCard = cardDelegator.getCardsByCardId(lendCardId);
            if (Objects.nonNull(lendCard)) {
                protocolUrl = StringUtil.addParamsForUrl(protocolUrl, "lendCardName", lendCard.getCardName());
                protocolUrl = StringUtil.addParamsForUrl(protocolUrl, "lendCardNo", lendCard.getCardNo());
            }
        }

        if (StringUtils.isNotBlank(repayCardId)) {
            CardBo repayCard = cardDelegator.getCardsByCardId(repayCardId);
            if (Objects.nonNull(repayCard)) {
                protocolUrl = StringUtil.addParamsForUrl(protocolUrl, "repayCardName", repayCard.getCardName());
                protocolUrl = StringUtil.addParamsForUrl(protocolUrl, "repayCardNo", repayCard.getCardNo());
            }
        }

        return protocolUrl;
    }


    /**
     * 获取搭售信息；
     *
     * @param insureQueryResp 保险信息；
     * @return 返回搭售信息；
     */
    public Object obtainTyingInfo(InsureQueryResp insureQueryResp) {

        // 不存在channelList，返回null；
        List<InsureQueryResp.InsureChannel> insureChannels = Optional.ofNullable(insureQueryResp).map(InsureQueryResp::getChannelList).orElse(null);
        if (CollectionUtils.isEmpty(insureChannels)) {
            return null;
        }
        return insureChannels.stream().filter(e -> TYING_TC_CODE.equals(e.getBusinessType())).findFirst().orElse(null);
    }
}
