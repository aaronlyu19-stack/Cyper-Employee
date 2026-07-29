package cn.caijiajia.payment.service.common;

import cn.caijiajia.payment.common.constant.DictCodeEnum;

/**
 * 字典service
 * @version 1.0.0
 * @date 2021/11/4
 */
public interface IDictService {
    /**
     * 获取业务处理码code对应的hbCode
     * @param dictCode 字典配置编码
     * @param code 处理响应码
     * @return 字典条目编码，即数禾标准码
     */
    Integer getHbCode(String dictCode,String code);

    /**
     * 获取业务处理码对应的hbCode
     * @param dictCodeEnum 字典配置枚举 如果配置枚举是空的，使用未知状态的hbCode
     *                     ，即{@link cn.caijiajia.payment.common.enums.BizResponseCodeEnum#UNKNOWN_RESULT}
     * @param code 处理响应码
     * @return hbCode
     */
    Integer getHbCode(DictCodeEnum dictCodeEnum,String code);
}
