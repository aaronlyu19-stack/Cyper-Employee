package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.dto.manage.PayChannelInfo;
import cn.caijiajia.payment.repository.dto.TPayChannelInfo;
import cn.caijiajia.payment.repository.dto.TPayChannelInfoExample;
import cn.caijiajia.payment.repository.dto.TPayChannelInfoWithBLOBs;
import cn.caijiajia.payment.repository.manager.master.IPayChannelRepository;
import cn.caijiajia.payment.repository.master.TPayChannelInfoMapper;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2019-06-17
 */
@Repository
public class PayChannelRepositoryImpl implements IPayChannelRepository {

    @Autowired
    private TPayChannelInfoMapper mapper;

    @Autowired
    private PayPropertyValidatorRepository payPropertyValidatorRepository;

    @Autowired
    private FieldConverterRepository fieldConverterRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public void save(PayChannelInfo payChannelInfo) {
        TPayChannelInfoWithBLOBs tPayChannelInfo = modelMapper.map(payPropertyValidatorRepository.requireVerified(payChannelInfo), TPayChannelInfoWithBLOBs.class);
        tPayChannelInfo.setCommonArgument(JSON.toJSONString(payChannelInfo.getCommonArgs()));
        tPayChannelInfo.setCustomizedArgument(JSON.toJSONString(payChannelInfo.getCustomizedArgs()));
        tPayChannelInfo.setExtend(new JSONObject().toJSONString());
        mapper.insertSelective(tPayChannelInfo);
    }

    @Override
    public PayChannelInfo safetyGetOne(PayChannelEnum payChannel) {
        PayChannelInfo payChannelInfo = getOne(payChannel);
        return payPropertyValidatorRepository.requireVerified(payChannelInfo);
    }

    @Override
    public List<PayChannelInfo> getPayChannelList(PayChannelEnum payChannel) {
        TPayChannelInfoExample example = new TPayChannelInfoExample();

        example.createCriteria()
                .andEnabledEqualTo(Boolean.TRUE)
                .andChannelBizTypeEqualTo("");

        if (payChannel != null) {
            example.createCriteria().andPayChannelEqualTo(payChannel.name());
        }

        // 只查询渠道基本信息,不包括扩展参数
        List<TPayChannelInfo> payChannelInfoList = mapper.selectByExample(example);
        if (CollectionUtils.isEmpty(payChannelInfoList)) {
            return Lists.newArrayList();
        }

        return payChannelInfoList.stream()
                .map(tPayChannelInfo ->
                    modelMapper.map(tPayChannelInfo, PayChannelInfo.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<PayChannelInfo> getPayChannelListByEnabled(Boolean enabled) {
        TPayChannelInfoExample example = new TPayChannelInfoExample();
        if (ObjectUtils.isNotEmpty(enabled)){
            example.createCriteria().andEnabledEqualTo(enabled);
        }
        List<TPayChannelInfoWithBLOBs> tPayChannelInfoWithBLOBsList = mapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(tPayChannelInfoWithBLOBsList)){
            return new ArrayList<>();
        }

        List<PayChannelInfo> payChannelInfoList = tPayChannelInfoWithBLOBsList.stream().map(tPayChannelInfoWithBLOBs -> {
            PayChannelInfo payChannelInfo = modelMapper.map(tPayChannelInfoWithBLOBs, PayChannelInfo.class);
            return payChannelInfo;
        }).collect(Collectors.toList());

        return payChannelInfoList;
    }


    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    @Override
    public  void combinationBatchUpdateAddDelete(List<PayChannelInfo> addedPayChannelInfoList, List<PayChannelInfo> deletedPayChannelInfoList, List<PayChannelInfo> updatedPayChannelInfoList){
        if (CollectionUtils.isNotEmpty(addedPayChannelInfoList)){
            addedPayChannelInfoList.forEach(payChannelInfo -> {
                TPayChannelInfoWithBLOBs tPayChannelInfoWithBLOBs = modelMapper.map(payChannelInfo,TPayChannelInfoWithBLOBs.class);
                mapper.insertSelective(tPayChannelInfoWithBLOBs);
            });
        }
        if (CollectionUtils.isNotEmpty(updatedPayChannelInfoList)){
            updatedPayChannelInfoList.forEach(payChannelInfo -> {
                TPayChannelInfoWithBLOBs tPayChannelInfoWithBLOBs = modelMapper.map(payChannelInfo,TPayChannelInfoWithBLOBs.class);
                mapper.updateByPrimaryKeySelective(tPayChannelInfoWithBLOBs);
            });
        }
        if (CollectionUtils.isNotEmpty(deletedPayChannelInfoList)){
            List<Long> ids = deletedPayChannelInfoList.stream().map(payChannelInfo -> {
                if (ObjectUtils.isNotEmpty(payChannelInfo.getId())){
                    return payChannelInfo.getId();
                }
                return -1L;
            }).collect(Collectors.toList());
            String updatedBy = deletedPayChannelInfoList.get(0).getUpdatedBy();
            if (StringUtils.isBlank(updatedBy)){
                updatedBy = deletedPayChannelInfoList.get(0).getCreatedBy();
            }
            mapper.batchDeleteById(ids,updatedBy);
        }
    }

    @Override
    public PayChannelInfo selectByPayChannel(String payChannel) {
        TPayChannelInfoExample example = new TPayChannelInfoExample();
        TPayChannelInfoExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotEmpty(payChannel)){
            criteria.andPayChannelEqualTo(payChannel);
        }
        List<TPayChannelInfoWithBLOBs> payChannelInfoList = mapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(payChannelInfoList)){
            return null;
        }
        TPayChannelInfoWithBLOBs tPayChannelInfoWithBLOBs = payChannelInfoList.get(0);
        PayChannelInfo payChannelInfo = modelMapper.map(tPayChannelInfoWithBLOBs, PayChannelInfo.class);
        return payChannelInfo;
    }

    private PayChannelInfo getOne(PayChannelEnum payChannel) {
        Args.notNull(payChannel, "payChannel");

        TPayChannelInfoExample example = new TPayChannelInfoExample();
        example.createCriteria()
                .andPayChannelEqualTo(payChannel.name());
        List<TPayChannelInfoWithBLOBs> payChannelInfoList = mapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(payChannelInfoList)) {
            return null;
        }
        TPayChannelInfoWithBLOBs tPayChannelInfo = payChannelInfoList.get(0);
        PayChannelInfo payChannelInfo = modelMapper.map(tPayChannelInfo, PayChannelInfo.class);
        payChannelInfo.setCommonArgs(fieldConverterRepository.safetyToFieldMap(tPayChannelInfo.getCommonArgument()));
        payChannelInfo.setCustomizedArgs(fieldConverterRepository.safetyToFieldMap(tPayChannelInfo.getCustomizedArgument()));
        return payChannelInfo;
    }
}
