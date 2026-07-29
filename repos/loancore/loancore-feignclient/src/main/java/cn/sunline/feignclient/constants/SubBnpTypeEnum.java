package cn.sunline.feignclient.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * term余额子成分枚举
 *
 * @author wangtaotao
 * @date 2020/4/20
 */
@AllArgsConstructor
@Getter
public enum SubBnpTypeEnum {

    /**
     * 担保费切点以内
     */
    GUARANTEE_FEE_IN("GUARANTEE_FEE_IN", "担保费切点以内"),
    /**
     * 担保费切点以外
     */
    GUARANTEE_FEE_OUT("GUARANTEE_FEE_OUT", "担保费切点以外"),

    ;

    private String bnpType;

    private String bnpName;
}
