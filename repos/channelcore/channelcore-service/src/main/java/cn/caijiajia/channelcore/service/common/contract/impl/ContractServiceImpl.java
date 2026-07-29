package cn.caijiajia.channelcore.service.common.contract.impl;


import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.constants.contract.ContractEquityModel;
import cn.caijiajia.channelcore.constants.contract.ContractJointModel;
import cn.caijiajia.channelcoreconfig.common.api.ChannelCoreApiConfigRetriever;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeFieldType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundPartner;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.ContractConfig;
import cn.caijiajia.channelcore.entity.config.ContractMergeConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.SignUrlResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.contract.ContractListReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.contract.ApiWebUserInfoResp;
import cn.caijiajia.channelcore.service.bo.contract.ContractVo;
import cn.caijiajia.channelcore.service.bo.contract.StaticContractContentBO;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.contract.IContractService;
import cn.caijiajia.channelcore.service.common.contract.ISignService;
import cn.caijiajia.channelcore.service.common.cryptography.JWTService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.ContractMergeTypeEnum;
import cn.caijiajia.channelcore.service.consts.ContractTypeEnum;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.StringUtil;
import cn.caijiajia.contract.common.bo.ContractParamBo;
import cn.caijiajia.contract.common.req.preview.ApiContractPreviewReq;
import cn.caijiajia.contract.common.req.show.ShowStaticCatalogReq;
import cn.caijiajia.contract.common.resp.ContractPreviewResp;
import cn.caijiajia.contract.common.resp.ContractTemplateResp;
import cn.caijiajia.contract.common.resp.StaticContractCatalogResp;
import cn.caijiajia.contract.common.resp.StaticContractCatalogV2Resp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.esign.common.resp.SceneTemplateMappingResp;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.fundconfig.common.base.ResponseWrapper;
import cn.caijiajia.fundconfig.common.workshop.vo.resp.FundPartnerRespVO;
import cn.caijiajia.fundconfig.feignclient.FundConfigFeignClient;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * @author xun.wang
 * @description BindCardServiceImpl
 * @date 2020/6/3 4:20 下午
 */
@Slf4j
@Service
public class ContractServiceImpl implements IContractService {
    static final String SHOW_CONTRACT_IMG_URL_PREFIX = "/channelcore/contract/%s/content/%s?userId=%s&orderNo=%s&r_c=%s";
    static final String SHOW_CONTRACT_IMG_URL_PREFIX_V2 = "/channelcore/contract/%s/v2/content?%s";
    static final String SHOW_CONTRACT_IMG_URL_PREFIX_V3 = "/channelcore/contract/%s/v3/content/%s";
    static final String SHOW_CONTRACT_IMG_URL_PREFIX_V4 = "/channelcore/contract/%s/v4/content";

    static final String REG_EXPRESS = "\\$\\{(.*?)\\}";

    static final String PARAM_NAME_PREFIX = "${";
    static final String PARAM_NAME_SUFFIX = "}";

    static final String API_PREFIX = "API_";
    static final List<String> GUARANTEE_MODELS = Lists.newArrayList("INDEPENDENT", "UNION");
    static final String COMMA_SEPARATOR = ",";
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Autowired
    private ContractFeignClient contractFeignClient;
    @Resource
    private IUserService userService;
    @Resource
    private ICardBasicService cardBasicService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private HttpClientServiceTemplate httpClientServiceTemplate;
    @Autowired
    private Configs configs;
    @Autowired
    private ISignService signService;
    @Autowired
    private FundConfigFeignClient fundConfigFeignClient;
    @Autowired
    private JWTService jwtService;
    @Autowired
    private ChannelCoreApiConfigRetriever channelCoreApiConfigRetriever;

    @Autowired
    private EquityServiceProxy equityServiceProxy;

    private static Map<String, List<String>> CHANNEL_ASSET_BANK = Maps.newHashMap();
    private static Map<String, List<String>> CHANNEL_ASSET_ID = Maps.newHashMap();
    private static Date LAST_SYNC_CHANNEL_ASSET_BANK;

