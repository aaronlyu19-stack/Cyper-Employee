package cn.caijiajia.channelcore.components.common.handle.item;

import lombok.Getter;
import lombok.Setter;

/**
 * 合同列表查询字段映射
 *
 * @author wangtaotao
 */
@Getter
@Setter
public class SceneAgreeFieldHandleVo {

    /**
     * 场景
     */
    private String scene;

    private Integer flowType;

    private String contractCode;

    private String channel;
}
