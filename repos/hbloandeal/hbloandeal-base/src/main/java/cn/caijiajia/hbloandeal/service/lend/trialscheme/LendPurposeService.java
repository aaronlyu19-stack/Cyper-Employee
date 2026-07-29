package cn.caijiajia.hbloandeal.service.lend.trialscheme;

import cn.caijiajia.hbapplycollector.common.resp.feign.UserApplyInfo;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.LendUseInfoBo;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.common.bo.LendUseTypeBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.HbapplycollectFeignClient;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.domain.LendConfirmRecord;
import cn.caijiajia.hbloandeal.domain.LendConfirmRecordExample;
import cn.caijiajia.hbloandeal.lend.v2.common.LendPurposeDto;
import cn.caijiajia.hbloandeal.mapper.LendConfirmRecordMapper;
import cn.caijiajia.hbloandeal.service.HbloandealLoanMapService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.LendV2CardService;
import cn.caijiajia.lendengine.common.bo.AssetBank;
import cn.caijiajia.lendengine.common.bo.LendPurpose;
import cn.caijiajia.lendengine.common.bo.OrderInfoBo;
import cn.caijiajia.lendengine.common.req.QueryOrderInfoReq;
import cn.caijiajia.lendengine.common.resp.QueryOrderInfoResp;
import cn.caijiajia.lendengine.feignclient.LendViewFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName TrialLendPurposeService
 * @Author wangzhenbin
 * @Date 2019/3/19 3:47 PM
 * @Version 1.0
 **/
@Slf4j
@Service
public class LendPurposeService {

    @Autowired
    private Configs configs;

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;

    @Autowired
    private HbapplycollectFeignClient hbapplycollectFeignClient;

    @Autowired
    private LendConfirmRecordMapper lendConfirmRecordMapper;

    @Autowired
    private LendV2CardService lendV2CardService;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private HbloandealLoanMapService hbloandealLoanMapService;

    @Autowired
    private LendViewFeignClient lendViewFeignClient;

    private static final String LEND_PURPOSE_KEY = "贷款用途";

    public static final String LEND_PURPOSE_SWITCH_KEY = "lend_purpose_qry_switch";

    /**
     * 获取借款用途信息；
     */
    public LendPurposeDto obtainLendPurposeDto(List<AssetBank> assetBankList, String bizType, String lendType, String banks, String uid, String loanLifeToken) {

        List<LendUseTypeBo> lendPurposeInfo = getLendPurposeInfo(assetBankList, bizType, banks, uid, loanLifeToken);
        if (Objects.isNull(lendPurposeInfo)) {
            return null;
        }
        hbloandealLoanMapService.supplementLendUseTrack(uid, loanLifeToken);
        String lendPurposeDesc = getLendPurposeDesc(bizType);
        LendV2PageBo lendV2PageBo = Optional.ofNullable(configs.getLendV2PageConfig()).map(e -> e.get(bizType)).orElse(new LendV2PageBo());
        return LendPurposeDto.builder()
                .lendUseTypeKey(lendV2PageBo.getLendUseTypeKey())
                .lendUseTypeNotice(lendV2PageBo.getLendUseTypeNotice())
                .lendUseTypeBoList(lendPurposeInfo)
                .lendUseDesc(lendPurposeDesc)
                .doubleColumnTag(buildDoubleColumnTag(bizType))
                .build();
    }

