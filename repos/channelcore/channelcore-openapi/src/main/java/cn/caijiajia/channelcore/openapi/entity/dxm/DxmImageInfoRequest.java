package cn.caijiajia.channelcore.openapi.entity.dxm;

import lombok.*;

import java.io.Serializable;

/**
 * @author wuxiaoxing
 * @date 2023/7/28 15:54
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmImageInfoRequest implements Serializable {

    private static final long serialVersionUID = -1144654880443701951L;

    /**
     * 影像文件数据 ID
     */
    private String imageId;

}
