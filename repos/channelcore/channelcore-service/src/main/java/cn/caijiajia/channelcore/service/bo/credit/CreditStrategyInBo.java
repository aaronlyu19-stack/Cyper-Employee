package cn.caijiajia.channelcore.service.bo.credit;

import cn.caijiajia.channelcore.facade.AbstractSerializable;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <pre>
 * 进件策略入参
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/9/19
 */
@Getter
@Setter
public class CreditStrategyInBo extends AbstractSerializable {

    private static final long serialVersionUID = -3687860912159161692L;

    /**
     * 渠道名称
     */
    private String channel;
    /**
     * 重撞库结果标签
     * Y 通过
     * N 拒绝
     */
    private String heightFlag;
    /**
     * 轻撞库结果标签
     * Y 通过
     * N 拒绝
     */
    private String lightFlag;
    /**
     * 轻撞库结果资方数组
     * 轻撞库通过必输入
     */
    private List<String> lightList;

}
