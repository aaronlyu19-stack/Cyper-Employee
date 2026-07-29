package cn.sunline.cls.base.facility.common;

import cn.sunline.cls.base.facility.config.CommonGrayConfig;
import cn.sunline.cls.base.facility.config.GroupQueryConfig;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 通用灰度判断服务
 *
 * @author zfl
 * @date 2025/4/25 10:57
 */
@Component
public class GrayUtilService {

    @Autowired
    private LoanCoreAppConfig configs;

    public static final String GROUP_QUERY_TERM = "groupQueryTerm";

    public static final String SEND_MESSAGE_LEND_REVERSE = "sendMessageLendReverse";

    public static final String SEND_MESSAGE_SOLD = "sendMessageSold";

    public static final String SEND_MESSAGE_SOLD_PAYOFF = "sendMessageSoldPayoff";

    public static final String SEND_MESSAGE_REBUILD = "sendMessageRebuild";

    public static final String SEND_MESSAGE_ADJUST = "sendMessageAdjust";
    public static final String SEND_MESSAGE_OVER_DUE = "sendMessageOverDue";

    public static final String SEND_MESSAGE_THROW_EXCEPTION = "sendMessageThrowException";

    public static final String CONTRACT_NO_GRAY = "contractNoGray";


    /**
     * 通用灰度开关
     *
     * @param size     集合数量
     * @param grayType 灰度类型
     * @return 灰度结果
     */
    public boolean isGroupQuery(String grayType, Integer size) {
        Map<String, GroupQueryConfig> riskCommonGrayConfigs = configs.getGroupQueryConfig();
        if (MapUtils.isEmpty(riskCommonGrayConfigs) || Objects.isNull(riskCommonGrayConfigs.get(grayType))) {
            return false;
        }
        return riskCommonGrayConfigs.get(grayType).isGray(size);
    }


    /**
     * 通用灰度开关
     *
     * @param size     集合数量
     * @param uid      用户uid
     * @param grayType 灰度类型
     * @return 灰度结果
     */
    public boolean isGroupQuery(String uid, String grayType, Integer size) {
        Map<String, GroupQueryConfig> riskCommonGrayConfigs = configs.getGroupQueryConfig();
        if (MapUtils.isEmpty(riskCommonGrayConfigs) || Objects.isNull(riskCommonGrayConfigs.get(grayType))) {
            return false;
        }
        return riskCommonGrayConfigs.get(grayType).isGray(uid, size);
    }

    /**
     * 通用灰度开关（只要有一个uid命中灰度就命中）
     *
     * @param size     集合数量
     * @param uidList  用户uid列表
     * @param grayType 灰度类型
     * @return 灰度结果
     */
    public boolean isGroupQuery(List<String> uidList, String grayType, Integer size) {
        Map<String, GroupQueryConfig> riskCommonGrayConfigs = configs.getGroupQueryConfig();
        if (MapUtils.isEmpty(riskCommonGrayConfigs) || Objects.isNull(riskCommonGrayConfigs.get(grayType))) {
            return false;
        }
        return riskCommonGrayConfigs.get(grayType).isGray(uidList, size);
    }

    /**
     * 获取拆分集合大小
     *
     * @param grayType 灰度类型
     * @return 拆分集合大小
     */
    public int getSplitSize(String grayType) {
        Map<String, GroupQueryConfig> riskCommonGrayConfigs = configs.getGroupQueryConfig();
        if (MapUtils.isEmpty(riskCommonGrayConfigs) || Objects.isNull(riskCommonGrayConfigs.get(grayType))) {
            return 0;
        }
        return riskCommonGrayConfigs.get(grayType).getSplitSize();
    }

    /**
     * 获取灰度日志开关
     *
     * @param grayType 灰度类型
     * @return 灰度日志开关
     */
    public boolean logCostTime(String grayType) {
        Map<String, GroupQueryConfig> riskCommonGrayConfigs = configs.getGroupQueryConfig();
        if (MapUtils.isEmpty(riskCommonGrayConfigs) || Objects.isNull(riskCommonGrayConfigs.get(grayType))) {
            return false;
        }
        return riskCommonGrayConfigs.get(grayType).isLogCostTime();
    }

    /**
     * 通用灰度开关
     *
     * @param uid      用户uid
     * @param grayType 灰度类型
     * @return 灰度结果
     */
    public boolean isGray(String uid ,String grayType){
        Map<String, CommonGrayConfig> commonGrayConfigMap = configs.getCommonGrayConfigMap();
        if(MapUtils.isEmpty(commonGrayConfigMap) || Objects.isNull(commonGrayConfigMap.get(grayType))){
            return false;
        }
        return commonGrayConfigMap.get(grayType).isGray(uid);
    }

    /**
     * 通用消息开关
     *
     * @param grayType 灰度类型
     * @return 灰度结果
     */
    public boolean showMessage(String grayType){
        Map<String, CommonGrayConfig> commonGrayConfigMap = configs.getCommonGrayConfigMap();
        if(MapUtils.isEmpty(commonGrayConfigMap) || Objects.isNull(commonGrayConfigMap.get(grayType))){
            return false;
        }

        return commonGrayConfigMap.get(grayType).getShowMessage() != null && commonGrayConfigMap.get(grayType).getShowMessage();
    }
}
