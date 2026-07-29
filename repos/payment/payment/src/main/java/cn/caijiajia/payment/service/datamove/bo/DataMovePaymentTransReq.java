package cn.caijiajia.payment.service.datamove.bo;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author GengZhuozhuo
 * @date 2020-02-26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DataMovePaymentTransReq {

    /**
     * 单pod开始迁移id
     */
    private Long beginId;

    /**
     * 单pod迁移范围内最大id
     */
    private Long retainDataMaxId;

    @NotNull(message = "dataMaxId 待迁移数据范围不能为空")
    private Long dataMaxId;

    @NotNull(message = "dataBeginId 开始迁移最小id")
    private Long dataBeginId;

    @NotNull(message = "transType 交易类型不能为空")
    private TransType transType;

    /**
     * 交易结果
     */
    private TransResultStatus transResultStatus;

    /**
     * 每次迁移记录
     */
    @NotNull(message = "limit 每次迁移记录不能为空")
    private Integer limit = 2000;

    /**
     * 停止执行的时间
     */
    @NotBlank(message = "停止迁移时间不能为空, 时间格式：yyyy-MM-dd HH:mm")
    private String stopDate;

    /**
     * 每次循环间隔时间
     * 单位 毫秒
     */
    private Integer sleepTimes = 2000;

    /**
     * 当前分片数，内部使用
     */
    private Integer shardingItem;

    /**
     * 总片数，内部使用
     */
    private Integer shardingTotal;

}
