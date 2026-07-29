package cn.caijiajia.fundcore.bo.setResult;

import lombok.*;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class SetResultReq {
    /**
     * 资方名
     */
    private String bank;
    /**
     * 资方包, 后面要增加
     */
    private String assetId;
    /**
     * 置结果状态
     */
    private String status;

    /**
     * 是否强制执行
     */
    private boolean force;

    /**
     * 原因
     */
    private String message;
    /**
     * 操作人
     */
    private String operator;
    /**
     * 置结果列表
     */
    private List<String> bizSerialList;

    /**
     * 用户UID列表
     */
    private List<String> uidList;

}