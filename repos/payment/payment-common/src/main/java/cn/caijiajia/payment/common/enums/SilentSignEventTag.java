package cn.caijiajia.payment.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 静默签约事件阶段标记
 * @version 1.0.0
 * @date 2021/11/24
 */
@Getter
@AllArgsConstructor
public enum SilentSignEventTag {
    INIT("初始化"),
    STORED_SIGN_DATA("签约数据已保存到DB"),
    GENERATED_SIGN_FILE("签约文件已生成"),
    UPLOADED_SIGN_FILE("已提交签约文件至渠道方"),
    DOWNLOADED_SIGN_FILE("已从渠道方下载签约文件"),
    UPDATED_SIGN_RESULT("已解析并更新签约结果"),
    ;
    private String desc;
}
