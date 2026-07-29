package cn.caijiajia.fundcore.util;

import cn.caijiajia.fundcore.bo.obtaindata.ObtainDateExpressionBo;
import cn.caijiajia.fundcore.enums.FetchEnum;
import lombok.Getter;

/**
 * 取数异常 在你的表达式 如{@link FetchEnum} 的SELF,SPEL 类似x.b.c的取数方式 如果x或b为空且 {@link ObtainDateExpressionBo}的 exist为空则会抛出异常
 * 因为兼容性原因这个类是RuntimeException 的子类
 */
public class ObtaionNullDataException extends RuntimeException {
    @Getter
    private String express;

    public ObtaionNullDataException(String message, Throwable cause,String express) {
        super(message, cause);
        this.express=express;
    }

    public ObtaionNullDataException(String message,String express) {
        super(message);
        this.express=express;
    }


}
