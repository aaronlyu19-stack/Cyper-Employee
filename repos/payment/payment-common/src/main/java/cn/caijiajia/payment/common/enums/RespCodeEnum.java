package cn.caijiajia.payment.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应码管理
 */
@AllArgsConstructor
@Getter
public enum RespCodeEnum {
    SUCCESS("00000", "SUCCESS"),

    ERR_UPLOAD_FILE("00001", "文件上传异常"),

    ERR_FILE_NOT_EXISTS("00002", "文件不存在"),

    ERR_FILE_READ_ERROR("00003", "文件读取错误"),

    ERR_FILE_CONTENT_ERROR("00004", "文件内容错误"),

    ERR_UPDATE_FAIL("00005", "更新失败，请检查参数"),

    ERR_IMPORT_RULE_NOT_EXIST("00006", "导入规则不存在"),

    ERR_ACCOUNT_ID_INFO_NOT_EXIST("00007", "未找到有效的银行账号信息"),

    ERR_IMPORT_RULE_NOT_ENABLE("00008", "导入规则未启用"),

    ERR_IMPORT_RULE_DB_DATA_NOT_ENABLE("00009", "未找到符合条件的规则信息"),

    ERR_IMPORT_RULE_FILE_HEAD_NOT_MATCH("00010", "未找到可用模版规则，请先添加模板规则"),

    ERR_TRANS_INFO_FILE_PARAMETERS("00011", "参数值不合法"),

    ERR_FILE_CONTENT_IS_EMPTY_ERROR("00012", "文件内容错误"),

    ERR_FILE_EXIST_PROCESSING_BPM_ERROR("00013", "待修改配置存在审批中的流程，请到bpm工单查询"),

    ERR_FILE_SIZE_MAX_LIMIT("00014", "文件上传错误，文件大小超过最大【10M】限制"),


    ERROR("99999", "未知错误");

    // 码值
    private final String code;
    // 错误码描述
    private final String desc;


}