    /**
     * 构建借款试算resp：用户借款用途
     * <p>
     * 1，首先从中台的试算接口响应中获取数据；
     * 2，如果不能获取到，则通过资方，去中台的接口去获取借款用途；
     * 3，如果还不能获取到，则直接使用配置中的默认借款用途配置；
     */
    public List<LendUseTypeBo> getLendPurposeInfo(List<AssetBank> assetBankList, String bizType, String banks, String uid, String loanLifeToken) {
        //是否展示借款用途列表
        List<String> lendUsePassBizTypeList = configs.getLendUsePassBizTypeList();
        if (BooleanUtils.isFalse(CollectionUtils.isNotEmpty(lendUsePassBizTypeList) && lendUsePassBizTypeList.contains(bizType))) {
            return null;
        }
        List<LendUseTypeBo> lendUseTypeBoList = Lists.newArrayList();
        //小微贷借款用途
        if (BizTypeCode.isBusinessLoan(bizType)) {
            List<LendUseTypeBo> businessBorrowingPurposesConfig = configs.getBusinessBorrowingPurposesConfig();
            lendUseTypeBoList.addAll(businessBorrowingPurposesConfig);
            //小微贷借款用途和资方撮合
            List<LendUseTypeBo> finalLendUseTypeBoList = Lists.newArrayList();
            lendUseTypeBoList.forEach(x -> {
                String value = "";
                for (Map.Entry<String, String> entry : x.getKey().entrySet()) {
                    value = entry.getValue();
                }
                Map<String, String> finalMap = Maps.newHashMap();
                finalMap.put(banks, value);
                finalLendUseTypeBoList.add(LendUseTypeBo.builder().key(finalMap).label(x.getLabel()).build());
            });
            buildDefaultLendPurpose(finalLendUseTypeBoList, uid, bizType);
            lendV2CacheService.cacheLendUseChannel(loanLifeToken, true);
            return finalLendUseTypeBoList;
        }
        if (CollectionUtils.isEmpty(assetBankList)) {
            List<LendUseTypeBo> lendUseTypeBos = buildLendPurposeInfo(banks, loanLifeToken);
            buildDefaultLendPurpose(lendUseTypeBos, uid, bizType);
            log.debug("assetBankList为空时,lendUseTypeBos:{}", lendUseTypeBos);
            return lendUseTypeBos;
        }
        // 合并、去重
        List<LendPurpose> lendPurposeList = com.google.common.collect.Lists.newArrayList();
        assetBankList.forEach(assetBank -> {
            if (assetBank.getLendPurpose() != null) {
                lendPurposeList.addAll(assetBank.getLendPurpose().parallelStream().collect(Collectors.toList()));
            }
        });

        Map<String, List<LendPurpose>> lend = lendPurposeList.stream().collect(Collectors.groupingBy(LendPurpose::getLabel));
        if (MapUtils.isEmpty(lend)) {
            return null;
        }


        lend.forEach((k, v) -> {
            Map<String, String> findkey = Maps.newHashMap();
            assetBankList.forEach(assetBank -> {
                if (assetBank.getLendPurpose() != null) {
                    final boolean[] findFlag = {false};
                    lendPurposeList.addAll(assetBank.getLendPurpose().parallelStream().collect(Collectors.toList()));
                    assetBank.getLendPurpose().forEach(lendPurpose -> {
                        if (lendPurpose.getLabel().equals(k)) {
                            findkey.put(assetBank.getAssetBank(), lendPurpose.getKey());
                            findFlag[0] = true;
                        }
                    });
                    if (!findFlag[0]) {
                        findkey.put(assetBank.getAssetBank(), assetBank.getLendPurpose().get(0).getKey());
                    }
                }
            });
            lendUseTypeBoList.add(LendUseTypeBo.builder().key(findkey).label(k).build());
        });

        buildDefaultLendPurpose(lendUseTypeBoList, uid, bizType);
        log.debug("默认借款用途,lendUseTypeBoList:{}", lendUseTypeBoList);
        lendV2CacheService.cacheLendUseChannel(loanLifeToken, false);
        return lendUseTypeBoList;

    }


