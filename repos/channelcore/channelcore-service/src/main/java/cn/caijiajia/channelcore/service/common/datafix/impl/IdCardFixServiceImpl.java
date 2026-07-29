package cn.caijiajia.channelcore.service.common.datafix.impl;

import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.enums.OcrSupplierEnum;
import cn.caijiajia.channelcore.enums.RepairStatusEnum;
import cn.caijiajia.channelcore.integration.http.feign.creditcore.CreditCoreDelegator;
import cn.caijiajia.channelcore.integration.http.feign.creditcore.IdCardOcrResp;
import cn.caijiajia.channelcore.service.common.datafix.BaseApiDataFixService;
import cn.caijiajia.channelcore.service.common.datafix.IApiDataFixService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.imagedata.common.resp.QueryImageInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <pre>
 * 修复api绑卡流程问题导致的绑卡未签约完成但卡系统已绑定问题
 * 1. 从dp读取需要修复的uid和cardId
 * 2. 判断api未签约,并且在卡系统绑定
 * 3. 检查在贷订单数据校验是否可解绑
 * 4. 调用卡系统解绑接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/10/17
 */
@Slf4j
@Service
public class IdCardFixServiceImpl extends BaseApiDataFixService implements IApiDataFixService {

    @Autowired
    private ImageDataService imageDataService;
    @Autowired
    private CreditCoreDelegator creditCoreDelegator;
    @Autowired
    private ConfigsUtil configsUtil;

    private static final String UID = "uid";
    private static final String CHANNEL = "channel";
    private static final String REGEX = ",";
    private static final String UIDS = "uids";

    @Override
    public String fixType() {
        return "FIX_ID_CARD";
    }

    /**
     * 根据传参配置修复
     * 该方法解析外部数据中的渠道信息，并根据渠道获取信用配置，然后对每个用户ID执行修复操作
     *
     * @param externalData 包含渠道和用户ID等信息的外部数据字符串
     */
    @Override
    public void fixByJob(String externalData) {
        // 解析外部数据为JSON对象
        JSONObject jsonObject = JSON.parseObject(externalData);
        // 从JSON对象中获取渠道字符串
        String channel = jsonObject.getString(CHANNEL);

        // 根据渠道获取渠道配置信息（可能包括灰度配置）
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        // 从渠道配置中获取信用配置
        CreditConfig creditConfig = channelConfig.getCreditConfig();

        // 生成唯一的批次号
        String batchNo = UuidUtil.uuid();

        // 获取JSON对象中的fixData数组
        String uids = jsonObject.getString(UIDS);
        // 将用户ID字符串分割成列表，并对每个用户ID执行修复操作
        Arrays.asList(uids.split(REGEX)).forEach(uid -> {
            // 执行修复操作，参数包括批次号、用户ID、渠道和信用配置
            this.repair(batchNo, uid, channel, creditConfig);
        });
    }

    /**
     * 根据DP修复数据
     * 该方法通过解析外部数据源，获取渠道配置，并基于这些配置异步处理数据修复请求
     *
     * @param externalData 外部数据源，通常为JSON格式，包含修复所需的信息
     */
    @Override
    public void fixByDp(String externalData) {
        // 解析外部数据源为JSON对象
        JSONObject jsonObject = JSON.parseObject(externalData);
        // 从JSON对象中提取渠道信息
        String channel = jsonObject.getString(CHANNEL);

        // 根据渠道信息获取相应的渠道配置，这里可能涉及到灰度配置的获取
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        // 从渠道配置中提取信用配置
        CreditConfig creditConfig = channelConfig.getCreditConfig();

        // 生成一个唯一的批次号，用于跟踪修复过程
        String batchNo = UuidUtil.uuid();

        // 调用父类的异步修复方法，传递外部数据和一个修复逻辑的Lambda表达式
        super.fixAsync(externalData, () -> super.fixFromOssFile(externalData, dataLineMap -> {
            // 从数据行映射中获取用户ID
            final String uid = dataLineMap.get(UID);
            // 调用修复方法，传递批次号、用户ID、渠道信息和信用配置
            this.repair(batchNo, uid, channel, creditConfig);
        }));
    }

    /**
     * 修复数据并保存修复记录
     *
     * @param batchNo 批次号
     * @param uid 用户ID
     * @param channel 渠道
     * @param creditConfig 资产车间配置
     */
    private void repair(String batchNo, String uid, String channel, CreditConfig creditConfig) {
        List<QueryImageInfoResp> queryImageInfoResps = imageDataService.queryIdCardImageInfo(uid);
        if (CollectionUtils.isEmpty(queryImageInfoResps)) {
            log.warn("idCardRepair 忽略，未查询到身份证图片， uid {} ", uid);
            saveRepairRecord(batchNo, uid, channel, RepairStatusEnum.IGNORE.name(), "未查询到身份证图片，忽略", fixType());
            return;
        }

        //获取身份证正反面
        QueryImageInfoResp front = null;
        QueryImageInfoResp back = null;
        for (QueryImageInfoResp queryImageInfoResp : queryImageInfoResps) {
            if (ImageTypeEnum.IDCARD_FRONT.name().equals(queryImageInfoResp.getImgType())) {
                front = queryImageInfoResp;
            }

            if (ImageTypeEnum.IDCARD_BACK.name().equals(queryImageInfoResp.getImgType())) {
                back = queryImageInfoResp;
            }
        }

        if (Objects.isNull(front) || Objects.isNull(back)) {
            log.warn("idCardRepair 忽略，未查询到身份证正反面， uid {} ", uid);
            saveRepairRecord(batchNo, uid, channel, RepairStatusEnum.IGNORE.name(), "未查询到身份证正反面，忽略", fixType());
            return;
        }

        String supplier = creditConfig.getSupplier();
        String creditCoreTokenId = creditConfig.getCreditCoreTokenId();
        //调用资信OCR识别
        IdCardOcrResp idCardOcrResp = creditCoreDelegator.idCardFrontOcr(uid, creditCoreTokenId, OcrSupplierEnum.valueFrom(supplier).name(), back.getImgBase64());

        //使用反面识别出身份证号，则调换推送
        if (Objects.nonNull(idCardOcrResp) && StringUtils.isNotBlank(idCardOcrResp.getCardId())) {
            Map<String, String> idCardImages = Maps.newHashMap();
            idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), back.getImgBase64());
            idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), front.getImgBase64());
            try {
                imageDataService.saveBatchImg(uid, channel, null, idCardImages);
                saveRepairRecord(batchNo, uid, channel, RepairStatusEnum.SUCCESS.name(), "成功", fixType());
            } catch (Exception e) {
                String desc = String.format("保存身份证正反面失败，%S", StringUtils.substring(e.getMessage(), 0, 500));
                log.warn("idCardRepair {}，uid {}", desc, uid);
                saveRepairRecord(batchNo, uid, channel, RepairStatusEnum.FAIL.name(), desc, fixType());
            }
        } else {
            log.warn("idCardRepair 忽略，身份证识别不出信息，uid {} ", uid);
            saveRepairRecord(batchNo, uid, channel, RepairStatusEnum.IGNORE.name(), "身份证识别不出信息，忽略", fixType());
        }
    }

}
