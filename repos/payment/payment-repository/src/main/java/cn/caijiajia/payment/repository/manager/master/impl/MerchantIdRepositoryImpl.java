package cn.caijiajia.payment.repository.manager.master.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.util.Assert;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.dto.TMerchantIdInfoExample;
import cn.caijiajia.payment.repository.dto.TMerchantIdInfoWithBLOBs;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.master.TMerchantIdInfoMapper;
import cn.caijiajia.payment.util.FieldConverterRepository;
import cn.caijiajia.payment.util.PayPropertyValidatorRepository;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;

/**
 * @author liMingLiang
 * @date 2019-06-17
 */
@Repository
public class MerchantIdRepositoryImpl implements IMerchantIdRepository {

    @Autowired
    private TMerchantIdInfoMapper mapper;

    @Autowired
    private PayPropertyValidatorRepository payPropertyValidatorRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private FieldConverterRepository fieldConverterRepository;

    @Override
    public void save(MerchantIdInfo merchantIdInfo) {
        TMerchantIdInfoWithBLOBs tMerchantIdInfo = modelMapper.map(payPropertyValidatorRepository.requireVerified(merchantIdInfo), TMerchantIdInfoWithBLOBs.class);
        tMerchantIdInfo.setMerchantConfig(JSON.toJSONString(merchantIdInfo.getFieldMap()));
        // todo-gzz: 加密字段
        tMerchantIdInfo.setMerchantConfigEncrypt(JSON.toJSONString(merchantIdInfo.getFieldMapEncrypt()));
        tMerchantIdInfo.setCondition(new JSONObject().toJSONString());
        tMerchantIdInfo.setExtend(new JSONObject().toJSONString());
        mapper.insertSelective(tMerchantIdInfo);
    }

    @Override
    public void update(MerchantIdInfo merchantIdInfo) {
        TMerchantIdInfoWithBLOBs tMerchantIdInfo = modelMapper.map(payPropertyValidatorRepository.requireVerified(merchantIdInfo), TMerchantIdInfoWithBLOBs.class);
        tMerchantIdInfo.setMerchantConfig(JSON.toJSONString(merchantIdInfo.getFieldMap()));
        // todo-gzz: 加密字段
        tMerchantIdInfo.setMerchantConfigEncrypt(JSON.toJSONString(merchantIdInfo.getFieldMapEncrypt()));
        TMerchantIdInfoExample example = new TMerchantIdInfoExample();
        example.createCriteria()
                .andPayChannelEqualTo(tMerchantIdInfo.getPayChannel())
                .andMerchantIdEqualTo(tMerchantIdInfo.getMerchantId());

        mapper.updateByExampleSelective(tMerchantIdInfo, example);
    }

    @Override
    public MerchantIdInfo safetyGetOne(PayChannelEnum payChannel, String merchantId) {
        MerchantIdInfo merchantIdInfo = getOne(payChannel, merchantId);
        return payPropertyValidatorRepository.requireVerified(merchantIdInfo);
    }

    @Override
    public List<MerchantIdInfo> getByPayChannel(PayChannelEnum payChannel) {
        TMerchantIdInfoExample example = new TMerchantIdInfoExample();
        if (payChannel != null) {
            example.createCriteria().andPayChannelEqualTo(payChannel.name());
        }
        example.setOrderByClause("updated_at desc");

        List<TMerchantIdInfoWithBLOBs> tMerchantIdInfoList = mapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(tMerchantIdInfoList)) {
            return Lists.newArrayList();
        }

