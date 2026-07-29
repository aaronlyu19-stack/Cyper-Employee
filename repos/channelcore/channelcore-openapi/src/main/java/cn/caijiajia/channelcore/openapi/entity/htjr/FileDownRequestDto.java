package cn.caijiajia.channelcore.openapi.entity.htjr;

import lombok.*;

import java.util.List;

/**
 * 联系人信息
 * @author xiayu
 * @date 2024/5/11 18:30
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileDownRequestDto {

    /**
     * 图片、文件地址
     */
    private List<String> fileUrls;

    /**
     * 用户id
     */
    private String userId;

}
