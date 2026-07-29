package cn.caijiajia.accountingoperation.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

import java.util.List;

/**
 * date 2019/8/6
 * time 下午5:42
 *
 * @author lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class QueryPlanListDto {
    private List<String> planNoList;
    @NotBlank
    private String uid;
}