        return tMerchantIdInfoList.stream().map(tMerchantIdInfo -> {
            MerchantIdInfo merchantIdInfo = modelMapper.map(tMerchantIdInfo, MerchantIdInfo.class);
            merchantIdInfo.setFieldMap(fieldConverterRepository.toFieldMap(tMerchantIdInfo.getMerchantConfig()));

            // todo-gzz: 加密配置字段
            if (!StringUtils.isBlank(tMerchantIdInfo.getMerchantConfigEncrypt())) {
                merchantIdInfo.setFieldMapEncrypt(fieldConverterRepository.toFieldMap(tMerchantIdInfo.getMerchantConfigEncrypt()));
            }

            return merchantIdInfo;
        }).collect(Collectors.toList());
    }

    @Override
    public MerchantIdInfo getOne(PayChannelEnum payChannel, String merchantId) {
        Args.notBlank(merchantId, "merchantId 不能为空");
        Args.notNull(payChannel, "payChannel 不能为空");

        TMerchantIdInfoExample example = new TMerchantIdInfoExample();
        example.createCriteria()
                .andPayChannelEqualTo(payChannel.name())
                .andMerchantIdEqualTo(merchantId);
        List<TMerchantIdInfoWithBLOBs> tMerchantIdInfoList = mapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(tMerchantIdInfoList)) {
            return null;
        }
        TMerchantIdInfoWithBLOBs tMerchantIdInfo = tMerchantIdInfoList.get(0);
        MerchantIdInfo merchantIdInfo = modelMapper.map(tMerchantIdInfo, MerchantIdInfo.class);
        merchantIdInfo.setFieldMap(fieldConverterRepository.toFieldMap(tMerchantIdInfo.getMerchantConfig()));
        // todo-gzz: 加密配置字段
        if (!StringUtils.isBlank(tMerchantIdInfo.getMerchantConfigEncrypt())) {
            merchantIdInfo.setFieldMapEncrypt(fieldConverterRepository.toFieldMap(tMerchantIdInfo.getMerchantConfigEncrypt()));
        }
        return merchantIdInfo;
    }

    @Override
    public List<MerchantIdInfo> listEnableChannelMerchId(PayChannelEnum payChannel, List<String> merchantIdList) {
        Args.notEmpty(merchantIdList, "merchantIdList");
        Args.notNull(payChannel, "payChannel");

        TMerchantIdInfoExample example = new TMerchantIdInfoExample();
        example.createCriteria()
                .andPayChannelEqualTo(payChannel.name())
                .andMerchantIdIn(merchantIdList);
        List<TMerchantIdInfoWithBLOBs> tMerchantIdInfoList = mapper.selectByExampleWithBLOBs(example);

        if (CollectionUtils.isEmpty(tMerchantIdInfoList)) {
            return null;
        }
        List<MerchantIdInfo> merchantIdInfoList = tMerchantIdInfoList.stream()
                .map(tMerchantIdInfoWithBLOBs -> {
                    MerchantIdInfo merchantIdInfo = modelMapper.map(tMerchantIdInfoWithBLOBs, MerchantIdInfo.class);
                    return merchantIdInfo;
                })
                .collect(Collectors.toList());
        return merchantIdInfoList;
    }

    @Override
    public List<MerchantIdInfo> listSimpleChannelMerchId(List<String> merchantIdList) {
        Args.notEmpty(merchantIdList, "merchantIdList");

        TMerchantIdInfoExample example = new TMerchantIdInfoExample();
        example.createCriteria().andMerchantIdIn(merchantIdList);
        List<TMerchantIdInfoWithBLOBs> tMerchantIdInfoList = mapper.selectByExampleWithBLOBs(example);

        if (CollectionUtils.isEmpty(tMerchantIdInfoList)) {
            return Collections.emptyList();
        }

        return tMerchantIdInfoList.stream()
                .map(tMerchantIdInfoWithBLOBs -> MerchantIdInfo.builder()
                        .merchantId(tMerchantIdInfoWithBLOBs.getMerchantId())
                        .merchantSubject(tMerchantIdInfoWithBLOBs.getMerchantSubject())
                        .build()
                )
                .collect(Collectors.toList());
    }

    @Override
    public List<MerchantIdInfo> getEnabledMerchantIdInfoList(String payChannel, Boolean enabled,String merchantSubject) {
        TMerchantIdInfoExample example = new TMerchantIdInfoExample();
        TMerchantIdInfoExample.Criteria criteria = example.createCriteria();
        if (ObjectUtils.isNotEmpty(enabled)){
            criteria.andEnabledEqualTo(enabled);
        }
        if (StringUtils.isNotEmpty(payChannel)){
            criteria.andPayChannelEqualTo(payChannel);
        }
        if (StringUtils.isNotEmpty(merchantSubject)){
            criteria.andMerchantSubjectEqualTo(merchantSubject);
        }
        List<TMerchantIdInfoWithBLOBs> tMerchantIdInfoWithBLOBsList = mapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(tMerchantIdInfoWithBLOBsList)){
            return new ArrayList<>();
        }
        List<MerchantIdInfo> merchantIdInfoList = tMerchantIdInfoWithBLOBsList.stream().map(tMerchantIdInfoWithBLOBs -> {
            MerchantIdInfo merchantIdInfo = modelMapper.map(tMerchantIdInfoWithBLOBs, MerchantIdInfo.class);
            return merchantIdInfo;
        }).collect(Collectors.toList());
        return merchantIdInfoList;
    }

    @Override
    public List<MerchantIdInfo> getEnabledMerchantIdInfoList(String payChannel, Boolean enabled, String merchantSubject, String sort, String order) {
        TMerchantIdInfoExample example = new TMerchantIdInfoExample();
        TMerchantIdInfoExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isBlank(sort)){
            sort = "pay_channel";
        }
        if (StringUtils.isBlank(order)){
            order = "asc";
        }
        example.setOrderByClause(sort + " " + order + ",updated_at desc");
        if (ObjectUtils.isNotEmpty(enabled)){
            criteria.andEnabledEqualTo(enabled);
        }
        if (StringUtils.isNotEmpty(payChannel)){
            criteria.andPayChannelEqualTo(payChannel);
        }
        if (StringUtils.isNotEmpty(merchantSubject)){
            criteria.andMerchantSubjectEqualTo(merchantSubject);
        }
        List<TMerchantIdInfoWithBLOBs> tMerchantIdInfoWithBLOBsList = mapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(tMerchantIdInfoWithBLOBsList)){
            return new ArrayList<>();
        }
        List<MerchantIdInfo> merchantIdInfoList = tMerchantIdInfoWithBLOBsList.stream().map(tMerchantIdInfoWithBLOBs -> {
            MerchantIdInfo merchantIdInfo = modelMapper.map(tMerchantIdInfoWithBLOBs, MerchantIdInfo.class);
            return merchantIdInfo;
        }).collect(Collectors.toList());
        return merchantIdInfoList;
    }

    @Override
    public MerchantIdInfo getByPayChannelAndMerchantId(String payChannel, String merchantId) {
        Args.notBlank(merchantId, "merchantId 不能为空");
        Args.notBlank(payChannel, "payChannel 不能为空");
        TMerchantIdInfoExample example = new TMerchantIdInfoExample();
        example.createCriteria()
                .andPayChannelEqualTo(payChannel)
                .andMerchantIdEqualTo(merchantId);
        List<TMerchantIdInfoWithBLOBs> tMerchantIdInfoList = mapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(tMerchantIdInfoList)) {
            return null;
        }
        TMerchantIdInfoWithBLOBs tMerchantIdInfoWithBLOBs = tMerchantIdInfoList.get(0);
        MerchantIdInfo merchantIdInfo = modelMapper.map(tMerchantIdInfoWithBLOBs, MerchantIdInfo.class);
        merchantIdInfo.setFieldMap(fieldConverterRepository.toFieldMap(tMerchantIdInfoWithBLOBs.getMerchantConfig()));
        if (!StringUtils.isBlank(tMerchantIdInfoWithBLOBs.getMerchantConfigEncrypt())) {
            merchantIdInfo.setFieldMapEncrypt(fieldConverterRepository.toFieldMap(tMerchantIdInfoWithBLOBs.getMerchantConfigEncrypt()));
        }
        return merchantIdInfo;
    }

    @Override
    public int insertBySelective(MerchantIdInfo merchantIdInfo) {
        if (StringUtils.isBlank(merchantIdInfo.getCondition())){
            // 数据库中 condition 不能为空
            merchantIdInfo.setCondition("{}");
        }
        if (ObjectUtils.isEmpty(merchantIdInfo.getFieldMap())){
            // 约束 fieldMap 不能为空,fieldMap的值最终会转为 merchantConfig 字段的值，这里为了
            // 适配以前的检查，fieldMap 目前无意义，待废弃
            merchantIdInfo.setFieldMap(new HashMap<>());
        }
        payPropertyValidatorRepository.validate(merchantIdInfo);
        TMerchantIdInfoWithBLOBs tMerchantIdInfoWithBLOBs = modelMapper.map(merchantIdInfo,TMerchantIdInfoWithBLOBs.class);
        return  mapper.insertSelective(tMerchantIdInfoWithBLOBs);
    }

    @Override
    public int updateByPrimaryKeyWithBLOBs(MerchantIdInfo merchantIdInfo) {
        if (ObjectUtils.isEmpty(merchantIdInfo.getFieldMap())){
            // 约束 fieldMap 不能为空,fieldMap的值最终会转为 merchantConfig 字段的值，这里为了
            // 适配以前的检查，fieldMap 目前无意义，待废弃
            merchantIdInfo.setFieldMap(new HashMap<>());
        }
        if (StringUtils.isBlank(merchantIdInfo.getCondition())){
            // 数据库中 condition 不能为空
            merchantIdInfo.setCondition("{}");
        }
        payPropertyValidatorRepository.validate(merchantIdInfo);
        TMerchantIdInfoWithBLOBs tMerchantIdInfoWithBLOBs = modelMapper.map(merchantIdInfo,TMerchantIdInfoWithBLOBs.class);
        return  mapper.updateByPrimaryKeyWithBLOBs(tMerchantIdInfoWithBLOBs);
    }

    @Override
    public MerchantIdInfo selectByMerchantId(String merchantId) {
        Assert.hasText(merchantId,"merchantId不能为空");
        TMerchantIdInfoExample example = new TMerchantIdInfoExample();
        example.createCriteria()
                .andMerchantIdEqualTo(merchantId);
        List<TMerchantIdInfoWithBLOBs> tMerchantIdInfoList = mapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(tMerchantIdInfoList)) {
            return null;
        }
        TMerchantIdInfoWithBLOBs tMerchantIdInfoWithBLOBs = tMerchantIdInfoList.get(0);
        MerchantIdInfo merchantIdInfo = modelMapper.map(tMerchantIdInfoWithBLOBs, MerchantIdInfo.class);
        merchantIdInfo.setFieldMap(fieldConverterRepository.toFieldMap(tMerchantIdInfoWithBLOBs.getMerchantConfig()));
        if (!StringUtils.isBlank(tMerchantIdInfoWithBLOBs.getMerchantConfigEncrypt())) {
            merchantIdInfo.setFieldMapEncrypt(fieldConverterRepository.toFieldMap(tMerchantIdInfoWithBLOBs.getMerchantConfigEncrypt()));
        }
        return merchantIdInfo;
    }
}
