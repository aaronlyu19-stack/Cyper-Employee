package cn.caijiajia.channelcore.difference.tckj.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/10/27 16:50
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeeDetail {
    /**
     *  费用名称
     *  如：平台服务费
     */
    private String feeName;

    /**
     * 费用金额
     * 单位：分
     */
    private String fee;

    /**
     * 用户是否可选
     * 	0:可选；1:必选
     */
    private String isCancel;

    /**
     *  默认展示已选
     *  0:默认展示已选；1:默认展示未选
     */
    private String show;

    /**
     *  该费用说明
     *  对该费用的解释说明
     */
    private String desc;
}
