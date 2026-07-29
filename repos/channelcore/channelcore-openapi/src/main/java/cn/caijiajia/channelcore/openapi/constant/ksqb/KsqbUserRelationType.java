package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 联系人类型
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbUserRelationType {
    FATHER("父亲"),
    MOTHER("母亲"),
    BROTHER("兄弟"),
    SISTER("姐妹"),
    SPOUSE("配偶"),
    CLASSMATE("同学"),
    COLLEAGUE("同事"),
    FRIEND("朋友"),
    OTHER("其他"),
    CHILDREN("子女"),
    ;

    private String desc;

}
