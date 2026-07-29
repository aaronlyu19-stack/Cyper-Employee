package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum RebuildAuditStatusEnum {

    INIT("初始"), ACCOUNTING_RE_CHECK("账务复核"), ACCOUNTING_AUDITED("账务审核"),ADJUST_SUCCESS("调整成功");


    private String desc;

}
