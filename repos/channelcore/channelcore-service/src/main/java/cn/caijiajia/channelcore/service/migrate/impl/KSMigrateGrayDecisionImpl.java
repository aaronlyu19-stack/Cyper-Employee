package cn.caijiajia.channelcore.service.migrate.impl;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.MigrateUser;
import cn.caijiajia.channelcore.entity.config.ChannelMigrateInterfaceGrayConfig;
import cn.caijiajia.channelcore.enums.InterfaceMigrateScene;
import cn.caijiajia.channelcore.enums.MigrateStatus;
import cn.caijiajia.channelcore.service.migrate.IMigrateGrayDecision;
import cn.caijiajia.channelcore.service.user.UserQueryService;
import cn.caijiajia.channelcore.service.util.RandomGrayDecisionUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 快手迁移灰度决策实现
 *
 * @author liuchenglong
 * @date 2025-06-30 13:38
 */
@Slf4j
@Service
public class KSMigrateGrayDecisionImpl implements IMigrateGrayDecision {

    @Autowired
    private RandomGrayDecisionUtil randomGrayDecisionUtil;
    @Autowired
    private UserQueryService userQueryService;

    @Override
    public List<String> supportChannels() {
        return Arrays.asList(SystemConstant.KSQB_ROUTENAME, SystemConstant.KSJQ_ROUTENAME);
    }

    @Override
    public boolean inGray(String channel, String interfaceCode, String requestBody, ChannelMigrateInterfaceGrayConfig migrateInterfaceGrayConfig) {
        Map<String, ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo> interfaceMap = migrateInterfaceGrayConfig.getInterfaceMap();
        if (MapUtils.isEmpty(interfaceMap) || !interfaceMap.containsKey(interfaceCode)) {
            log.warn("渠道迁移灰度配置，接口列表为空，channel:{}", channel);
            return false;
        }
        ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo interfaceGrayInfo = interfaceMap.get(interfaceCode);
        if (interfaceGrayInfo == null) {
            log.warn("渠道迁移灰度配置，接口灰度配置为空，channel:{}，interfaceCode:{}", channel, interfaceCode);
            return false;
        }
        List<InterfaceMigrateScene> grayScenes = interfaceGrayInfo.getGrayScenes();
        if (CollectionUtils.isEmpty(grayScenes)) {
            log.warn("渠道迁移灰度配置，接口灰度场景为空，channel:{}，interfaceCode:{}", channel, interfaceCode);
            return false;
        }
        String defaultMarkPath = migrateInterfaceGrayConfig.getDefaultMarkPath();
        String defaultMarkExceptedValue = migrateInterfaceGrayConfig.getDefaultMarkExceptedValue();
        Double defaultRandomPercent = migrateInterfaceGrayConfig.getDefaultRandomPercent();
        Double randomPercent = interfaceGrayInfo.getRandomPercent();
        List<String> newUserGrayPrefixes = interfaceGrayInfo.getNewUserGrayPrefixes();
        for (InterfaceMigrateScene grayScene : grayScenes) {
            // 标识灰度，命中灰度，立即返回
            if (Objects.equals(InterfaceMigrateScene.MARK, grayScene)
                    && inGrayByMark(requestBody, defaultMarkPath, defaultMarkExceptedValue, interfaceGrayInfo)) {
                log.info(">>>命中标识灰度，channel:{}，interfaceCode:{}", channel, interfaceCode);
                return true;
            }
            // 用户灰度，命中灰度，立即返回
            if (Objects.equals(InterfaceMigrateScene.USER, grayScene)
                    && inGrayByUser(channel, interfaceCode, requestBody, interfaceGrayInfo)) {
                log.info(">>>命中用户灰度，channel:{}，interfaceCode:{}", channel, interfaceCode);
                return true;
            }
            // 新用户灰度，命中灰度，立即返回
            if (Objects.equals(InterfaceMigrateScene.NEW_USER, grayScene)
                    && isGrayByNewUser(channel, interfaceCode, requestBody, newUserGrayPrefixes)) {
                log.info(">>>命中新用户灰度，channel:{}，interfaceCode:{}", channel, interfaceCode);
                return true;
            }
            // 随机灰度，命中灰度，立即返回
            if (Objects.equals(InterfaceMigrateScene.RANDOM, grayScene)
                    && inGrayByRandom(randomPercent, defaultRandomPercent)) {
                log.info(">>>命中随机数灰度，channel:{}，interfaceCode:{}", channel, interfaceCode);
                return true;
            }
        }
        return false;
    }

