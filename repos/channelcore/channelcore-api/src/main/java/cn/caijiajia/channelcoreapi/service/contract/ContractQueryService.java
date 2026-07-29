package cn.caijiajia.channelcoreapi.service.contract;

import cn.caijiajia.channelcoreapi.config.ContractConfig;
import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.contract.ContractPageScene;
import cn.caijiajia.channelcoreapi.constants.contract.ContractScene;
import cn.caijiajia.channelcoreapi.domain.contract.*;
import cn.caijiajia.channelcoreapi.domain.contract.StaticContractCatalogBO.StaticContractTemplateInfo;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.service.equity.EquityService;
import cn.caijiajia.channelcoreapi.service.fund.FundConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.user.UserLabelService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 协议服务处理类
 *
 * @author 黄士民
 * @date 2025/2/28 16:21
 */
@Slf4j
@Setter
@Service("apiContractQueryService")
public class ContractQueryService {

    /**
     * 担保模式
     */
    private static final List<String> GUARANTEE_MODELS = Lists.newArrayList("INDEPENDENT", "UNION");
    /**
     * API前缀
     */
    private static final String API_PREFIX = "API_";
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private UserService userService;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private UserLabelService userLabelService;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private CreditQueryService creditQueryService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private ContractUrlService contractUrlService;

    @Autowired
    private EquityService equityService;

    /**
     * 获取协议页面地址
     *
     * @param contractPageUrlBO 页面请求参数
     * @return 页面地址
     */
    public String getContractPageUrl(ContractPageUrlBO contractPageUrlBO) {
        final String channel = contractPageUrlBO.getChannel();
        // 获取uid
        Optional<String> uid = userService.getUid(channel, contractPageUrlBO.getCuid(), contractPageUrlBO.getChannelCreditSerial());
        uid.ifPresent(contractPageUrlBO::setUid);
        // 获取业务类型，轻重资产
        ApiBusinessTypeEnum businessType = userLabelService.getUserLabel(contractPageUrlBO.getUid(), channel);
        contractPageUrlBO.setBusinessType(businessType);
        // 不是贷前，需要查询订单信息
        ContractPageScene contractPage = contractPageUrlBO.getContractPage();
        if (!contractPage.isPreLoan()) {
            LendRecord lendRecord = lendRecordService.queryByChannelLoanIdAndChannel(contractPageUrlBO.getChannelLoanId(), channel);
            contractPageUrlBO.setUid(lendRecord.getUid());
            contractPageUrlBO.setOrderNo(lendRecord.getOrderNo());
        }
        return contractUrlService.buildContractPageUrl(channel, contractPageUrlBO.getUid(), contractPageUrlBO.getOrderNo(), contractPageUrlBO.getBusinessType(), contractPage);
    }

    /**
     * 获取协议列表
     * 包含轻重资产
     * 重资产包含贷前\贷后
     *
     * @param contractListQueryBO 请求参数
     * @return 协议列表
     */
    public List<ContractInfoBO> queryContractList(ContractListQueryBO contractListQueryBO) {
        String channel = contractListQueryBO.getChannel();
        final String uid = contractListQueryBO.getUid();
        // 获取uid
        if (StringUtils.isBlank(uid)) {
            Optional<String> uidOptional = userService.getUid(channel, contractListQueryBO.getCuid(), contractListQueryBO.getChannelCreditSerial());
            uidOptional.ifPresent(contractListQueryBO::setUid);
        }
        // 获取业务类型
        ApiBusinessTypeEnum businessType = contractListQueryBO.getBusinessType();
        if (ObjectUtils.isEmpty(businessType)) {
            businessType = userLabelService.getUserLabel(contractListQueryBO.getUid(), channel);
            contractListQueryBO.setBusinessType(businessType);
        }
        // 获取协议场景
        ContractPageScene contractScene = contractListQueryBO.getContractScene();
        // 获取协议配置
        ContractConfig contractConfig = channelConfigService.getContractConfig(channel);
        // 如果是轻资产则调用资金获取协议列表
        if (ApiBusinessTypeEnum.API_LIGHT.equals(businessType)) {
            // todo 轻资产逻辑
            return Lists.newArrayList();
        } else {
            if (ContractPageScene.REPAY.equals(contractScene)) {
                // 重资产贷后协议查询场景
                return this.postLoanContractList(contractListQueryBO, contractConfig);
            } else if (ContractPageScene.EQUITY.equals(contractScene)) {
                return equityService.getEquityContractList(contractListQueryBO);
            }
            // 重资产贷前协议逻辑
            return this.preLoanContractList(contractListQueryBO, contractConfig);
        }
    }

