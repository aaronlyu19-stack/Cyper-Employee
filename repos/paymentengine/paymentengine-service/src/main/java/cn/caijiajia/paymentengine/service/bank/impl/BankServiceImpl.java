package cn.caijiajia.paymentengine.service.bank.impl;

import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.business.starter.client.BizConfigClient;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.BankTypeEnum;
import cn.caijiajia.paymentengine.common.request.BankInfoQueryReq;
import cn.caijiajia.paymentengine.domain.bizmeta.MBankBaseInfo;
import cn.caijiajia.paymentengine.domain.bo.bank.BankInfoBo;
import cn.caijiajia.paymentengine.feign.impl.BankGateWayFeignClient;
import cn.caijiajia.paymentengine.service.bank.IBankService;
import cn.caijiajia.paymentengine.service.common.ICommonService;
import cn.caijiajia.paymentengine.util.ConvertUtils;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.compress.utils.Sets;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/5/9 16:52
 **/
@Service
@Slf4j
public class BankServiceImpl implements IBankService {

    @Resource(name = "paymentengine")
    private RedisClient redisClient;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private BankGateWayFeignClient bankGateWayFeignClient;

    @Autowired
    private ICommonService commonService;

    @Autowired
    private BizConfigClient bizConfigClient;

    @Override
    public List<BankInfoBo> queryBankInfo(BankInfoQueryReq bankInfoReq) {

        //业务配置元数据(自带缓存）
        List<BankInfoBo> bankMetaDataList = fetchMBankBaseInfoMetaData();

        //从业务配置元数据查询数禾默认支持的17家银行列表详细信息

        //查询下游资金方渠道的支持银行列表
        Set<String> bankNameSet = queryBankNameFromChannel(bankInfoReq.getBankType(), bankInfoReq.getAssetBank(), bankInfoReq.getAssetId());

        //补充完善银行基本信息（轻重资产逻辑有所不同）
        List<BankInfoBo> supportedBankInfoList = fetchSupportedBankInfoList(bankInfoReq.assetBank, bankInfoReq.assetId, bankNameSet, bankMetaDataList);

        //根据银行名称去除重复的银行
        supportedBankInfoList = supportedBankInfoList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(()
                -> new TreeSet<>(Comparator.comparing(BankInfoBo::getBankName))), ArrayList::new));

        return supportedBankInfoList;
    }

    /**
     * 查询业务配置元数据中所有的银行基本信息
     *
     * @param
     * @return 全部业务配置元数据列表
     */
    private List<BankInfoBo> fetchMBankBaseInfoMetaData() {
        List<MBankBaseInfo> mBankBaseInfoList = null;
        try {
            mBankBaseInfoList = bizConfigClient.getConfigList(MBankBaseInfo.class);
            log.debug(String.format("银行基本信息业务配置元数据：%s", JSON.toJSONString(mBankBaseInfoList)));
            if (redisClient.get(CommonConst.REDIS_KEY_DEFAULT_M_BANK_BASE_INFO_META_DATE) == null) {
                String defaultMBankInfo = JSON.toJSONString(filterDefaultMBankBaseInfo(mBankBaseInfoList));
                redisClient.getRedisOps().opsForValue().set(CommonConst.REDIS_KEY_DEFAULT_M_BANK_BASE_INFO_META_DATE, defaultMBankInfo, 28, TimeUnit.MINUTES);
            }
        } catch (CjjServerException se) {
            String defaultMBankBaseInfo = redisClient.get(CommonConst.REDIS_KEY_DEFAULT_M_BANK_BASE_INFO_META_DATE);
            mBankBaseInfoList = JSONArray.parseArray(defaultMBankBaseInfo, MBankBaseInfo.class);
        }
        List<BankInfoBo> bankInfoBoList = ConvertUtils.convertByMapper(mBankBaseInfoList, BankInfoBo.class, modelMapper);
        return bankInfoBoList;
    }

    /**
     * 查询渠道方（资金方）支持的银行列表
     *
     * @param bankType  查询银行列表
     *                  * @see cn.caijiajia.paymentengine.common.enums.BankTypeEnum
     * @param assetBank 资金方
     * @param assetId   资金包
     * @return 支持的银行名称集合
     */
    private Set<String> queryBankNameFromChannel(String bankType, String assetBank, String assetId) {
        if(StringUtils.isBlank(assetBank) || BankEnum.SELF.name().equals(assetBank)){
            return Collections.emptySet();
        }
        Set<String> supportedBankNameSet = null;
        BankTypeEnum bankTypeEnum = BankTypeEnum.valueOf(bankType);
        switch (bankTypeEnum) {
            case FundOrShuHeBindCardSupportedBank:
                List<QuerySupportBankResp.SupportBank> supportBankList = bankGateWayFeignClient.querySupportBank(assetBank, assetId);
                supportedBankNameSet = (supportBankList == null) ? Sets.newHashSet()
                        : supportBankList.stream().map(QuerySupportBankResp.SupportBank::getBankName).collect(Collectors.toSet());
                break;
            case BfbOneClickBindCardSupportedBank:
                break;
            default:
                break;
        }
        return supportedBankNameSet;
    }

    /**
     * 聚合组装支持的银行列表详细信息
     *
     * @param assetBank
     * @param assetId
     * @param bankNameSet  支持的银行名称集合，可以为空
     * @param bankInfoList 业务元数据配置的银行信息
     * @return 满足条件的业务配置元数据完整信息
     */
    private List<BankInfoBo> fetchSupportedBankInfoList(String assetBank, String assetId,
                                                        Set<String> bankNameSet, List<BankInfoBo> bankInfoList) {

        //数禾支持的默认银行列表
        List<BankInfoBo> defaultBankInfoList = bankInfoList.stream()
                .filter(bankInfoBo -> BooleanUtils.isTrue(Boolean.valueOf(bankInfoBo.getDefaultSupported())))
                .collect(Collectors.toList());

        //渠道方没有查询到支持的银行信息，则使用数禾支持的17家银行列表进行默认兜底
        if (ObjectUtils.isEmpty(bankNameSet) || bankNameSet.size() == 0) {
            return defaultBankInfoList;
        }

        List<BankInfoBo> resultBankInfoList = null;
        //如果是轻资产，则应该以资方返回的银行列表为准进行组装
        if (commonService.isLightAsset(assetBank, assetId)) {
            resultBankInfoList = unionBankInfo(bankNameSet, bankInfoList);
        } else {
            //如果是重资产，聚合渠道方支持的业务配置元数据（交集，不超过17家）
            resultBankInfoList = joinBankInfo(bankNameSet, bankInfoList);
        }
        return (resultBankInfoList == null || resultBankInfoList.size() == 0) ? defaultBankInfoList : resultBankInfoList;
    }


    /**
     * 交集方法查询支持的银行列表详细信息
     *
     * @param bankNameSet    渠道方支持的银行名称集合
     * @param bankInfoBoList 业务元数据配置的银行信息
     * @return 满足条件的业务配置元数据完整信息
     */
    private List<BankInfoBo> joinBankInfo(Set<String> bankNameSet, List<BankInfoBo> bankInfoBoList) {
        List<BankInfoBo> supportedBankList = bankInfoBoList.stream()
                .filter(bankInfoBo -> BooleanUtils.isTrue(Boolean.valueOf(bankInfoBo.getDefaultSupported())))
                .filter(bankInfoBo -> bankNameSet.contains(bankInfoBo.getBankName())
                        || bankNameSet.contains(bankInfoBo.getBankShortName())
                        || isIntersect(bankNameSet, bankInfoBo.getBankAlias()))
                .collect(Collectors.toList());
        return supportedBankList;
    }

    /**
     * 并集方法查询支持的银行列表详细信息
     *
     * @param bankNameSet  渠道方支持的银行名称集合
     * @param bankInfoList 业务元数据配置的银行信息
     * @return 满足条件的业务配置元数据完整信息
     */
    private List<BankInfoBo> unionBankInfo(Set<String> bankNameSet, List<BankInfoBo> bankInfoList) {
        Map<String, BankInfoBo> bankInfoMapByFullName = bankInfoList.stream()
                .collect(Collectors.toMap(BankInfoBo::getBankName, Function.identity()));

        Map<String, BankInfoBo> bankInfoMapByShortName = bankInfoList.stream()
                .collect(Collectors.toMap(BankInfoBo::getBankShortName, Function.identity()));

        List<BankInfoBo> supportedBankInfoList = Lists.newArrayList();

        bankNameSet.forEach(bankName -> {
            BankInfoBo filteredBankInfo = bankInfoMapByFullName.get(bankName);

            BankInfoBo supportedBankInfo = filteredBankInfo != null ? filteredBankInfo
                    : (bankInfoMapByShortName.get(bankName) != null ? bankInfoMapByShortName.get(bankName)
                    : filterBankInfoByAlias(bankName, bankInfoList));
            if (supportedBankInfo == null) {
                supportedBankInfo = BankInfoBo.builder().bankName(bankName).bankShortName(bankName).build();
            }
            supportedBankInfoList.add(supportedBankInfo);
        });
        return supportedBankInfoList;
    }

    /**
     * 查询数禾默认支持的17家银行列表详细信息
     *
     * @param mBankBaseInfoList 业务元数据配置的银行信息
     * @return 满足条件的业务配置元数据完整信息
     */
    private List<MBankBaseInfo> filterDefaultMBankBaseInfo(List<MBankBaseInfo> mBankBaseInfoList) {
        List<MBankBaseInfo> defaultBankInfoList = mBankBaseInfoList.stream()
                .filter(bankBaseInfo -> BooleanUtils.isTrue(Boolean.valueOf(bankBaseInfo.getDefaultSupported())))
                .collect(Collectors.toList());
        return defaultBankInfoList;
    }


    private BankInfoBo filterBankInfoByAlias(String bankName, List<BankInfoBo> bankInfoBoList) {
        List<BankInfoBo> result = bankInfoBoList.stream()
                .filter(bankInfoItem -> bankInfoItem.getBankAlias().contains(bankName))
                .collect(Collectors.toList());
        return (result != null) ? (result.size() == 0 ? null : result.get(0)) : null;
    }

    /**
     * 判断一个 Set 和 List 是否存在交集
     */
    public boolean isIntersect(Set<String> set, List<String> list) {
        Set targetSet = new HashSet(list);
        Set resultSet = new HashSet();
        resultSet.addAll(set);
        resultSet.retainAll(targetSet);
        return resultSet.size() > 0;
    }


}
