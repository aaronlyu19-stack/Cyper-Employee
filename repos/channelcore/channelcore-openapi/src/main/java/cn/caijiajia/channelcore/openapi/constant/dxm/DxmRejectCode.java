package cn.caijiajia.channelcore.openapi.constant.dxm;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/7/25 17:03
 */
@Getter
@AllArgsConstructor
public enum DxmRejectCode {
    R0001("R0001", "实名鉴权拒绝"),
    R0002("R0002", "人脸识别分拒绝"),
    R0003("R0003", "欺诈策略拒绝"),
    R0004("R0004", "内部黑名单"),
    R0005("R0005", "外部黑名单"),
    R0006("R0006", "准入政策拒绝"),
    R0007("R0007", "逾期风险拒绝"),
    R0008("R0008", "风险评分拒绝"),
    R0009("R0009", "征信评分拒绝"),
    R0011("R0011", "多头申请拒绝"),
    R0012("R0012", "额度拒绝"),
    R0013("R0013", "资金方拒绝"),
    R0014("R0014", "职业类型拒绝"),
    R0015("R0015", "工作所在地拒绝"),
    R0016("R0016", "地址准入拒绝"),
    R0017("R0017", "其他原因拒绝"),
    ;
    private final String code;
    private final String msg;
}