    @Override
    public List<ContractVo> getContractList(String channel, ContractListReq listReq) {
        List<ContractVo> contractList = Lists.newArrayList();

        // 协议配置
        ChannelConfig conf = configsUtil.fetchChannelConfigGray(channel);
        CreditConfig creditConfig = conf.getCreditConfig();
        ContractConfig contractConfig = conf.getContractConfig();
        final Map<String, String> contractMap = contractConfig.getContractMap();
        if (contractMap == null || contractMap.isEmpty()) {
            log.error("未找到渠道:{} 下的协议配置", channel);
            return contractList;
        }

        ContractTypeEnum type = ContractTypeEnum.getContractType(listReq.getContractPage());
        if (ContractTypeEnum.REPAY.equals(type)) {
            return this.convertSignList(channel, listReq.getOrderNo());
        } else if (ContractTypeEnum.EQUITY.equals(type)) {
            return getEquityContractList(channel, listReq);
        }

        //根据trigger查询静态协议列表
        Map<String, String> params = Maps.newHashMap();
        boolean isNewContract = creditConfig.isNewContract();
        if (isNewContract) {
            params.put("apiChannel", channel);
        }
        if (StringUtils.isNotEmpty(listReq.getBank())) {
            params.put("bank", listReq.getBank());
        }
        if (StringUtils.isNotEmpty(listReq.getReturnUrl())) {
            params.put("returnUrl", listReq.getReturnUrl());
        }
        if (StringUtils.isNoneBlank(listReq.getAmount())) {
            params.put("amount", listReq.getAmount() + "");
        }
        if (StringUtils.isNoneBlank(listReq.getTerm())) {
            params.put("term", listReq.getTerm() + "");
        }
        if (StringUtils.isNoneBlank(listReq.getTermUnit())) {
            params.put("termUnit", listReq.getTermUnit() + "");
        }
        if (StringUtils.isNoneBlank(listReq.getRate())) {
            params.put("rate", listReq.getRate());
        }
        if (StringUtils.isNoneBlank(listReq.getFromApp())) {
            params.put("fromApp", listReq.getFromApp());
        }

        // 设置银行、资产ID、担保模式参数
        if (configsUtil.getChannelCoreSwitch(channel, SwitchEnum.CHANNEL_BELONG_TO_BANK_QUERY)) {
            log.info("查询渠道所属资金方，channel:{}", channel);
            List<String> channelAssetBanks = channelCoreApiConfigRetriever.getChannelAssetBank(channel);
            List<String> channelAssetIds = channelCoreApiConfigRetriever.getChannelAssetId(channel);
            params.put("dryRunBank", CollectionUtils.isNotEmpty(channelAssetBanks) ? StringUtils.join(channelAssetBanks, COMMA_SEPARATOR) : StringUtils.EMPTY);
            params.put("dryRunAssetId", CollectionUtils.isNotEmpty(channelAssetIds) ? StringUtils.join(channelAssetIds, COMMA_SEPARATOR) : StringUtils.EMPTY);
        } else {
            params.put("dryRunBank", CollectionUtils.isNotEmpty(CHANNEL_ASSET_BANK.get(API_PREFIX + channel)) ? StringUtils.join(CHANNEL_ASSET_BANK.get(API_PREFIX + channel), COMMA_SEPARATOR) : StringUtils.EMPTY);
            params.put("dryRunAssetId", CollectionUtils.isNotEmpty(CHANNEL_ASSET_ID.get(API_PREFIX + channel)) ? StringUtils.join(CHANNEL_ASSET_ID.get(API_PREFIX + channel), COMMA_SEPARATOR) : StringUtils.EMPTY);
        }
        params.put("dryRunGuaranteeModel", StringUtils.join(GUARANTEE_MODELS, COMMA_SEPARATOR));

        // 协议code
        String trigger = contractMap.get(type.name());

        StaticContractCatalogResp staticContractCatalogs = contractFeignClient.getStaticContractCatalogsV3(trigger, params);
        if (staticContractCatalogs != null && CollectionUtils.isNotEmpty(staticContractCatalogs.getProtocols())) {
            for (Map<String, String> protocol : staticContractCatalogs.getProtocols()) {
                String templateCode = protocol.get("templateCode");
                // 当前协议的templateCode是否需要显示，如果命中了配置，则需要显示协议，没在配置中默认显示
                boolean flag = isViewContract(contractMap, type, templateCode);
                log.info("templateCode = {}, type = {}，当前协议的templateCode是否需要显示  {}", templateCode, type.getDesc(), flag);
                if (!flag) {
                    continue;
                }
                ContractVo contractVo = new ContractVo();
                contractVo.setContractId(protocol.get("id"));
                contractVo.setContractName(protocol.get("label"));
                contractVo.setTemplateCode(templateCode);
                if (isNewContract) {
                    contractVo.setContractUrl(buildUrl(channel, Integer.parseInt(protocol.get("id")), listReq.getUserId(), listReq.getOrderNo(), "api"));
                } else {
                    contractVo.setContractUrl(buildUrl(channel, Integer.parseInt(protocol.get("id")), listReq.getUserId(), listReq.getOrderNo(), channel));
                }
                contractList.add(contractVo);
            }
        }
        return contractList;
    }

    /**
     * 获取权益协议链接
     *
     * @param channel 渠道
     * @param listReq 协议请求对象
     * @return 权益协议链接列表
     */
    private List<ContractVo> getEquityContractList(String channel, ContractListReq listReq) {
        if (listReq.getAmount() == null && StrUtil.isNotBlank(listReq.getLendToken())) {
            LendTrailLog lendTrailLog = lendTrailLogWrapMapper
                    .getLendTrailLogBySerialAndChannelLatest(listReq.getLendToken(), channel);
            listReq.setLendAmount(Optional.ofNullable(lendTrailLog)
                    .map(trailLog -> Convert.toInt(trailLog.getAmount()))
                                         .orElse(null));
        }
        return equityServiceProxy.getEquityContractList(channel, listReq.getLendAmount(), listReq.getUid(), listReq.getLendToken());
    }

