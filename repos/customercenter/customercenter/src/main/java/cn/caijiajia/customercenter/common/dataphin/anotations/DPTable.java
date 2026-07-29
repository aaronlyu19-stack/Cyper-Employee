package cn.caijiajia.customercenter.common.dataphin.anotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * dp对应的表属性
 *
 * @author 付晓飞
 * @date 2023/2/23 2:44 下午
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface DPTable {

//    [{"app":"dp","comment":"店铺销售记录","createdAt":1614563757000,"id":1022,"name":"LD_dqe_demo.fct_store_sales_rc_di",
//    "schema":"ads_exp","table":"ads_store_sales_rc_di","type":"FACT_LOGIC_TABLE","updatedAt":1645413267000}]

    /**
     * app
     */
    String app();

    /**
     * 表所在的schema
     */
    String schema();

    /**
     * 表名称
     */
    String table();

    /**
     * id
     */
    String id() default "";

    /**
     * 表注释
     */
    String comment() default "";

}
