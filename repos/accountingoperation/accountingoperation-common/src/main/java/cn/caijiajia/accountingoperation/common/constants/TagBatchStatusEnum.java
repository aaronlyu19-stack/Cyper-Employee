package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 打批信息状态
 *
 * date 2019/12/6
 * time 下午5:40
 *
 * @author lizhuang
 */
@Getter
@AllArgsConstructor
public enum TagBatchStatusEnum {

    INIT("初始"), AUDIT("审核中"), APRROVED("通过"), REJECTED("拒绝"),DONE("完结"),;

    private String desc;

}
