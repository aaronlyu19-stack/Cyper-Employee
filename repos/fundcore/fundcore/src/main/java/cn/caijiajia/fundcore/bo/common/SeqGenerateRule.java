package cn.caijiajia.fundcore.bo.common;

import lombok.Data;

/**
 * 序列号生成规则
 *
 * @Author wangjingyuan
 * @Date 2019-05-10 17:57
 * @Version 1.0
 **/
@Data
public class SeqGenerateRule {


    /**
     * 序列号前缀
     */
    private String prefix;

    /**
     * 日期格式
     */
    private String dateStyle;

    /**
     * 区分标识，用于区分资方的变态请求
     */
    private String difFlag;

    /**
     * 序列号长度
     */
    private Integer length;
}