    /**
     * 获取协议列表的V2版本接口。
     *
     * @param channel         渠道
     * @param contractListReq 获取协议列表的请求参数
     * @return 返回一个协议列表，每个协议用ContractVo对象表示。
     */
    @Override
    public List<ContractVo> getContractListV2(String channel, ContractListReq contractListReq) {
        List<ContractVo> contractList = Lists.newArrayList();

        // 根据渠道代码获取渠道配置，并从中提取出授信配置和协议配置
        ChannelConfig conf = configsUtil.fetchChannelConfigGray(channel);
        CreditConfig creditConfig = conf.getCreditConfig();
        ContractConfig contractConfig = conf.getContractConfig();
        Map<String, String> contractMap = contractConfig.getContractMap();
        // 如果未找到相应的协议配置，记录错误日志并返回空列表
        if (contractMap == null || contractMap.isEmpty()) {
            log.error("未找到渠道:{} 下的协议配置", channel);
            return Lists.newArrayList();
        }

        // 根据请求参数中的合同页码获取合同类型
        ContractTypeEnum type = ContractTypeEnum.getContractType(contractListReq.getContractPage());
        // 如果是还款类型，调用convertSignList方法处理并返回签名列表
        if (ContractTypeEnum.REPAY.equals(type)) {
            return this.convertSignList(channel, contractListReq.getOrderNo());
        } else if (ContractTypeEnum.EQUITY.equals(type)) {
            return getEquityContractList(channel, contractListReq);
        }
        // 获取对应合同类型的协议场景code
        String trigger = contractConfig.getContractMap().get(type.name());

        // 准备调用showStaticCatalogsV4接口的请求参数
        ShowStaticCatalogReq showStaticCatalogReq = new ShowStaticCatalogReq();
        showStaticCatalogReq.setUid(contractListReq.getUid());
        showStaticCatalogReq.setSceneType(trigger);
        showStaticCatalogReq.setFromApp(contractListReq.getFromApp());
        // 如果是新合约配置，则设置渠道
        if (BooleanUtils.isTrue(creditConfig.isNewContract())) {
            showStaticCatalogReq.setChannel(channel);
        }

        if (configsUtil.getChannelCoreSwitch(channel, SwitchEnum.CHANNEL_BELONG_TO_BANK_QUERY)) {
            // 设置银行和资产ID参数
            showStaticCatalogReq.setBanks(channelCoreApiConfigRetriever.getChannelAssetBank(channel));
            showStaticCatalogReq.setAssetIds(channelCoreApiConfigRetriever.getChannelAssetId(channel));
        } else {
            // 刷新渠道资产银行和资产ID映射
            if (MapUtils.isEmpty(CHANNEL_ASSET_BANK) ||
                    MapUtils.isEmpty(CHANNEL_ASSET_ID) ||
                    Objects.isNull(LAST_SYNC_CHANNEL_ASSET_BANK) ||
                    DateUtil.plusMinute(LAST_SYNC_CHANNEL_ASSET_BANK, 70).before(new Date())) {
                refreshChannelAssetBank();
            }
            // 设置银行和资产ID参数
            showStaticCatalogReq.setBanks(CHANNEL_ASSET_BANK.get(API_PREFIX + channel));
            showStaticCatalogReq.setAssetIds(CHANNEL_ASSET_ID.get(API_PREFIX + channel));
        }
        showStaticCatalogReq.setGuaranteeModels(GUARANTEE_MODELS);
        // 设置权益模式，如果未指定，则默认为无权益
        showStaticCatalogReq.setEquityModel(
                Optional.ofNullable(ContractEquityModel.getCodeByName(contractListReq.getEquityModel()))
                        .orElse(ContractEquityModel.NO_EQUITY.getCode())
        );
        // 设置联合贷模式，如果未指定，则默认为非联合贷
        showStaticCatalogReq.setJointModel(
                Optional.ofNullable(ContractJointModel.getCodeByName(contractListReq.getJointModel()))
                        .orElse(ContractJointModel.NOT_JOINT.getCode())
        );

        // 调用接口获取静态合约目录
        StaticContractCatalogV2Resp staticContractCatalogV2Resp = contractFeignClient.showStaticCatalogsV4(showStaticCatalogReq);
        // 如果未获取到模板，则直接返回空列表
        if (CollectionUtils.isEmpty(staticContractCatalogV2Resp.getTemplates())) {
            return contractList;
        }

        // 准备跳转链接的参数
        Map<String, String> urlParam = Maps.newHashMap();
        urlParam.put("userId", contractListReq.getUserId());
        urlParam.put("uid", contractListReq.getUid());
        urlParam.put("r_c", BooleanUtils.isTrue(creditConfig.isNewContract()) ? "api" : channel);
        if (StringUtils.isNotBlank(contractListReq.getOrderNo())) {
            urlParam.put("orderNo", contractListReq.getOrderNo());
        }
        urlParam.put("contractType", type.name());

        // 检查是否需要对协议内容进行合并处理
        Map<String, ContractMergeConfig> contractMergeConfigMap = contractConfig.getContractMergeConfigMap();
        if (MapUtils.isNotEmpty(contractMergeConfigMap)
                && contractMergeConfigMap.containsKey(type.name())
                && BooleanUtils.isTrue(contractMergeConfigMap.get(type.name()).getMerge())) {
            //协议内容合并处理
            contractMergeDeal(contractMergeConfigMap.get(type.name()), staticContractCatalogV2Resp.getTemplates(), urlParam, contractList, channel);
        } else {
            // 当前协议的templateCode是否需要显示，如果命中了配置，则需要显示协议，没在配置中默认显示
            List<SceneTemplateMappingResp.Template> templates = staticContractCatalogV2Resp.getTemplates().stream()
                    .filter(template -> isViewContract(contractMap, type, template.getTemplateCode()))
                    .collect(Collectors.toList());
            templates.forEach(template -> {
                urlParam.put("id", String.valueOf(template.getTemplateId()));
                contractList.add(convertContractVo(String.valueOf(template.getTemplateId()), template.getTemplateName(), template.getTemplateCode(), channel,
                        urlParam, template.getIsForceDisplay()));
            });
        }

        return contractList;
    }

