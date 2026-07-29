package cn.caijiajia.channelcore.difference.tcfq.entity;

import cn.caijiajia.channelcore.difference.tcfq.constants.ResCode;
import lombok.*;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * <pre>
 * 甜橙分期请求头
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/2
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TcfqRequestHeader implements Serializable {
    private static final long serialVersionUID = 8831903443675061763L;

    /**
     * 报文版本号
     * 0100
     * 对于同一交易应答与请求版本号始终一致
     */
    @NotBlank(message = "报文版本号不能为空")
    private String version;
    /**
     * 测试标记
     * 发起方填写
     * 0：非测试交易
     * 1：测试交易
     */
    @NotBlank(message = "报文版本号不能为空")
    private String testFlag;
    /**
     * 交易代码
     */
    @NotBlank(message = "交易代码不能为空")
    private String activityCode;
    /**
     * 交易动作代码
     * 0：请求
     * 1：应答
     */
    @NotBlank(message = "交易动作代码不能为空")
    private String actionCode;
    /**
     * 发起方系统
     */
    @NotBlank(message = "发起方系统不能为空")
    private String reqSys;
    /**
     * 发起方渠道
     */
    private String reqChannel;
    /**
     * 发起方交易流水号
     */
    @NotBlank(message = "发起方交易流水号不能为空")
    private String reqTransID;
    /**
     * 发起方交易日期
     * 取值格式为YYYYMMDD。发起方交易日期（按照发起方的对账日，有可能与发起方时间戳中的日期不一致）
     */
    @NotBlank(message = "发起方交易流水号不能为空")
    private String reqDate;
    /**
     * 发起方时间戳
     * 发起方发起交易的具体时间戳（基于发起方系统时间），格式为YYYYMMDDHHMMSS
     */
    @NotBlank(message = "发起方交易流水号不能为空")
    private String reqDateTime;
    /**
     * 接收方系统
     * 交易动作代码为1是必填
     */
    private String rcvSys;
    /**
     * 接收方交易流水号
     * 交易动作代码为1是必填
     */
    private String rcvTransID;
    /**
     * 接收方交易日期
     * 交易动作代码为1是必填
     */
    private String rcvDate;
    /**
     * 接收方时间戳
     * 交易动作代码为1是必填
     */
    private String rcvDateTime;
    /**
     * 应答/错误代码
     * 交易动作代码为1是必填,010A00代表成功，其他代表失败
     */
    private String rspCode;
    /**
     * 应答/错误描述
     * 交易动作代码为1是必填
     */
    private String rspDesc;

}
