package cn.caijiajia.fundcore.bo.cert;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.bo.cert
 * @BelongsProject: fundcore
 * @Description：历史凭证转存执行bo
 * @date 3/24/23 2:02 PM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HistoryCertTransferExcBo {

    /**
     * 执行bank
     */
    private String excBank;

    /**
     * 历史执行一次执行多少天的数据
     */
    private Integer days;

    /**
     * 指定执行类型
     */
    private List<String> certType;

    /**
     * 指定执行日期（如果要补传某些天）
     */
    private List<String> excDay;

    /**
     * 是否删除redis的值
     */
    private boolean delRedisKey = false;
}