    /**
     * @param lendUseTypeBoList 借款用途集合
     * @param uid               用户ID
     * @param businessType      业务类型
     */
    public void buildDefaultLendPurpose(List<LendUseTypeBo> lendUseTypeBoList, String uid, String businessType) {
        Map<String, Boolean> defaultLendPurposeSwitch = configs.getDefaultLendPurposeSwitch();
        if (MapUtils.isEmpty(defaultLendPurposeSwitch) || BooleanUtils.isNotTrue(defaultLendPurposeSwitch.get(businessType))) {
            return;
        }
        List<String> lendPurposeList = null;
        if (configs.getCommonSwitchConf() != null && Objects.equals(configs.getCommonSwitchConf().get(LEND_PURPOSE_SWITCH_KEY), 1)) {
            //业务类型数据构建
            List<String> businessTypes = StringUtils.isEmpty(businessType)?
                    Lists.newArrayList(BizTypeCode.CASH.name(), BizTypeCode.HUGE_LOAN.name()):Lists.newArrayList(businessType);
            lendPurposeList = getSubmitLendPurposeByLe(uid, businessTypes);
        } else {
            lendPurposeList = getSubmitLendPurpose(uid, businessType);
        }
        boolean setDefaultFlag = setDefaultLendPurpose(lendUseTypeBoList, lendPurposeList);
        if (setDefaultFlag) {
            return;
        }
        String lendPurpose = getApplyLendPurpose(uid);
        setDefaultLendPurpose(lendUseTypeBoList, Lists.newArrayList(lendPurpose));
    }

    /**
     * 通过le接口获取默认借款用途
     *
     * @param uid          用户ID
     * @param businessTypes 业务类型
     * @return 借款用途
     */
    public List<String> getSubmitLendPurposeByLe(String uid, List<String> businessTypes) {
        QueryOrderInfoResp queryOrderInfoResp = lendViewFeignClient.orderInfoQuery(QueryOrderInfoReq.builder()
                .bizType(businessTypes)
                .uid(uid)
                .build());
        if (queryOrderInfoResp != null && CollectionUtils.isNotEmpty(queryOrderInfoResp.getOrderInfoBos())) {
            return queryOrderInfoResp.getOrderInfoBos().stream()
                    .sorted(Comparator.comparing(OrderInfoBo::getCreatedAt).reversed()) //按照创建时间倒序
                    .map(OrderInfoBo::getLendPurposeMapping).distinct().collect(Collectors.toList());
        }
        return null;
    }


