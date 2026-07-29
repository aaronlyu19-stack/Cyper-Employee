package cn.caijiajia.channelcore.service.bo.access;

import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.facade.AbstractSerializable;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <pre>
 * 撞库策略入参
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/9/19
 */
@Getter
@Setter
public class AccessStrategyInBo extends AbstractSerializable {

    private static final long serialVersionUID = 4747945145449542230L;

    /**
     * 渠道名称
     */
    private String channel;
    /**
     * 撞库阶段
     * @see AccessStepEnum
     */
    private String accessStage;
    /**
     * 姓名
     */
    private String name;
    /**
     * 身份证号MD5
     */
    private String idNoMD5;
    /**
     * 手机号MD5
     */
    private String phoneNoMD5;
    /**
     * 轻资产资方数组
     */
    private List<String> fundList;

    /**
     * 降级时间（取conplus配置）
     */
    private String reduceTime;

    /**
     * 0点～6点前累计准入撞库总量(不固定是0-6点，根据conplus配置)
     */
    private String assessZeroFuseTotal;

    /**
     * 6点后～截止当前时间累计准入撞库总量(不固定是6点后，根据conplus配置)
     */
    private String assessSixFuseTotal;

}
