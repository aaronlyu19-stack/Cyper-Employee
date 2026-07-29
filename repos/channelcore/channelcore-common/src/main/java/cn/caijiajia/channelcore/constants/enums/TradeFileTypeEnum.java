package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 对账文件类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/7/25
 */
@Getter
@AllArgsConstructor
public enum TradeFileTypeEnum {

    /**
     * 借款文件
     */
    LEND("借款文件"),
    /**
     * 还款文件
     */
    REPAY("还款文件"),
    /**
     * 逾期数据文件
     */
    OVER_DUE("逾期数据文件")
    
    ;
    
    private final String fileType;
}
