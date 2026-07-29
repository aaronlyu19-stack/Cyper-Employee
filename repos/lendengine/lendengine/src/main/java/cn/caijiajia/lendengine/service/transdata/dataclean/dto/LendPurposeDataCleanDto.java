package cn.caijiajia.lendengine.service.transdata.dataclean.dto;

import lombok.Data;

/**
 *   lend_purpose表清洗
 *
 * @author 张能华
 * @date 2025/8/11 11:45
 */
@Data
public class LendPurposeDataCleanDto {
     private Long id;//lendApply表主键
     private String lendPurpose;//调整为1-9
}
