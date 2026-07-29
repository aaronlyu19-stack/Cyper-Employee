package cn.caijiajia.hbloandeal.bo.card;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 一键绑卡配置类
 *
 * @author sjh
 * @date 2022/1/18 6:26 PM
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuickBindCommonCardConfig {
    @ApiModelProperty("页面回调地址")
    private String pageUrl;

    @ApiModelProperty("延迟时间(单位毫秒)")
    private Long delayTime;

    @ApiModelProperty("银行列表缓存时间(单位毫秒)")
    private Long bankListCacheTime;

    @ApiModelProperty("获取锁等待时间(单位:秒)")
    private Long bindCardLockWaitTime;

    @ApiModelProperty("锁失效时间(单位:秒")
    private Long bindCardLockLeastTime;

    @ApiModelProperty("查询失败重试次数")
    private Integer queryRetryCount;

    @ApiModelProperty("重试等待时间")
    private Long queryRetryWaitTime;
}
