package cn.caijiajia.lendengine.lendapply.bizflow.definition;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Service;

import java.lang.annotation.*;

/**
 * @author liMingLiang
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Service
public @interface BizFlowModule {

    /**
     * bizFlow节点名枚举，包括较为丰富的节点描述信息
     */
    @AliasFor("value")
    BizFlowDeclarationEnum name() default BizFlowDeclarationEnum.DEFAULT;

    @AliasFor("name")
    BizFlowDeclarationEnum value() default BizFlowDeclarationEnum.DEFAULT;
}