    /**
     * 对合同进行合并处理。
     * 根据配置的合并类型（如按银行合并或自定义合并），将具有相同合并条件的合同合并成一个展示项。
     *
     * @param contractMergeConfig 合同合并配置，包含合并类型、排除模板码列表等信息。
     * @param templates           源模板列表，即需要进行合并处理的合同模板列表。
     * @param urlParam            用于构建合同链接的参数映射。
     * @param contractList        合并处理后的合同列表，即输出结果。
     * @param channel             渠道标识，用于区分不同的渠道。
     */
    private void contractMergeDeal(ContractMergeConfig contractMergeConfig, List<SceneTemplateMappingResp.Template> templates,
                                   Map<String, String> urlParam, List<ContractVo> contractList, String channel) {
        // 根据配置获取合并类型
        ContractMergeTypeEnum contractMergeTypeEnum = ContractMergeTypeEnum.valueOf(contractMergeConfig.getMergeType());
        // 初始化用于存放需要合并的模板列表的映射
        Map<String, List<SceneTemplateMappingResp.Template>> needMergeTemplateListMap = Maps.newHashMap();
        // 初始化不需要合并的模板列表
        List<SceneTemplateMappingResp.Template> noNeedMergeTemplateList = Lists.newArrayList();

        // 过滤掉需要排除的模板，得到待处理的模板列表
        List<SceneTemplateMappingResp.Template> excludeList = templates.stream()
                .filter(e -> !contractMergeConfig.getExcludeCodeList().contains(e.getTemplateCode()))
                .collect(Collectors.toList());

        // 根据合并类型进行不同的合并处理
        switch (contractMergeTypeEnum) {
            case ASSET_BANK:
                //按bank合并协议
                contractMergeByBank(excludeList, needMergeTemplateListMap, noNeedMergeTemplateList);
                break;
            case CUSTOM:
                //按自定义合并协议
                contractMergeByCustom(excludeList, contractMergeConfig, needMergeTemplateListMap, noNeedMergeTemplateList);
                break;
            case ASSET_BANK_CUSTOM:
                //按资方和自定义合并协议
                contractMergeByBankAndCustom(excludeList, needMergeTemplateListMap, noNeedMergeTemplateList, contractMergeConfig);
                break;
            default:
                // 默认情况下，不进行合并，将所有模板单独展示
                noNeedMergeTemplateList = excludeList;
                break;
        }

        // 处理需要合并的模板列表
        if (MapUtils.isNotEmpty(needMergeTemplateListMap)) {
            for (Map.Entry<String, List<SceneTemplateMappingResp.Template>> templateListMap : needMergeTemplateListMap.entrySet()) {
                String groupKey = templateListMap.getKey();
                List<SceneTemplateMappingResp.Template> templateList = templateListMap.getValue();
                // 如果存在对应的合并信息，则进行合并处理
                if (contractMergeConfig.getContractMergeInfoMap().containsKey(groupKey)) {
                    ContractMergeConfig.ContractMergeInfo contractMergeInfo = contractMergeConfig.getContractMergeInfoMap().get(groupKey);
                    List<String> contractIdList = Lists.newArrayList();
                    boolean isForceDisplay = false;
                    // 遍历并处理合并列表中的每个模板
                    for (SceneTemplateMappingResp.Template template : templateList) {
                        contractIdList.add(String.valueOf(template.getTemplateId()));
                        if (BooleanUtils.isTrue(template.getIsForceDisplay())) {
                            isForceDisplay = true;
                        }
                    }
                    // 构建合并后的合同信息，并添加到输出
                    urlParam.put("id", StringUtils.join(contractIdList, ","));
                    urlParam.put("groupKey", groupKey);
                    contractList.add(convertContractVo(contractMergeInfo.getContractCode(), contractMergeInfo.getContractName(),
                            contractMergeInfo.getContractCode(), channel, urlParam, isForceDisplay));

                } else {
                    noNeedMergeTemplateList.addAll(templateList);
                }
            }
        }

        // 如果不需要合并的模板列表不为空，则遍历该列表
        if (CollectionUtils.isNotEmpty(noNeedMergeTemplateList)) {
            // 遍历过程中，为每个模板构建相应的contract，并添加到contractList中
            noNeedMergeTemplateList.forEach(template -> {
                // 为当前模板构建url参数
                urlParam.put("id", String.valueOf(template.getTemplateId()));
                urlParam.remove("groupKey");
                // 根据模板信息和渠道信息，转换为ContractVo对象，并添加到contractList中
                contractList.add(convertContractVo(String.valueOf(template.getTemplateId()), template.getTemplateName(),
                        template.getTemplateCode(), channel, urlParam, template.getIsForceDisplay()));
            });
        }

    }

    /**
     * 根据银行和自定义规则进行合同模板合并。
     *
     * @param excludeList              要排除的模板列表，这些模板不会参与合并
     * @param needMergeTemplateListMap 需要合并的模板列表映射，按特定规则分类
     * @param noNeedMergeTemplateList  不需要合并的模板列表
     * @param contractMergeConfig      合同合并配置，定义了合并的规则和行为
     */
    private void contractMergeByBankAndCustom(List<SceneTemplateMappingResp.Template> excludeList,
                                              Map<String, List<SceneTemplateMappingResp.Template>> needMergeTemplateListMap,
                                              List<SceneTemplateMappingResp.Template> noNeedMergeTemplateList,
                                              ContractMergeConfig contractMergeConfig) {

        List<SceneTemplateMappingResp.Template> mergeByBankList = Lists.newArrayList();
        // 根据自定义规则进行合同模板合并
        contractMergeByCustom(excludeList, contractMergeConfig, needMergeTemplateListMap, mergeByBankList);
        // 根据银行规则进行合同模板合并
        contractMergeByBank(mergeByBankList, needMergeTemplateListMap, noNeedMergeTemplateList);
    }

    /**
     * 根据自定义配置合并合同模板。
     * 遍历所有模板，根据合同合并配置将模板分为需要合并的和不需要合并的两类，并分别归类。
     *
     * @param templates                所有合同模板列表，每个模板包含模板代码等信息。
     * @param contractMergeConfig      合同合并配置，包含按合同组分类的模板代码列表。
     * @param needMergeTemplateListMap 需要合并的模板列表映射，键为合同组标识，值为该合同组下的模板列表。
     * @param noNeedMergeTemplateList  不需要合并的模板列表。
     */
    private void contractMergeByCustom(List<SceneTemplateMappingResp.Template> templates, ContractMergeConfig contractMergeConfig,
                                       Map<String, List<SceneTemplateMappingResp.Template>> needMergeTemplateListMap, List<SceneTemplateMappingResp.Template> noNeedMergeTemplateList) {
        // 遍历所有模板，决定每个模板是否需要合并，并归类
        templates.forEach(template -> {
            boolean noNeedMerge = true;// 默认设置为不需要合并
            // 遍历合同合并配置中的每个合同组
            for (Map.Entry<String, List<String>> codeListEntry : contractMergeConfig.getContractListGroupMap().entrySet()) {
                List<String> codeList = codeListEntry.getValue(); // 合同组包含的模板代码列表
                String key = codeListEntry.getKey();// 合同组标识
                // 如果模板代码在当前合同组的列表中
                if (codeList.contains(template.getTemplateCode())) {
                    noNeedMerge = false;// 设置为需要合并
                    // 如果需要合并的模板列表映射中已存在当前合同组的键
                    if (needMergeTemplateListMap.containsKey(key)) {
                        needMergeTemplateListMap.get(key).add(template);// 将模板添加到该合同组的模板列表中
                    } else {
                        // 如果需要合并的模板列表映射中不存在当前合同组的键，创建新的列表并添加模板
                        needMergeTemplateListMap.put(key, Lists.newArrayList(template));
                    }
                }
            }
            // 如果模板不需要合并，则添加到不需要合并的模板列表中
            if (BooleanUtils.isTrue(noNeedMerge)) {
                noNeedMergeTemplateList.add(template);
            }
        });

    }

