package cn.caijiajia.channelcore.service.consts;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 协议合并类型
 * @author wuxiaoxing
 * @date 2024/3/27 15:15
 */
@AllArgsConstructor
@Getter
public enum ContractMergeTypeEnum {

    CUSTOM("自定义"),
    ASSET_BANK("资方"),
    ASSET_BANK_CUSTOM("资方和自定义"),
    NONE("不处理"),
    ;
    private String desc;
}
