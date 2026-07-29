package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Redis SCAN 扫描结果封装类
 *
 * @author huanghao
 * @date 2026/1/7
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RedisScanResultBo {

    /**
     * 当前次扫描是否成功
     */
    private Boolean scanSuccess;

    /**
     * 当前游标位置
     */
    private String cursor;

    /**
     * 扫描到的 Redis Keys 集合
     */
    private List<String> keys;
}