    /**
     * @param lendUseTypeBoList 借款用途集合
     * @param lendPurposeList   默认借款用途
     * @return 是否设置默认借款用途成功
     */
    private boolean setDefaultLendPurpose(List<LendUseTypeBo> lendUseTypeBoList, List<String> lendPurposeList) {
        if (CollectionUtils.isNotEmpty(lendUseTypeBoList) && CollectionUtils.isNotEmpty(lendPurposeList)) {
            for (String lendPurpose : lendPurposeList) {
                for (LendUseTypeBo lendUseTypeBo : lendUseTypeBoList) {
                    boolean canMatch = lendUseTypeBo != null && StringUtils.isNotEmpty(lendPurpose) && StringUtils.isNotEmpty(lendUseTypeBo.getLabel()) && (lendUseTypeBo.getLabel().contains(lendPurpose) || lendPurpose.contains(lendUseTypeBo.getLabel()));
                    if (canMatch) {
                        lendUseTypeBo.setSelected(true);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * 获取用户以前借款的借款用途
     *
     * @param uid          用户ID
     * @param businessType 业务类型
     * @return defaultLendPurpose
     */
    private List<String> getSubmitLendPurpose(String uid, String businessType) {
        LendConfirmRecordExample example = new LendConfirmRecordExample();
        if (BizTypeCode.isCash(businessType) || BizTypeCode.isHugeLoan(businessType)) {
            example.createCriteria().andUidEqualTo(uid).andBusinessTypeIn(Lists.newArrayList(BizTypeCode.CASH.name(), BizTypeCode.HUGE_LOAN.name()));
        } else {
            example.createCriteria().andUidEqualTo(uid).andBusinessTypeEqualTo(businessType);
        }
        example.setOrderByClause("created_at desc");
        List<LendConfirmRecord> lendConfirmRecords = lendConfirmRecordMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(lendConfirmRecords)) {
            return lendConfirmRecords.stream().map(LendConfirmRecord::getLendPurpose).distinct().collect(Collectors.toList());
        }
        return null;
    }

    /**
     * 获取用户进件时填写的借款用途
     *
     * @param uid 用户ID
     * @return defaultLendPurpose
     */
    private String getApplyLendPurpose(String uid) {
        try {
            //获取用户申请时的借款用途
            UserApplyInfo userApplyInfo = hbapplycollectFeignClient.getUserApplyInfo(uid);
            String thirdApplyInfo = userApplyInfo.getThirdApplyInfo();
            if (StringUtils.isEmpty(thirdApplyInfo)) {
                return null;
            }
            List<Map> selectedPending = JSON.parseArray(thirdApplyInfo, Map.class);
            if (CollectionUtils.isEmpty(selectedPending)) {
                return null;
            }
            Map lendPurposeMap = selectedPending.stream().filter(pend -> LEND_PURPOSE_KEY.equals(pend.get("title"))).findFirst().orElse(null);
            if (MapUtils.isNotEmpty(lendPurposeMap) && lendPurposeMap.get("value") != null) {
                return (String) lendPurposeMap.get("value");
            }
            return null;
        } catch (Exception e) {
            log.debug("获取用户进件时填写的借款用途异常:{}", uid);
        }
        return null;
    }


    public List<LendUseTypeBo> buildLendPurposeInfo(String banks, String loanLifeToken) {
        List<LendPurpose> lendPurposeList = null;
        if (StringUtils.isNotEmpty(banks)) {
            lendPurposeList = lendEngineFeignClient.getLendPurpose(banks);
            lendV2CacheService.cacheLendUseChannel(loanLifeToken, false);
        }
        if (CollectionUtils.isEmpty(lendPurposeList)) {
            lendPurposeList = configs.getCashLoanProposes();
            lendV2CacheService.cacheLendUseChannel(loanLifeToken, true);
        }
        return lendPurposeList.stream().map(lendPurpose -> {
            Map<String, String> map = Maps.newHashMap();
            map.put(banks, lendPurpose.getKey());
            return LendUseTypeBo.builder()
                    .label(lendPurpose.getLabel())
                    .key(map)
                    .build();
        }).collect(Collectors.toList());
    }


    /**
     * @param businessType 业务类型
     * @return 借款用途描述
     */
    public String getLendPurposeDesc(String businessType) {
        Map<String, String> lendPurposeDescMap = configs.getLendPurposeDescMap();
        if (MapUtils.isEmpty(lendPurposeDescMap)) {
            return null;
        }
        return lendPurposeDescMap.get(businessType);
    }


    /**
     * 针对放款到储蓄卡的BT交易
     *
     * @param assetBankList
     * @param bizType
     * @param banks
     * @param useDebitCardLend
     * @return
     */
    private boolean getBtCardType(List<AssetBank> assetBankList, String bizType, String banks, Boolean useDebitCardLend) {
        if (CollectionUtils.isEmpty(assetBankList)) {
            useDebitCardLend = lendV2CardService.useDebitOnly(bizType, banks);
        } else {
            for (AssetBank assetBank : assetBankList) {
                if (!lendV2CardService.useDebitOnly(bizType, assetBank.getAssetBank())) {
                    useDebitCardLend = false;
                    break;
                }
                useDebitCardLend = true;
            }
        }
        log.info("是否只使用储蓄卡,useDebitCardLend:{}", useDebitCardLend);
        log.info("assetBankList是否为空,assetBankList:{}", assetBankList);
        return useDebitCardLend;
    }


    /**
     * 是否双列展示
     *
     * @param bizType 业务类型
     * @return
     */
    public Boolean buildDoubleColumnTag(String bizType) {
        Boolean doubleColumnTag = false;
        LendUseInfoBo lendUseInfo = configs.getDefaultLendUseInfo();
        if (null != lendUseInfo && MapUtils.isNotEmpty(lendUseInfo.getIsSupportDoubleMap())) {
            doubleColumnTag = lendUseInfo.getIsSupportDoubleMap().get(bizType);
            if (null == doubleColumnTag) {
                doubleColumnTag = false;
            }
        }
        return doubleColumnTag;
    }
}
