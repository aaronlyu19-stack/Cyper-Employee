package cn.caijiajia.channelcore.difference.skzx.entity.webvo;

import cn.caijiajia.channelcore.facade.Request;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;


/**
 * 360数科智信公共请求参数
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkzxRequestWrapper implements Request, Serializable {

    private static final long serialVersionUID = -4583120941354133339L;
    /**
     * 方法
     * 对应业务接口方法名
     */
    @NotEmpty(message = "方法名不能为空")
    private String method;
    /**
     * 合作方编码
     * 智信引擎分配的合作方编码
     */
    @NotEmpty(message = "合作方编码不能为空")
    private String partner;
    /**
     * 签名
     * 请求方对数据的签名
     */
    @NotEmpty(message = "签名不能为空")
    private String sign;
    /**
     * 密文业务数据
     */
    @NotEmpty(message = "业务数据不能为空")
    private String data;
    /**
     * 是否经过加密
     * Y:加密，N:不加密
     */
    @NotEmpty(message = "加密标识不能为空")
    private String encFlag;
    /**
     * 解密key
     */
    private String encKey;
    /**
     * 解密算法分类
     * DES/AES,默认DES
     */
    private String encType;
    /**
     * 压缩标识
     * 数据是否采用gzip压缩
     * Y：压缩，N：不压缩
     */
    @NotEmpty(message = "压缩标识不能为空")
    private String cmp;
    /**
     * 请求时间
     * 请求发出时毫秒数
     */
    @NotEmpty(message = "请求时间不能为空")
    private String ct;

}
