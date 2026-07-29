package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * 账户网关相关配置
 *
 * @author: wuqingwu
 * @create: 2025/05/14 11:00
 */
@Setter
@Getter
public class AccountPayGwConfig {

    /**
     * 上传文件
     */
    public static final String UPLOAN_FILE = "UPLOAN_FILE";
    /**
     * 首次申请开户
     */
    public static final String APPLY_OPEN_ACCOUNT = "APPLY_OPEN_ACCOUNT";
    /**
     * 查询开户结果
     */
    public static final String QUERY_OPEN_RESULT = "QUERY_OPEN_RESULT";
    /**
     * 二次开户
     */
    public static final String SECOND_OPEN_ACCOUNT = "SECOND_OPEN_ACCOUNT";
    /**
     * 账户验证
     */
    public static final String ACCOUNT_VERIFY = "ACCOUNT_VERIFY";
    /**
     * 更新账户
     */
    public static final String APPLY_UPDATE_ACCOUNT = "APPLY_UPDATE_ACCOUNT";
    /**
     * 查询账户余额
     */
    public static final String QUERY_ACCOUNT_BALANCE = "QUERY_ACCOUNT_BALANCE";
    /**
     * 账户提现
     */
    public static final String ACCOUNT_WITHDRAW = "ACCOUNT_WITHDRAW";
    /**
     * 查询交易结果
     */
    public static final String QUERY_TRANS_RESULT = "QUERY_TRANS_RESULT";
    /**
     * 查询账户交易
     */
    public static final String QUERY_ACCOUNT_TRANS = "QUERY_ACCOUNT_TRANS";
    /**
     * 上传文件
     */
    public static final String FILE_GW_UPLOAD_FILE = "FILE_GW_UPLOAD_FILE";


    /**
     * 渠道配置项
     */
    private Map<ThirdPartyChannel,ChannelConfigInfo> configByChannelMap;


    /**
     * 渠道配置信息
     */
    @Setter
    @Getter
    public static class ChannelConfigInfo {
        private Map<String,PayGwConfig> payGwConfigMap;
    }

    /**
     * 网管配置信息
     */
    @Setter
    @Getter
    public static class PayGwConfig {
        private String appId;
        private String interfaceId;
    }




    /**
     * 获取paygw配置
     * @param thirdPartyChannel 渠道
     * @param scene 场景
     * @return 配置
     */
    public AccountPayGwConfig.PayGwConfig getPayGwConfig(ThirdPartyChannel thirdPartyChannel,String scene){
        return this.configByChannelMap.get(thirdPartyChannel).getPayGwConfigMap().get(scene);
    }
}
