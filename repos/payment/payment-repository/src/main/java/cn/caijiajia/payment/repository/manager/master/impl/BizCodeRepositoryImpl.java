package cn.caijiajia.payment.repository.manager.master.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.repository.dto.QueryBizCodeConfigReq;
import cn.caijiajia.payment.repository.dto.TBizCodeConfig;
import cn.caijiajia.payment.repository.dto.TBizCodeConfigExample;
import cn.caijiajia.payment.repository.manager.master.IBizCodeRepository;
import cn.caijiajia.payment.repository.master.TBizCodeConfigMapper;
import cn.caijiajia.payment.util.PayPropertyValidatorRepository;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

/**
 * @author liMingLiang
 * @date 2019-06-17
 */
@Repository
public class BizCodeRepositoryImpl implements IBizCodeRepository {


    @Autowired
    private TBizCodeConfigMapper mapper;

    @Autowired
    private PayPropertyValidatorRepository payPropertyValidatorRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public void save(BizCodeConfig bizCodeConfig) {
        TBizCodeConfig tBizCodeConfig = modelMapper.map(payPropertyValidatorRepository.requireVerified(bizCodeConfig), TBizCodeConfig.class);
        tBizCodeConfig.setExtend(JSON.toJSONString(bizCodeConfig.fetchExtend()));
        tBizCodeConfig.setShareMerchInfos(JSON.toJSONString(bizCodeConfig.fetchShareMerchInfos()));
        mapper.insertSelective(tBizCodeConfig);
    }

    @Override
    public Optional<BizCodeConfig> getOne(String bizCode, PayChannelEnum payChannel, BizTypeEnum bizType,
            Boolean enabled) {

        BizCodeConfig bizCodeConfig = simpleGetOne(bizCode, payChannel, bizType, enabled);
        if (bizCodeConfig == null) {
            return Optional.empty();
        }
        return Optional.of(payPropertyValidatorRepository.requireVerified(bizCodeConfig));
    }