    private boolean inGrayByMark(String requestBody, String defaultMarkPath, String defaultMarkExceptedValue,
                                 ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo interfaceGrayInfo) {
        String markPath = interfaceGrayInfo.getMarkPath();
        String markExceptedValue = interfaceGrayInfo.getMarkExceptedValue();
        // 接口对应灰度标记
        if (StringUtils.isNotBlank(markPath)) {
            String markValue = JSONPath.read(requestBody, markPath, String.class);
            return Objects.equals(markValue, markExceptedValue);
        }
        // 渠道默认对应灰度标记
        if (StringUtils.isNotBlank(defaultMarkPath)) {
            String markValue = JSONPath.read(requestBody, defaultMarkPath, String.class);
            return Objects.equals(markValue, defaultMarkExceptedValue);
        }
        return false;
    }

    private boolean inGrayByRandom(Double randomPercent, Double defaultRandomPercent) {
        Double grayRatio = randomPercent == null ? defaultRandomPercent : randomPercent;
        if (grayRatio == null) {
            log.warn("渠道随机数灰度，灰度比例未配置");
            return false;
        }
        return randomGrayDecisionUtil.inGray(grayRatio);
    }

    private boolean inGrayByUser(String channel, String interfaceCode, String requestBody,
                                 @NonNull ChannelMigrateInterfaceGrayConfig.InterfaceGrayInfo interfaceGrayInfo) {
        String applySerial = getApplySerial(requestBody);
        if (StringUtils.isBlank(applySerial)) {
            log.warn("用户灰度未获取到进件流水号，channel:{}，interfaceCode:{}", channel, interfaceCode);
            return false;
        }
        Optional<String> optionalUid = userQueryService.getUid(channel, null, applySerial);
        if (!optionalUid.isPresent()) {
            log.warn("用户灰度未获取到用户ID，channel:{}，interfaceCode:{}", channel, interfaceCode);
            return false;
        }
        String uid = optionalUid.get();
        MigrateUser migrateUser = userQueryService.queryMigrateUser(channel, uid);
        if (migrateUser != null && Objects.equals(migrateUser.getMigrateStatus(), MigrateStatus.MIGRATED.name())) {
            return true;
        }
        if (migrateUser != null
                && Objects.equals(migrateUser.getMigrateStatus(), MigrateStatus.MIGRATING.name())
                && Objects.equals(interfaceGrayInfo.getCanMakeMigrateFailedByUser(), Boolean.TRUE)) {
            // 如果迁移纪录存在，并且是迁移中状态，并且允许用户迁移失败，则将用户迁移纪录更新为迁移失败
            int updateNum = userQueryService.updateMigrateStatusByIdAndStatus(migrateUser.getId(), MigrateStatus.MIGRATING, MigrateStatus.MIGRATE_FAILED);
            String updateMsg = updateNum > 0 ? "操作成功" : "操作失败";
            log.warn("迁移纪录存在，并且是迁移中状态，migrate_user数据置为迁移失败，{} !!! channel:{}，uid:{}", updateMsg, channel, uid);
        }
        return false;
    }

    private boolean isGrayByNewUser(String channel, String interfaceCode, String requestBody, List<String> newUserGrayPrefixes) {
        String idCardNo = JSONPath.read(requestBody, "$.data.basic_info.id_card_no", String.class);
        if (StringUtils.isBlank(idCardNo)) {
            log.warn("用户灰度未获取到身份证，channel:{}，interfaceCode:{}", channel, interfaceCode);
            return false;
        }
        String cuid = MD5Util.md5Hex(idCardNo);
        if (CollectionUtils.isNotEmpty(newUserGrayPrefixes)) {
            // cuid前缀与指定前缀匹配不上，则未命中灰度
            boolean noneMatch = newUserGrayPrefixes.stream().noneMatch(cuid::startsWith);
            if (noneMatch) {
                return false;
            }
        }

        Optional<String> optionalUid = userQueryService.getUid(channel, cuid, null);
        // 查询不到用户，则命中灰度
        return !optionalUid.isPresent();
    }


    /**
     * 获取进件流水号
     *
     * @param requestBody 请求参数
     * @return 进件流水号
     */
    private String getApplySerial(String requestBody) {
        String applySerial = JSONPath.read(requestBody, "$.data.institution_credit_contract_no", String.class);
        if (StringUtils.isBlank(applySerial)) {
            applySerial = JSONPath.read(requestBody, "$.data.institution_credit_apply_no", String.class);
        }
        return applySerial;
    }

}