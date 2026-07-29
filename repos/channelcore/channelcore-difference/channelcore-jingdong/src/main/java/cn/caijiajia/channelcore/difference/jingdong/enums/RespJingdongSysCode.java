package cn.caijiajia.channelcore.difference.jingdong.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author caijiajia
 */
@Getter
@AllArgsConstructor
public enum RespJingdongSysCode {

    SUCCESS("00000", "响应成功"),
    SYS00001("SYS00001", "参数不能为空"),
    SYS00002("SYS00002", "参数格式不正确 "),
    SYS00003("SYS00003", "系统异常"),

    INV00001("INV00001", "失败"),
    INV40011("INV40011", "其他支付失败原因"),

    INV50001("INV50001", "结清证明文件生成失败"),
    INV50002("INV50002", "结清证明文件生成中"),
    ;
    /**
     * 响应码
     **/
    private final String code;
    /**
     * 描述
     **/
    private final String msg;

}