    /**
     * 根据bank合并协议进行模板合并
     * 遍历所有模板，将有bank的模板根据银行进行分类合并，无bank信息的模板单独处理
     *
     * @param templates                原始模板列表，包含所有需要处理的模板
     * @param needMergeTemplateListMap 需要合并的模板映射表，以bank为键，对应的模板列表为值
     * @param noNeedMergeTemplateList  不需要合并的模板列表，即无bank的模板
     */
    private void contractMergeByBank(List<SceneTemplateMappingResp.Template> templates, Map<String, List<SceneTemplateMappingResp.Template>> needMergeTemplateListMap, List<SceneTemplateMappingResp.Template> noNeedMergeTemplateList) {
        templates.forEach(template -> {
            // 遍历每个模板，根据是否有bank进行不同的处理
            if (CollectionUtils.isNotEmpty(template.getBanks())) {
                // 如果模板有bank，则根据bank进行分类合并
                template.getBanks().forEach(bank -> {
                    // 如果映射表中已存在该bank的模板列表，则将当前模板添加到列表中
                    if (needMergeTemplateListMap.containsKey(bank)) {
                        needMergeTemplateListMap.get(bank).add(template);
                    } else {
                        // 如果映射表中不存在该bank的模板列表，则创建新的列表并添加当前模板
                        needMergeTemplateListMap.put(bank, Lists.newArrayList(template));
                    }
                });
            } else {
                // 如果模板没有bank信息，则添加到不需要合并的模板列表中
                noNeedMergeTemplateList.add(template);
            }
        });
    }

    /**
     * 将给定的参数转换为ContractVo对象。
     *
     * @param contractId   合同ID
     * @param contractName 合同名称
     * @param templateCode 模板代码
     * @param channel      渠道信息
     * @param urlParam     URL参数，键值对形式
     * @param forcePopup   是否强制弹出
     * @return 转换后的ContractVo对象
     */
    private ContractVo convertContractVo(String contractId, String contractName, String templateCode, String channel,
                                         Map<String, String> urlParam, Boolean forcePopup) {
        ContractVo contractVo = new ContractVo();
        contractVo.setContractId("v2_" + contractId);
        contractVo.setContractName(contractName);
        contractVo.setTemplateCode(templateCode);
        //协议切换到v4预览
        boolean contractV4 = configsUtil.commonInGray(CommonGraySwitch.CONTRACT_REFORM_V4, channel,urlParam.get("userId"));
        if (contractV4) {
        	////信安要求协议要加认证
        	String token = jwtService.generateToken(channel, BeanUtil.beanToMap(BeanUtil.fillBeanWithMap(urlParam, new ContractListReq(), true),false,true));
        	contractVo.setContractUrl(
        			UriComponentsBuilder.fromPath(String.format(SHOW_CONTRACT_IMG_URL_PREFIX_V4, channel))
        			.queryParam("p_t", URLUtil.encode(token)).queryParam("channel", channel).queryParam("r_c", "api")
        			.toUriString());
        } else {
        	/////////////代码待删除
        	//协议查询v3
            boolean contractV3 = configsUtil.commonInGray(CommonGraySwitch.CONTRACT_REFORM_V3, channel,urlParam.get("userId"));
            if(BooleanUtils.isTrue(contractV3)){
                try {
                    contractVo.setContractUrl(String.format(SHOW_CONTRACT_IMG_URL_PREFIX_V3, channel, URLEncoder.encode(JSON.toJSONString(urlParam),"UTF-8")));
                } catch (UnsupportedEncodingException e) {
                    log.error("合同预览v3接口转码失败，{}",e.getMessage());
                }
            }else{
                // 构建合同URL
                StringBuilder stringBuilder = new StringBuilder();
                urlParam.forEach((k, v) -> stringBuilder.append(k).append("=").append(v).append("&"));
                stringBuilder.deleteCharAt(stringBuilder.length() - 1);// 删除最后一个多余的"&"
                contractVo.setContractUrl(String.format(SHOW_CONTRACT_IMG_URL_PREFIX_V2, channel, stringBuilder));
            }
        }
        contractVo.setIds("v2_" + urlParam.get("id") + "-" + urlParam.get("contractType"));
        contractVo.setForcePopup(BooleanUtils.isTrue(forcePopup) ? 1 : 0);
        return contractVo;
    }
    
    private String buildUrl(String channel, Integer id, String userId, String orderNo, String rc) {
        return String.format(SHOW_CONTRACT_IMG_URL_PREFIX, channel, id, userId, orderNo, rc);
    }

    @Override
    public ContractTemplateResp getStaticContractContent(String channel, String id) {
        return contractFeignClient.getStaticContractContentV3(id, true);
    }

