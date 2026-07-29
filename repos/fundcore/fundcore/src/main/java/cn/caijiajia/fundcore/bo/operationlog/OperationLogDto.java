package cn.caijiajia.fundcore.bo.operationlog;

import cn.caijiajia.fundcore.enums.OperationLogBizTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author MJC
 * @create 2021/8/12
 * @desc 操作日志 DTO
 **/
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class OperationLogDto {
    /**
     * 操作类型
     */
    private OperationLogBizTypeEnum bizType;

    /**
     * id
     */
    private Long id;

    /**
     * 资方
     */
    private String fund;

    /**
     * 业务编号
     */
    private String uid;
    /**
     * 创建时间
     */
    private Date operationDate;
    /**
     * 调整后的值
     */
    private String value;


    /**
     * 业务请求号
     */
    private String bizSerial;

    /**
     * 之前的值
     */
    private String beforeValue;

    /**
     * 处理状态 00 通知资方无返回，01 通知资方成功，02 资方回调成功 调额成功，03 资方回调成功 调额被拒绝
     */
    private String dealType;
    /**
     * 更新属性字段名
     */
    private String propertyName;

    /**
     * 资金包
     */
    private String assetId;
    /**
     * 授信详情
     */
    private String requestInfo;
    /**
     * 业务请求号
     */
    private String rsv1;
    /**
     * 业务请求号
     */
    private String rsv2;
    /**
     * 业务请求号
     */
    private String rsv3;
}
