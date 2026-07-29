package cn.caijiajia.lendengine.service.transdata.dataclean.dto;

import lombok.Data;

/**
 * 借款所在地数据保存DTO
 *
 * @author 张能华
 * @date 2025/8/11 11:34
 */
@Data
public class LendLocationDataSaveDto {
    private Long id;//t_extension的id
    private String lendLocation;//借款所在地
}