    @Override
    public List<BizCodeConfig> queryBizCodeConfigList(QueryBizCodeConfigReq req) {
        TBizCodeConfigExample example = new TBizCodeConfigExample();
        TBizCodeConfigExample.Criteria criteria = example.createCriteria();
        Optional.ofNullable(req.getBizCode()).filter(StringUtils::isNotEmpty).ifPresent(criteria::andBizCodeEqualTo);
        Optional.ofNullable(req.getBizName()).filter(StringUtils::isNotEmpty).ifPresent(criteria::andBizNameEqualTo);
        Optional.ofNullable(req.getBizCodeList()).filter(CollectionUtils::isNotEmpty).ifPresent(criteria::andBizCodeIn);
        Optional.ofNullable(req.getEnable()).ifPresent(criteria::andEnabledEqualTo);
        Optional.ofNullable(req.getThirdPartyChannel()).map(Enum::name).ifPresent(criteria::andPayChannelEqualTo);
        Optional.ofNullable(req.getBizTypeEnums()).filter(CollectionUtils::isNotEmpty)
                .map(this::mapBizTypeEnumNames)
                .ifPresent(criteria::andChannelBizTypeIn);

        example.setOrderByClause("updated_at desc");

        List<TBizCodeConfig> tBizCodeConfigList = mapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tBizCodeConfigList)) {
            return Lists.newArrayList();
        }

        return tBizCodeConfigList.stream()
                .map(this::mapToBizCodeConfig)
                .collect(Collectors.toList());
    }

    private List<String> mapBizTypeEnumNames(List<BizTypeEnum> bizTypeEnums) {
		return bizTypeEnums.stream().map(BizTypeEnum::name).collect(Collectors.toList());
    }

    @Override
    public List<BizCodeConfig> queryBizCodeConfigListEnabledByBizCode(String bizCode) {
        Args.notBlank(bizCode, "bizCode 不能为空");

        TBizCodeConfigExample example = new TBizCodeConfigExample();
        example.createCriteria()
                .andBizCodeEqualTo(bizCode)
                .andEnabledEqualTo(true);

        List<TBizCodeConfig> tBizCodeConfigList = mapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tBizCodeConfigList)) {
            return Lists.newArrayList();
        }

        return tBizCodeConfigList.stream()
                .map(this::mapToBizCodeConfig)
                .collect(Collectors.toList());
    }

    @Override
    public List<TBizCodeConfig> listEnabled4BizCodeBizType(String bizCode, BizTypeEnum bizTypeEnum) {
        Args.notBlank(bizCode, "bizCode");
        Args.notNull(bizTypeEnum, "bizTypeEnum");

        TBizCodeConfigExample example = new TBizCodeConfigExample();
        example.createCriteria()
                .andBizCodeEqualTo(bizCode)
                .andChannelBizTypeEqualTo(bizTypeEnum.name())
                .andEnabledEqualTo(true);
        List<TBizCodeConfig> tBizCodeConfigs = mapper.selectByExample(example);

        if (CollectionUtils.isEmpty(tBizCodeConfigs)) {
            return Lists.newArrayList();
        }

        return tBizCodeConfigs;
    }

    @Override
    public List<TBizCodeConfig> listEnabled4BizType(String bizCode, BizTypeEnum bizTypeEnum) {
        Args.notNull(bizTypeEnum, "bizTypeEnum");

        TBizCodeConfigExample example = new TBizCodeConfigExample();
        TBizCodeConfigExample.Criteria criteria = example.createCriteria();
        criteria.andChannelBizTypeEqualTo(bizTypeEnum.name())
                .andEnabledEqualTo(true);
        if (!StringUtils.isBlank(bizCode)) {
            criteria.andBizCodeEqualTo(bizCode);
        }
        List<TBizCodeConfig> tBizCodeConfigs = mapper.selectByExample(example);

        if (CollectionUtils.isEmpty(tBizCodeConfigs)) {
            return Lists.newArrayList();
        }
        return tBizCodeConfigs;
    }

    @Override
    public List<BizCodeConfig> queryBizCodeByCode(String bizCode, Boolean enabled) {
        Args.notBlank(bizCode, "bizCode 不能为空");
        TBizCodeConfigExample example = new TBizCodeConfigExample();
        TBizCodeConfigExample.Criteria criteria = example.createCriteria().andBizCodeEqualTo(bizCode);

        if (ObjectUtils.isNotEmpty(enabled)) {
            criteria.andEnabledEqualTo(enabled);
        }

        List<TBizCodeConfig> tBizCodeConfigList = mapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tBizCodeConfigList)) {
            return Lists.newArrayList();
        }

        return tBizCodeConfigList.stream()
                .map(this::mapToBizCodeConfig)
                .collect(Collectors.toList());
    }

    @Override
    public void updateByBizCode(BizCodeConfig bizCodeConfig) {
        Args.notBlank(bizCodeConfig.getBizCode(), "bizCode 不能为空");
        TBizCodeConfigExample example = new TBizCodeConfigExample();
        TBizCodeConfigExample.Criteria criteria = example.createCriteria();
        criteria.andPayChannelEqualTo(bizCodeConfig.getPayChannel().name())
                .andBizCodeEqualTo(bizCodeConfig.getBizCode())
                .andChannelBizTypeEqualTo(bizCodeConfig.getChannelBizType().name());

        TBizCodeConfig tBizCodeConfig = modelMapper.map(bizCodeConfig, TBizCodeConfig.class);
        tBizCodeConfig.setExtend(null);
        tBizCodeConfig.setShareMerchInfos(JSON.toJSONString(bizCodeConfig.fetchShareMerchInfos()));
        tBizCodeConfig.setUpdatedAt(new Date());
        mapper.updateByExampleSelective(tBizCodeConfig, example);
    }

    /**
     * flag=1 表示存在bizCode表
     * flag=2 表示存在副本表
     */
    @Override
    public Map<String, List<String>> queryBizCodeListByInput(QueryBizCodeConfigReq req) {
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<Map<String, Object>> mapList = mapper.queryBizCode(req);
        if (CollectionUtils.isEmpty(mapList)) {
            return Maps.newHashMap();
        }

        List<String> existsTwoTable = new ArrayList<>();
        List<String> existsBizCode = new ArrayList<>();

        mapList.forEach(bizCodeMap -> {
            String bizCode = bizCodeMap.get("bizCode").toString();
            // 如果存在两张表
            if (Long.parseLong(bizCodeMap.get("cnt").toString()) == 2) {
                existsTwoTable.add(bizCode);
            }
            else if (Long.parseLong(bizCodeMap.get("cnt").toString()) == 1) {
                existsBizCode.add(bizCode);
            }
        });

        Map<String, List<String>> bizCodeSummaryMap = Maps.newHashMap();
        bizCodeSummaryMap.put("bothHave", existsTwoTable);
        bizCodeSummaryMap.put("existsBizCode", existsBizCode);

        return bizCodeSummaryMap;
    }

    private BizCodeConfig simpleGetOne(String bizCode, PayChannelEnum payChannel, BizTypeEnum bizType,
            Boolean enabled) {

        Args.notBlank(bizCode, "bizCode 不能为空");
        Args.notNull(bizType, "bizType 不能为空");

        TBizCodeConfigExample example = new TBizCodeConfigExample();
        TBizCodeConfigExample.Criteria criteria = example.createCriteria();
        criteria.andBizCodeEqualTo(bizCode)
                .andChannelBizTypeEqualTo(bizType.name());
        Optional.ofNullable(payChannel).map(Enum::name).ifPresent(criteria::andPayChannelEqualTo);
        Optional.ofNullable(enabled).ifPresent(criteria::andEnabledEqualTo);

        List<TBizCodeConfig> tBizCodeConfigList = mapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tBizCodeConfigList)) {
            return null;
        }
        TBizCodeConfig tBizCodeConfig = tBizCodeConfigList.get(0);
        return mapToBizCodeConfig(tBizCodeConfig);
    }

    private BizCodeConfig mapToBizCodeConfig(TBizCodeConfig tBizCodeConfig) {
        BizCodeConfig bizCodeConfig = modelMapper.map(tBizCodeConfig, BizCodeConfig.class);
        if (StringUtils.isNotEmpty(tBizCodeConfig.getExtend())){
            bizCodeConfig.setExtend(JSON.parseObject(tBizCodeConfig.getExtend(), BizCodeConfig.Extend.class));
        }
        if (StringUtils.isNotEmpty(tBizCodeConfig.getShareMerchInfos())){
            bizCodeConfig.setShareMerchInfos(JSON.parseObject(tBizCodeConfig.getShareMerchInfos(), BizCodeConfig.ShareMerchInfos.class));
        }
        return bizCodeConfig;
    }

    @Override
    public Integer queryBizCodeCnt(QueryBizCodeConfigReq req) {
        return mapper.queryBizCodeCnt(req.getBizCode(), req.getBizName());
    }

    @Override
    public List<BizCodeConfig> fetchMerchantIdInfoOverview(PayChannelEnum payChannel, List<BizTypeEnum> bizTypeList) {
        TBizCodeConfigExample example = new TBizCodeConfigExample();
        TBizCodeConfigExample.Criteria criteria = example.createCriteria();
        if (payChannel != null) {
            criteria.andPayChannelEqualTo(payChannel.name());
        }
        if (CollectionUtils.isNotEmpty(bizTypeList)) {
            criteria.andChannelBizTypeIn(bizTypeList.stream().map(BizTypeEnum::name).collect(Collectors.toList()));
        }
        List<TBizCodeConfig> bizCodeConfigs = mapper.selectMerchantIdInfoByExample(example);
        if (CollectionUtils.isEmpty(bizCodeConfigs)) {
            return Lists.newArrayList();
        }
        return bizCodeConfigs.stream().map(this::mapToBizCodeConfig).collect(Collectors.toList());
    }

    @Override
    public List<BizCodeConfig> selectBizCodeConfigByBizCodeList(List<String> bizCodeList) {
        TBizCodeConfigExample example = new TBizCodeConfigExample();
        TBizCodeConfigExample.Criteria criteria = example.createCriteria();
        if (CollectionUtils.isNotEmpty(bizCodeList)){
            criteria.andBizCodeIn(bizCodeList);
        }
        List<TBizCodeConfig> tBizCodeConfigList = mapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tBizCodeConfigList)){
            return new ArrayList<>();
        }
        return tBizCodeConfigList.stream()
                .map(this::mapToBizCodeConfig)
                .collect(Collectors.toList());
    }

    @Override
    public Page<String> selectBizCode(String bizCode, String bizName,Integer pageNum, Integer pageSize, String sort, String order) {
        if (ObjectUtils.isEmpty(pageNum)){
            pageNum = 1;
        }
        if (ObjectUtils.isEmpty(pageSize)){
            pageSize = 10;
        }
        if (StringUtils.isBlank(sort) || StringUtils.isBlank(order)){
            order = "asc";
            sort = "biz_code";
        }
        Page<String> pageInfo = PageHelper.startPage(pageNum,pageSize);
        mapper.selectBizCode(bizCode,bizName,sort,order);
        return pageInfo;
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void batchInsert(List<BizCodeConfig> bizCodeConfigList) {
        if (CollectionUtils.isEmpty(bizCodeConfigList)){
            return;
        }
        bizCodeConfigList.forEach(bizCodeConfig -> {
            TBizCodeConfig tBizCodeConfig = buildTBizCodeConfig(bizCodeConfig);
            mapper.insertSelective(tBizCodeConfig);
            // 设置id
            bizCodeConfig.setId(tBizCodeConfig.getId());
        });
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void combinationBatchUpdateAddDelete(List<BizCodeConfig> addedBizCodeConfigList, List<BizCodeConfig> deletedBizCodeConfigList, List<BizCodeConfig> updatedBizCodeConfigList) {
        if (CollectionUtils.isNotEmpty(deletedBizCodeConfigList)){
            // 不能物理删除
            deletedBizCodeConfigList.forEach(bizCodeConfig -> {
                TBizCodeConfig tBizCodeConfig = new TBizCodeConfig();
                tBizCodeConfig.setEnabled(false);
                tBizCodeConfig.setId(bizCodeConfig.getId());
                tBizCodeConfig.setUpdatedBy(bizCodeConfig.getUpdatedBy());
                tBizCodeConfig.setUpdatedAt(new Date());
                mapper.updateByPrimaryKeySelective(tBizCodeConfig);
            });
        }
        if (CollectionUtils.isNotEmpty(updatedBizCodeConfigList)){
            updatedBizCodeConfigList.forEach(bizCodeConfig -> {
                TBizCodeConfig tBizCodeConfig = buildTBizCodeConfig(bizCodeConfig);
                tBizCodeConfig.setUpdatedAt(new Date());
                mapper.updateByPrimaryKey(tBizCodeConfig);
            });
        }
        if (CollectionUtils.isNotEmpty(addedBizCodeConfigList)){
            // 单个插入
            addedBizCodeConfigList.forEach(bizCodeConfig -> {
                TBizCodeConfig tBizCodeConfig = buildTBizCodeConfig(bizCodeConfig);
                mapper.insertSelective(tBizCodeConfig);
            });
        }

    }

    @Override
    public BizCodeConfig selectBizCodeConfigById(Long id) {
        Assert.notNull(id,"id不能为空");
        TBizCodeConfig tBizCodeConfig = mapper.selectByPrimaryKey(id);
        if (ObjectUtils.isEmpty(tBizCodeConfig)){
            return null;
        }
        return this.mapToBizCodeConfig(tBizCodeConfig);
    }

    private TBizCodeConfig buildTBizCodeConfig(BizCodeConfig bizCodeConfig){
        TBizCodeConfig tBizCodeConfig = modelMapper.map(payPropertyValidatorRepository.requireVerified(bizCodeConfig), TBizCodeConfig.class);
        tBizCodeConfig.setExtend(JSON.toJSONString(bizCodeConfig.fetchExtend()));
        tBizCodeConfig.setShareMerchInfos(JSON.toJSONString(bizCodeConfig.fetchShareMerchInfos()));
        return tBizCodeConfig;
    }
}
