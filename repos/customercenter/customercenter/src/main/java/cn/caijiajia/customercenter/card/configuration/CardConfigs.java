package cn.caijiajia.customercenter.card.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.customercenter.card.bo.BankNameMappingRuleConfig;
import lombok.Getter;
import org.apache.commons.compress.utils.Lists;

import java.util.List;
import java.util.Map;

@AppConf
@Getter
public class CardConfigs {

    /**
     * 卡bin长度限制配置
     */
    @ConfElement(name = "customercenter_card_bin_length_limit")
    private Integer cardBinLengthLimit = 10;

    /**
     * 账户数据清除白名单
     */
    @ConfElement(name = "testbeacon_account_cleaning_list")
    private List<String> safeIdList = Lists.newArrayList();

    /**
     * 银行名称映射规则
     */
    @ConfElement(name = "customercenter_bank_name_mapping_rule_config")
    private BankNameMappingRuleConfig bankNameMappingRuleConfig;

    /**
     * baofu银行code配置
     */
    @ConfElement(name = "customercenter_baofu_bank_code_mapping")
    private Map<String, String> baofuBankCodeMapping;

    /**
     * 客户中心卡业务上线消息处理开关，后续删除掉
     */
    @ConfElement(name = "customercenter_card_online_msg_deal")
    private Integer cardOnlineMsgDealSwitch = 0;

    /**
     * 客户中心接收个保法消息处理删除卡信息消息开关，后续删除掉
     */
    @ConfElement(name = "customercenter_deal_delete_card_msg_deal")
    private Integer dealDeleteCardMsgSwitch = 0;

    /**
     * 客户中心接收注销消息处理删除卡信息消息开关，后续删除掉
     */
    @ConfElement(name = "customercenter_receive_user_close_msg_deal")
    private Integer receiveUserCloseMsgSwitch = 0;

    /**
     * 客户中心迁移 卡输入项比对开关，后续删除掉
     */
    @ConfElement(name = "customercenter_cards_input_item_compare")
    private Integer cardsInputItemCompareSwitch = 0;

    /**
     * 卡归属过滤开关
     * 1: 开启过滤(已实名用户只返回本人卡)
     * 0: 关闭过滤(返回所有卡,保持旧逻辑)
     * 默认值: 1 (开启)
     */
    @ConfElement(name = "customercenter_card_owner_filter_switch")
    private Integer cardOwnerFilterSwitch = 1;
}
