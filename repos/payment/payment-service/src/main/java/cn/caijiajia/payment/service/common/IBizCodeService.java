package cn.caijiajia.payment.service.common;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;

import java.util.List;

/**
 * biz_code_config 相关操作
 */
public interface IBizCodeService {

    /**
     * 根据 bizCode 及 bizTypeEnum 查询策略码配置
     *
     * @param bizCode
     * @param bizTypeEnum
     * @return
     */
    List<BizCodeConfig> listEnabled4BizCodeBizType(String bizCode, BizTypeEnum bizTypeEnum);

    /**
     * 根据 thirdPartyChannel 及 bizTypeEnum
     *
     * @param thirdPartyChannel
     * @param bizTypeEnum
     * @return
     */
    List<BizCodeConfig> listEnabled4PayChannelBizType(ThirdPartyChannel thirdPartyChannel, BizTypeEnum bizTypeEnum);

    /**
     * 根据 bizCode 及 bizTypeEnum 查询策略码配置
     *
     * @param bizCode
     * @param bizTypeEnum
     * @return
     */
    List<BizCodeConfig> listEnabled4BizType(String bizCode, BizTypeEnum bizTypeEnum);

    /**
     * 根据 bizCode 查询已启用的策略码配置列表
     *
     * @param bizCode 策略码
     * @return 策略码配置
     */
    List<BizCodeConfig> listBizCodeConfigListEnabledByBizCode(String bizCode);

    /**
     * 判定输入的助贷方是否与配置项匹配
     * 配置项为空或SHKJ，都匹配 SHKJ
     * 配置项为其他，则要求配置项与输入的值一致
     *
     * @param inputCollaborativeEntity 输入的助贷方
     * @param payChannelEnum 渠道
     * @param merchId 商户号
     *
     * @return true/false
     */
    boolean isMatchCollaborativeEntity(String inputCollaborativeEntity, PayChannelEnum payChannelEnum, String merchId);

}
