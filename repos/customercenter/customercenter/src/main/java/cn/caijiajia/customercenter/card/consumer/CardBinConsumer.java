package cn.caijiajia.customercenter.card.consumer;

import cn.caijiajia.customercenter.base.enums.CardTypeEnum;
import cn.caijiajia.customercenter.base.msg.CardBinMsg;
import cn.caijiajia.customercenter.card.bo.BankNameMappingRuleConfig;
import cn.caijiajia.customercenter.card.configuration.CardConfigs;
import cn.caijiajia.customercenter.card.po.CardBin;
import cn.caijiajia.customercenter.card.repository.CardBinRepo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 卡bin 相关消息消费处理
 *
 * @author 黄昊
 * @date 2024/5/6 3:16 PM
 */
@Component
@Slf4j
public class CardBinConsumer {

    @Resource
    private CardBinRepo cardBinRepo;

    @Resource
    private CardConfigs configs;

    /**
     * 接收paymentengine消息插入cardbin信息
     *
     * @param msg 包含卡bin信息的消息对象
     *            msg对象包含银行名称、卡bin、卡类型和卡号长度等信息。
     *            如果任一必填字段为空或无效，将不进行后续处理。
     */
    public void receiveCardBinInfo(@Payload CardBinMsg msg) {

        log.info("接收到CardBinMsg：{}", JSON.toJSONString(msg));
        // 临时开关，新客户中心暂不处理相关业务，后续删除开关
        if (0 == configs.getCardOnlineMsgDealSwitch()) {
            return;
        }
        // 参数校验是否通过
        if (!paramsCheck(msg)) {
            return;
        }

        if (notExistCardBin(msg)) {
            // 同步卡bin信息到系统中
            syncCardBinInfo(msg);
        }
    }

    private boolean paramsCheck(CardBinMsg msg) {
        try {
            // 参数校验
            boolean paramsCheck = StringUtils.isBlank(msg.getBankName())
                    || StringUtils.isBlank(msg.getCardBin())
                    || StringUtils.isBlank(msg.getCardType())
                    || Objects.isNull(msg.getCardNoLength())
                    || msg.getCardNoLength() <= 0;
            if (paramsCheck) {
                log.info("参数校验失败：{}", JSON.toJSONString(msg));
                return false;
            }

            // 检查卡类型是否被支持
            if (!CardTypeEnum.isValid(msg.getCardType())) {
                log.info("不支持该卡类型的cardbin同步：{}", msg.getCardType());
                return false;
            }
        } catch (IllegalArgumentException e) {
            log.error("handle CardBinMsg 失败：{} , msg = {}", e.getMessage(), msg);
        }
        return true;
    }

    /**
     * 同步卡bin信息到数据库。
     * <p>
     * 在保存卡bin信息前，会先清洗银行名称，并尝试从消息中获取银行简称（bankAbbr）作为baofuBankCode。
     * 如果未获取到，则通过银行名称（bankName）来获取。
     * <p>
     * 参数说明：
     * msg - CardBinMsg对象，包含卡bin的详细信息。
     */
    private void syncCardBinInfo(CardBinMsg msg) {
        // 构建CardBin对象并设置基本属性
        CardBin cardBin = new CardBin();
        cardBin.setCardBin(msg.getCardBin());
        cardBin.setLength(msg.getCardNoLength());
        cardBin.setCardType(msg.getCardType());
        cardBin.setCardName(StringUtils.defaultIfBlank(msg.getCardName(), StringUtils.EMPTY));
        cardBin.setUnipayBankCode(msg.getBankCode());
        cardBin.setDataSource("paymentengine");
        cardBin.setSupernetBankCode(msg.getBankName());

        // 清洗银行名称
        String cleanBankName = msg.getBankShortName();
        if (StringUtils.isBlank(cleanBankName)) {
            cleanBankName = getCleanBankName(msg.getBankName());
        }

        // 获取或清洗银行编码
        String baofuBankCode = msg.getBankAbbr();
        if (StringUtils.isBlank(baofuBankCode)) {
            baofuBankCode = getBaofuBankCodeByBankName(cleanBankName);
        }

        // 查询数据库中是否存在对应的总行银行编号，存在插入，不存在则为空
        CardBin supernetBankCardBin = cardBinRepo.findSupernetBankNoByBankName(cleanBankName);
        cardBin.setBankName(cleanBankName);
        cardBin.setBaofuBankCode(baofuBankCode);
        cardBin.setSupernetBankNo(Objects.nonNull(supernetBankCardBin) ? supernetBankCardBin.getSupernetBankNo() : "");

        // 保存卡bin信息到数据库
        cardBinRepo.save(cardBin);
        log.info("同步cardbin信息成功：{}", JSON.toJSONString(cardBin));
    }


    /**
     * 根据银行名称获取宝付银行代码。
     *
     * @param bankName 银行的名称，用于在配置中查找对应的宝付银行代码。
     * @return 返回宝付银行代码
     */
    private String getBaofuBankCodeByBankName(String bankName) {
        Map<String, String> baofuBankCodeMapping = configs.getBaofuBankCodeMapping();
        if (Objects.nonNull(baofuBankCodeMapping)) {
            return baofuBankCodeMapping.get(bankName);
        }
        return null;
    }

    /**
     * 清洗银行名称。
     * 根据配置的规则对输入的银行名称进行清洗，配置包括完全匹配、包含匹配和正则表达式匹配。
     * 如果没有匹配的规则，或者配置不存在，则返回原始的银行名称。
     *
     * @param bankName 需要清洗的银行名称。
     * @return 清洗后的银行名称，如果无法匹配任何规则，则返回原始银行名称。
     */
    private String getCleanBankName(String bankName) {
        try {
            // 尝试根据配置规则清洗银行名称
            BankNameMappingRuleConfig mappingRuleConfig = configs.getBankNameMappingRuleConfig();
            if (Objects.isNull(mappingRuleConfig)) {
                return bankName;
            }
            List<String> rulePriority = mappingRuleConfig.getRulePriority();
            if (CollectionUtils.isEmpty(rulePriority)) {
                return bankName;
            }

            // 遍历规则优先级列表，尝试应用每种规则类型进行匹配和清洗
            for (String ruleType : rulePriority) {
                Map<String, String> mapping = mappingRuleConfig.getRules().get(ruleType);
                if (MapUtils.isEmpty(mapping)) {
                    continue;
                }
                // 分别处理完全匹配、包含匹配和正则表达式匹配规则
                if (Objects.equals("equals", ruleType)
                        && Objects.nonNull(mapping.get(bankName))) {
                    return mapping.get(bankName);
                }
                if (Objects.equals("contains", ruleType)) {
                    for (Map.Entry<String, String> entry : mapping.entrySet()) {
                        if (bankName.contains(entry.getKey())) {
                            return entry.getValue();
                        }
                    }
                }
                if (Objects.equals("regex", ruleType)) {
                    for (Map.Entry<String, String> entry : mapping.entrySet()) {
                        if (bankName.matches(entry.getKey())) {
                            return entry.getValue();
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("清洗失败：{} ，bankName = {} , rule = {}", e.getMessage(), bankName, configs.getBankNameMappingRuleConfig());
        }
        return bankName;
    }


    /**
     * 查询是否存在卡bin
     *
     * @param msg 卡bin信息
     * @return 是否存在卡bin
     */
    private boolean notExistCardBin(CardBinMsg msg) {
        CardBin cardbin = cardBinRepo.getCardBin(msg.getCardBin(), msg.getCardNoLength());
        return Objects.isNull(cardbin);
    }

}
