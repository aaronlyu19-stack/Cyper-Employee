package cn.caijiajia.lendengine.bo;

import lombok.Data;

import java.util.Date;

/**
 * @Auther: houjun
 * @Date: 2018/10/28 12:35
 * @Description:
 */
@Data
public class CachedSeamlessResult {
    private String assetBank;
    private String assetProductId;
    private boolean blocked;
    /**
     * 计算时间
     */
    private Date calcTime;
}