    /**
     * 获取协议内容的V2版本接口。
     * 该方法通过调用外部服务，根据协议ID列表获取协议的内容，并可处理多个协议合并的情况。
     *
     * @param channel         频道代码，用于配置信息的检索
     * @param contractListReq 包含协议ID和其他请求参数的请求对象
     * @return ContractTemplateResp 包含协议名称和内容的响应对象
     */
    @Override
    public ContractTemplateResp getStaticContractContentV2(String channel, ContractListReq contractListReq) {
        // 根据频道代码获取配置信息
        ChannelConfig conf = configsUtil.fetchChannelConfigGray(channel);
        ContractConfig contractConfig = conf.getContractConfig();
        // 将协议ID字符串转换为Long类型的列表
        List<Long> templateIdList = Arrays.stream(contractListReq.getId().split(",")).map(Long::valueOf).collect(Collectors.toList());

        //构建用于获取协议预览信息的请求对象
        ApiContractPreviewReq apiContractPreviewReq = new ApiContractPreviewReq();
        apiContractPreviewReq.setTemplateIdList(templateIdList);
        apiContractPreviewReq.setDataMask(true);

        // 如果提供了用户ID，则设置到请求对象中
        if (StringUtils.isNotBlank(contractListReq.getUid())) {
            apiContractPreviewReq.setUid(contractListReq.getUid());
        }
        // 设置日期相关字段
        Date date = new Date();
        apiContractPreviewReq.setSignDate(date);
        apiContractPreviewReq.setAuthDate(date);
        apiContractPreviewReq.setBindTime(date);
        apiContractPreviewReq.setStartDate(date);

        // 调用外部服务，根据协议ID列表获取协议预览信息
        ContractPreviewResp contractPreviewResp = contractFeignClient.staticContractByIds(apiContractPreviewReq);

        // 初始化响应对象
        ContractTemplateResp contractTemplateResp = ContractTemplateResp.builder().build();
        if (CollectionUtils.isEmpty(contractPreviewResp.getTemplateRespList())) {
            return contractTemplateResp;
        }

        // 处理多个协议合并的情况
        if (templateIdList.size() > 1) {
            ContractTypeEnum type = ContractTypeEnum.valueOf(contractListReq.getContractType());
            Map<String, ContractMergeConfig> contractMergeConfigMap = contractConfig.getContractMergeConfigMap();
            // 检查是否配置了合同合并，并且提供了合并所需的key
            if (MapUtils.isNotEmpty(contractMergeConfigMap)
                    && contractMergeConfigMap.containsKey(type.name())
                    && BooleanUtils.isTrue(contractMergeConfigMap.get(type.name()).getMerge())
                    && StringUtils.isNotBlank(contractListReq.getGroupKey())) {
                ContractMergeConfig contractMergeConfig = contractMergeConfigMap.get(type.name());

                // 如果存在对应的合并配置，则使用其名称；否则，使用第一个协议的名称
                if (contractMergeConfig.getContractMergeInfoMap().containsKey(contractListReq.getGroupKey())) {
                    contractTemplateResp.setName(contractMergeConfig.getContractMergeInfoMap().get(contractListReq.getGroupKey()).getContractName());
                } else {
                    contractTemplateResp.setName(contractPreviewResp.getTemplateRespList().get(0).getName());
                }
            }
        } else {
            // 单个协议的情况，直接使用获取到的协议名称
            contractTemplateResp.setName(contractPreviewResp.getTemplateRespList().get(0).getName());
        }
        // 设置协议内容到响应对象
        contractTemplateResp.setContent(contractPreviewResp.getContent());
        return contractTemplateResp;
    }
    
    @Override
    public StaticContractContentBO getStaticContractContentV4(String channel, String jwt) {
    	StaticContractContentBO.StaticContractContentBOBuilder builder = StaticContractContentBO.builder();
    	ContractListReq contractListReq = new ContractListReq();
    	try {
    		Map<String, Object> jwtPara = jwtService.verifyToken(channel, jwt);
    		contractListReq = BeanUtil.toBean(jwtPara, ContractListReq.class);
		} catch (Exception e) {
			log.warn("v4 contract verify fail", e);
			return builder
					.ftlPage("ftl/401")
					.build();
		}
    	if (StringUtils.isBlank(contractListReq.getId())) {
    		log.warn("v4 contract id parameter illegal");
    		return builder
					.ftlPage("ftl/401")
					.build();
    	}
    	ContractTemplateResp contractResp = this.getStaticContractContentV2(channel,contractListReq);
    	String mobileDesensitiz = Optional.ofNullable(contractListReq.getUserId()).map(userId -> {
    		return Optional.ofNullable(userService.queryByCuidAndChannel(userId, channel)).map(UserInfo::getMobile).orElse(null);
    		}).map(mob-> StringUtil.desensitizationMobile(mob)).orElse(null);
    	return builder
    			.pageTitle(contractResp.getName()).contractText(contractResp.getContent())
    			.ftlPage("ftl/contract").mobile(mobileDesensitiz).userId(contractListReq.getUserId())
    			.build();
    }

