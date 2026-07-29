package cn.caijiajia.customercenter.customer.bo;

import lombok.Data;

/**
 * 功能: 客户影像变更配置
 *
 * @author 刘豪
 * @date 2025/9/17
 */

@Data
public class ImageQueryConfig {

    /**
     * 是否查询主信息
     */
    private boolean queryMainInfoSwitch = false;

    /**
     * 跳过包含“_”的影像字段
     */
    private boolean skipImgId = false;

    /**
     * 最大客户ID
     */
    private Integer maxId;

    /**
     * 最小客户ID
     */
    private Integer minId = 1;

    /**
     * 一次查询数据量
     */
    private Integer pageSize = 100;

    /**
     * 图片类型
     */
    private String imageType= "idcard";

    /**
     * redis 缓存时间,单位分钟
     */
    private Integer redisTimeOut =1440;

    /**
     * 是否关闭当前迁移任务
     */
    private boolean jobClose = true;

}
