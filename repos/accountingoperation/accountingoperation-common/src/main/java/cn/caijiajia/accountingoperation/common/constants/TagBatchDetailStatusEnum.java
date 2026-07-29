package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 打批明细信息状态
 *
 * date 2019/12/6
 * time 下午5:40
 *
 * @author lizhuang
 */@Getter
@AllArgsConstructor
public enum TagBatchDetailStatusEnum {

    INIT("初始"), DONE("已发送"), FAILED("失败");

    private String desc;

}