    /**
     * 贷前协议列表
     *
     * @param contractListQueryBO 业务对象
     * @param contractConfig      协议配置
     * @return List<ContractInfoBO>
     */
    public List<ContractInfoBO> preLoanContractList(ContractListQueryBO contractListQueryBO, ContractConfig contractConfig) {
        // 查询协议静态模版列表
        contractListQueryBO.setGuaranteeModels(GUARANTEE_MODELS);
        contractListQueryBO.setBanks(fundConfigService.getChannelAssetBank().get(API_PREFIX + contractListQueryBO.getChannel()));
        contractListQueryBO.setBankNames(fundConfigService.getChannelAssetBankName().get(API_PREFIX + contractListQueryBO.getChannel()));
        contractListQueryBO.setAssetIds(fundConfigService.getChannelAssetId().get(API_PREFIX + contractListQueryBO.getChannel()));
        StaticContractCatalogBO staticContractCatalogBO = delegatorFactory.getContractDelegator().showStaticCatalogsV4(contractListQueryBO);
        if (CollectionUtils.isEmpty(staticContractCatalogBO.getTemplateList())) {
            return Lists.newArrayList();
        }
        // 协议相关配置-合并\强弹\勾选处理
        Map<String, ContractMergeBO> contractMergeMap = this.getContractMergeConfig(contractListQueryBO.getContractScene(), contractConfig);
        Map<String, List<ContractMergeBO>> contractMergeMapGroup = contractMergeMap.values().stream().collect(Collectors.groupingBy(ContractMergeBO::getTemplateCode, Collectors.toList()));
        Map<String, ContractForcePopupBO> contractForcePopupMap = ObjectUtils.defaultIfNull(contractConfig.getContractForcePopupMap(), Maps.newHashMap());
        Map<String, ContractDefaultSelectBO> contractSelectMap = ObjectUtils.defaultIfNull(contractConfig.getContractSelectMap(), Maps.newHashMap());
        List<ContractInfoBO> result = new ArrayList<>();
        // 按协议code分组-如果是合并配置，则按照配置模版code进行分组
        final Map<String, List<StaticContractTemplateInfo>> staticContractTemplateMap = staticContractCatalogBO.getTemplateList().stream()
                .collect(Collectors.groupingBy(it -> contractMergeMap.containsKey(it.getTemplateCode()) ? contractMergeMap.get(it.getTemplateCode()).getTemplateCode() : it.getTemplateCode(), Collectors.toList()));
        for (Map.Entry<String, List<StaticContractTemplateInfo>> entry : staticContractTemplateMap.entrySet()) {
            ContractInfoBO contractInfo = new ContractInfoBO();
            // 设置标题
            String title = contractMergeMapGroup.containsKey(entry.getKey()) ? contractMergeMapGroup.get(entry.getKey()).get(0).getTitle() : entry.getValue().get(0).getTemplateName();
            contractInfo.setTitle(title);
            // 协议code
            contractInfo.setContractTemplateCode(entry.getKey());
            // 合并后协议模版id
            String contractCodeId = entry.getValue().stream().map(StaticContractTemplateInfo::getTemplateId).map(String::valueOf).collect(Collectors.joining(","));
            contractInfo.setUrl(contractUrlService.buildContractPreviewUrl(contractListQueryBO.getChannel(), contractListQueryBO.getUid(), contractCodeId));
            // 强弹配置-任一强弹则强弹
            entry.getValue().stream()
                    .filter(it -> contractForcePopupMap.containsKey(it.getTemplateCode()) && Indicator.isTrue(contractForcePopupMap.get(it.getTemplateCode()).getForcePopup()))
                    .findFirst().ifPresent(it -> {
                        final ContractForcePopupBO contractForcePopupBO = contractForcePopupMap.get(it.getTemplateCode());
                        contractInfo.setForcePopup(contractForcePopupBO.getForcePopup());
                        contractInfo.setPopupTime(contractForcePopupBO.getPopupTime());
                    });
            // 勾选配置-任一勾选则勾选
            entry.getValue().stream()
                    .filter(it -> contractSelectMap.containsKey(it.getTemplateCode()) && Indicator.isTrue(contractSelectMap.get(it.getTemplateCode()).getDefaultSelect()))
                    .findFirst().ifPresent(it -> {
                        final ContractDefaultSelectBO contractDefaultSelectBO = contractSelectMap.get(it.getTemplateCode());
                        contractInfo.setDefaultSelect(contractDefaultSelectBO.getDefaultSelect());
                        contractInfo.setShowSelect(contractDefaultSelectBO.getShowSelect());
                    });
            result.add(contractInfo);
        }
        return result;
    }

