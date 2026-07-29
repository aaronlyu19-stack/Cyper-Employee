package cn.caijiajia.customercenter.base.resp.customer;

import lombok.Data;

/**
 * 客户教育信息
 *
 * @author 付晓飞
 * @date 2024/7/1 下午6:41
 */
@Data
public class CustomerEducationDto {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 客户ID
     */
    private String customerNo;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 学历
     */
    private String academic;

    /**
     * 学位
     */
    private String degree;

    /**
     * 专业
     */
    private String major;

    /**
     * 毕业院校
     */
    private String school;

    /**
     * 教育性质
     */
    private String schoolSystem;

    /**
     * 学历证书影像件ID
     */
    private String educationImgId;

}