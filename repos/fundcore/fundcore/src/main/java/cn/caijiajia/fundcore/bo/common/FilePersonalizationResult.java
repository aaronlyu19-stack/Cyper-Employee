package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 标准化-文件个性化处理结果
 *
 * @author liuchenglong
 * @date 2022/07/26/13:51
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FilePersonalizationResult {

    /**
     * SUCCESS(成功), FAIL（失败）, PROCESS（已处理）
     */
    private StatusEnum status;
}