    /**
     * 根据协议场景获取协议合并配置
     *
     * @param contractScene  协议场景
     * @param contractConfig 协议配置
     * @return 协议合并配置
     */
    private Map<String, ContractMergeBO> getContractMergeConfig(ContractPageScene contractScene, ContractConfig contractConfig) {
        switch (contractScene) {
            case CREDIT_APPLY:
                return ObjectUtils.defaultIfNull(contractConfig.getCreditContractMergeMap(), Maps.newHashMap());
            case BIND_CARD:
                return ObjectUtils.defaultIfNull(contractConfig.getCardContractMergeMap(), Maps.newHashMap());
            case LEND:
                return ObjectUtils.defaultIfNull(contractConfig.getLendContractMergeMap(), Maps.newHashMap());
            default:
                return Maps.newHashMap();
        }
    }

    /**
     * 贷后协议列表
     *
     * @param contractListQueryBO 业务对象
     * @param contractConfig 协议配置
     * @return List<ContractInfoBO>
     */
    public List<ContractInfoBO> postLoanContractList(ContractListQueryBO contractListQueryBO, ContractConfig contractConfig) {
        String channelLoanId = contractListQueryBO.getChannelLoanId();
        final String channel = contractListQueryBO.getChannel();
        // 校验订单号
        ValidateUtil.checkArgument(StringUtils.isNotBlank(contractListQueryBO.getChannelLoanId()), ResponseEnum.PARAM_ERROR, "订单号不能为空");
        // 校验订单记录
        LendRecord lendRecordBO = lendRecordService.queryByChannelLoanIdAndChannel(channelLoanId, channel);
        ValidateUtil.checkArgument(lendRecordBO != null, ResponseEnum.REPAY_PLAN_NOT_EXIST);
        contractListQueryBO.setUid(lendRecordBO.getUid());
        final CreditApplyRecord acceptApplyRecord = creditQueryService.findAcceptApplyRecord(channel, lendRecordBO.getUid());
        ValidateUtil.checkArgument(acceptApplyRecord != null, ResponseEnum.CREDIT_RECORD_EXIST);

        List<ContractInfoBO> contractInfoBOList = new ArrayList<>();

        List<String> sceneCodes = contractListQueryBO.getContractScene().getSceneCodes();
        // 贷后协议获取
        for (String sceneCode : sceneCodes) {
            // 根据uid + 订单号获取协议列表
            List<SnapshotRespBO> snapshotRespBOList = delegatorFactory.getContractDelegator().querySnapShotsByScene(contractListQueryBO.getUid(), sceneCode, channel);
            if (CollectionUtils.isNotEmpty(snapshotRespBOList)) {
                // 读取贷后协议url
                // 组装地址，渠道+ 协议名称 + 协议文件路径
                if (ContractScene.APPLY_STEP.name().equals(sceneCode)) {
                    snapshotRespBOList = snapshotRespBOList.stream().filter(it -> it.getBizSerial().equals(acceptApplyRecord.getLawId())).collect(Collectors.toList());
                }
                if (ContractScene.LOAN_STEP.name().equals(sceneCode)) {
                    snapshotRespBOList = snapshotRespBOList.stream().filter(it -> it.getBizSerial().equals(lendRecordBO.getOrderNo())).collect(Collectors.toList());
                }
                snapshotRespBOList.forEach(snapshotRespBO ->
                        contractInfoBOList.add(new ContractInfoBO()
                                .setTitle(snapshotRespBO.getName())
                                // 样例：https://c.sit.lattebank.com/channelcore/contract/postLoan/content/DXM?p_t=token
                                .setUrl(contractUrlService.buildPostLoanUrl(channel, snapshotRespBO.getBucketName(), snapshotRespBO.getFilePath(), contractListQueryBO.getUid(), contractConfig))
                                .setContractTemplateCode(snapshotRespBO.getTemplateCode())));
            }
        }
        return contractInfoBOList;
    }

}