    @Override
    public ApiWebUserInfoResp getContractUserInfo(String channel, String cuid, String orderNo) {
        if (configs.getChannelParams().containsKey(channel)) {
            UserInfo userInfo = userService.queryByCuidAndChannel(cuid, channel);
            if (userInfo == null) {
                log.warn("协议获取用户信息失败，cuid：{},channel：{}", cuid, channel);
                throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST);
            }
            BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(cuid, userInfo.getChannel(), userInfo.getDefaultRepayCard());
            ApiWebUserInfoResp userInfoResp = ApiWebUserInfoResp.builder()
                    .certificateNo(bindCard == null ? null : bindCard.getIdNo())
                    .repayBank(bindCard == null ? null : bindCard.getBankName())
                    .bankAccount(userInfo.getDefaultRepayCard())
                    .name(userInfo.getName())
                    .mobile(userInfo.getMobile())
                    .uid(userInfo.getUid())
                    .channel(userInfo.getChannel())
                    .build();
            return userInfoResp;
        }
        ApiWebUserInfoResp userInfoResp = getUserInfo(channel, cuid, orderNo);
        if (userInfoResp == null) {
            userInfoResp = new ApiWebUserInfoResp();
        }
        return userInfoResp;
    }

    private ApiWebUserInfoResp getUserInfo(String channel, String cuid, String orderNo) {
        Map<String, String> request = new HashMap<>();
        request.put("cuid", cuid);
        request.put("orderNo", orderNo);
        request.put("channel", channel);
        Map<String, String> channelServiceIds = configs.getChannelServiceId();
        String serviceId = channelServiceIds.get(channel);
        return JSONObject.parseObject(httpClientServiceTemplate.doGet(serviceId, serviceId + "/user/info", request, null, null), ApiWebUserInfoResp.class);
    }

    private String convertStaticTemplate(String content) {
        List<ContractParamBo> contractParamPool = Lists.newArrayList();
        if (null != configs.getParamPool()) {
            contractParamPool.addAll(configs.getParamPool());
        }
        Pattern pattern = Pattern.compile(REG_EXPRESS);
        Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            String paramName = PARAM_NAME_PREFIX + matcher.group(1) + PARAM_NAME_SUFFIX;
            String replaceName = "\\$\\{" + matcher.group(1) + "\\}";
            String replaceStr = "________";
            for (ContractParamBo contractParamBo : contractParamPool) {
                if (paramName.equals(contractParamBo.getParamName())) {
                    String defaultValue = contractParamBo.getDefaultValue();
                    int length = defaultValue.length() * configs.getStaticParamReplaceCount();
                    int max = configs.getStaticParamReplaceMaxCount();
                    int size = length > max ? max : length;
                    replaceStr = StringUtil.createUnderline(size);
                    break;
                }
            }
            content = content.replaceAll(replaceName, replaceStr);
        }
        return content;
    }

    @Override
    public String convertTemplate(String content, Map<String, String> params) {
        Pattern pattern = Pattern.compile(REG_EXPRESS);
        Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            String replaceName = "\\$\\{" + matcher.group(1) + "\\}";
            String replaceStr = params.get(matcher.group(1));
            if (StringUtils.isNotEmpty(replaceStr)) {
                content = content.replaceAll(replaceName, replaceStr);
            }
        }
        return convertStaticTemplate(content);
    }


    /**
     * 通过贷后签章协议转换展示页面
     *
     * @param channel
     * @param orderNo
     * @return
     */
    @Override
    public List<ContractVo> convertSignList(String channel, String orderNo) {
        List<ContractVo> contracts = Lists.newArrayList();
        //根据channel映射渠道
        final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        final ContractConfig contractConfig = channelConfig.getContractConfig();
        final List<String> sceneCodes = contractConfig.getSceneCodes();
        if (CollectionUtils.isNotEmpty(sceneCodes) && StringUtils.isNotBlank(orderNo)) {
            //查询协议列表
            final Map<String, List<SignUrlResponse.SignVo>> sceneSigns = signService.getSceneSigns(channel, orderNo);
            if (sceneSigns == null || sceneSigns.isEmpty()) {
                throw new ServiceException(ChannelBusinessErrorEnum.CONTRACTLIST_IS_NULL_CODE.getCode(), ChannelBusinessErrorEnum.CONTRACTLIST_IS_NULL_CODE.getMsg());
            }
            sceneSigns.entrySet().stream()
                    .filter(entry -> sceneCodes.contains(entry.getKey()))
                    .forEach(entry -> {
                        List<SignUrlResponse.SignVo> signVoList = entry.getValue();
                        if (CollectionUtils.isNotEmpty(signVoList)) {
                            for (SignUrlResponse.SignVo signVo : signVoList) {
                                ContractVo contractVo = new ContractVo();
                                contractVo.setTemplateCode(signVo.getTemplateCode());
                                contractVo.setContractName(signVo.getTitle());
                                contractVo.setContractUrl(signVo.getUrl());
                                contracts.add(contractVo);
                            }
                        }
                    });
        }
        return contracts;
    }

    /**
     * 当前协议的templateCode是否需要显示
     *
     * @param contractMap  confplus配置
     * @param type         查询协议场景
     * @param templateCode 协议code
     * @return
     */
    private boolean isViewContract(Map<String, String> contractMap, ContractTypeEnum type, String templateCode) {
        if (MapUtils.isEmpty(contractMap)) {
            return true;
        }
        // 需要过滤的协议类型
        if (Objects.isNull(type) || !ContractTypeEnum.filterContractType.contains(type.name())) {
            return true;
        }

        // 配置显示指定的协议code-授信
        String filterCreditApplyCode = contractMap.get(CommonConsts.FILTER_CREDIT_APPLY_CODE);
        // 配置显示指定的协议code-放款
        String filterLendCode = contractMap.get(CommonConsts.FILTER_LEND_CODE);
        // 配置显示指定的协议code-绑卡
        String filterBindCardCode = contractMap.get(CommonConsts.FILTER_BIND_CARD_CODE);

        if (ContractTypeEnum.CREDIT_APPLY.equals(type)) {
            if (StringUtils.isBlank(filterCreditApplyCode)) {
                return true;
            }
            List<String> filterCreditApplyList = Arrays.asList(filterCreditApplyCode.split(","));
            if (CollectionUtils.isNotEmpty(filterCreditApplyList)) {
                return filterCreditApplyList.contains(templateCode);
            }
        } else if (ContractTypeEnum.LEND.equals(type)) {
            if (StringUtils.isBlank(filterLendCode)) {
                return true;
            }
            List<String> filterLendList = Arrays.asList(filterLendCode.split(","));
            if (CollectionUtils.isNotEmpty(filterLendList)) {
                return filterLendList.contains(templateCode);
            }
        } else if (ContractTypeEnum.BIND_CARD.equals(type)) {
            if (StringUtils.isBlank(filterBindCardCode)) {
                return true;
            }
            List<String> filterBindCardList = Arrays.asList(filterBindCardCode.split(","));
            if (CollectionUtils.isNotEmpty(filterBindCardList)) {
                return filterBindCardList.contains(templateCode);
            }
        }
        return true;
    }


    @Override
    public Map<String, String> convertContractUserInfo(ApiWebUserInfoResp userInfoResp) {
        Map<String, String> contractItem = Maps.newHashMap();
        //用户信息
        if (Objects.nonNull(userInfoResp) && "DXM".equals(userInfoResp.getChannel())) {
            contractItem.put("userName", StringUtil.desensitizationName(userInfoResp.getName()));
        } else {
            contractItem.put("userName", StringUtils.isEmpty(userInfoResp.getName()) ? null : userInfoResp.getName());
        }
        String desenMobile = StringUtil.desensitizationMobile(userInfoResp.getMobile());
        contractItem.put("userMobile", desenMobile);
        contractItem.put("mobile", desenMobile);
        contractItem.put("userEmail", StringUtils.isEmpty(userInfoResp.getUserEmail()) ? null : userInfoResp.getUserEmail());
        String desenIdno = StringUtil.desensitizationIdno(userInfoResp.getCertificateNo());
        contractItem.put("userIdNo", desenIdno);
        contractItem.put("IdNo", desenIdno);
        contractItem.put("userIdentificationNo", desenIdno);
        DateTime dateTime = DateTime.now();
        Integer year = dateTime.get(DateTimeFieldType.year());
        Integer month = dateTime.get(DateTimeFieldType.monthOfYear());
        Integer day = dateTime.get(DateTimeFieldType.dayOfMonth());
        contractItem.put("startYear", year.toString());
        contractItem.put("authYear", year.toString());
        contractItem.put("startMonth", month.toString());
        contractItem.put("authMonth", month.toString());
        contractItem.put("startDay", day.toString());
        contractItem.put("authDay", day.toString());
        String signDay = dateTime.toString("yyyy年MM月dd日");
        contractItem.put("signDay", signDay);
        contractItem.put("signDate", signDay);
        contractItem.put("today", signDay);
        contractItem.put("bindTime", signDay);
        return contractItem;
    }

    /**
     * 同步渠道资产银行信息
     */
    @Override
    public void syncChannelAssetBank() {
        // 清空并初始化渠道资产银行和资产ID的映射
        CHANNEL_ASSET_BANK = Maps.newHashMap();
        CHANNEL_ASSET_ID = Maps.newHashMap();
        LAST_SYNC_CHANNEL_ASSET_BANK = null;
        // 刷新渠道资产银行信息
        refreshChannelAssetBank();
    }

    /**
     * 刷新渠道资产银行信息。该方法通过调用远程服务获取资金方列表及放款配置，并根据这些信息更新渠道资产银行映射和渠道资产ID映射。
     * 这个方法是同步的，保证在多线程环境下的数据一致性。
     */
    private synchronized void refreshChannelAssetBank() {
        // 检查是否需要刷新，如果最近已经刷新且在60分钟内，则不重复刷新
        if (MapUtils.isNotEmpty(CHANNEL_ASSET_BANK) &&
                MapUtils.isNotEmpty(CHANNEL_ASSET_ID) &&
                Objects.nonNull(LAST_SYNC_CHANNEL_ASSET_BANK) &&
                DateUtil.plusMinute(LAST_SYNC_CHANNEL_ASSET_BANK, 60).after(new Date())) {
            return;
        }
        // 初始化资产银行映射和资产ID映射
        Map<String, List<String>> assetBankMap = Maps.newHashMap();
        Map<String, List<String>> assetIdMap = Maps.newHashMap();
        // 调用远程服务获取资金方列表
        ResponseWrapper<FundPartnerRespVO> fundPartnerRespVOResponseWrapper = fundConfigFeignClient.confplusPartnerList();
        // 如果获取资金方列表失败，记录错误日志并返回
        if (Objects.isNull(fundPartnerRespVOResponseWrapper.getData())
                || CollectionUtils.isEmpty(fundPartnerRespVOResponseWrapper.getData().getPartnerList())) {
            log.error("获取资金方列表失败！");
            return;
        }
        // 遍历每个资金方，获取并处理其放款配置
        for (FundConfigFundPartner fundConfigFundPartner : fundPartnerRespVOResponseWrapper.getData().getPartnerList()) {
            // 如果资金方总开关未打开，则跳过处理
            if (BooleanUtils.isNotTrue(fundConfigFundPartner.getTotalSwitch())) {
                continue;
            }
            // 调用远程服务获取资金方放款配置
            ResponseWrapper<FundConfigLendConfig> lendConfig = fundConfigFeignClient.getLendConfig(fundConfigFundPartner.getBankCode(), fundConfigFundPartner.getAssetId());
            // 如果获取放款配置失败，记录警告日志并跳过处理
            if (Objects.isNull(lendConfig.getData())
                    || Objects.isNull(lendConfig.getData().getFundBasicConfigModule())) {
                log.warn("{}获取资金方放款配置失败！", fundConfigFundPartner.getBankCode());
                continue;
            }

            // 处理支持的渠道信息，构建映射
            List<String> supportChannels = lendConfig.getData().getFundBasicConfigModule().getSupportChannels();
            if (CollectionUtils.isEmpty(supportChannels)) {
                continue;
            }
            // 如果支持渠道为空，则跳过当前资金方
            for (String supportChannel : supportChannels) {
                // 更新资产银行映射
                if (assetBankMap.containsKey(supportChannel)) {
                    if (!assetBankMap.get(supportChannel).contains(fundConfigFundPartner.getBankCode())) {
                        assetBankMap.get(supportChannel).add(fundConfigFundPartner.getBankCode());
                    }
                } else {
                    assetBankMap.put(supportChannel, Lists.newArrayList(fundConfigFundPartner.getBankCode()));
                }
                // 更新资产ID映射
                if (assetIdMap.containsKey(supportChannel)) {
                    if (!assetIdMap.get(supportChannel).contains(fundConfigFundPartner.getAssetId())) {
                        assetIdMap.get(supportChannel).add(fundConfigFundPartner.getAssetId());
                    }
                } else {
                    assetIdMap.put(supportChannel, Lists.newArrayList(fundConfigFundPartner.getBankCode()));
                }
            }
        }
        // 更新成员变量
        CHANNEL_ASSET_BANK = assetBankMap;
        CHANNEL_ASSET_ID = assetIdMap;
        LAST_SYNC_CHANNEL_ASSET_BANK = new Date();
    }
}
