package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: 黄昊
 * @date: 2026/1/7 1:56 PM
 * @description: todo
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RedisClearParamsBo {


    /**
     * 清理开关
     */
    private Integer clearSwitch = 0;

    /**
     * 清理的redis key前缀
     */
    private String prefix;

    /**
     * 一次job执行清理的条数
     */
    private Integer clearNumber = 1000;

    /**
     * 每次清理完成后sleep的毫秒数
     */
    private Integer sleepTime = 1000;

    /**
     * 一次命令删除的key数量
     */
    private Integer onceDeleteNumber = 500;

    /**
     * 指定扫描游标，用于手动执行job补偿时使用
     */
    private String scanCursor;

    /**
     * 是否使用Unlink清除
     */
    private Boolean useUnlink;

}
