package cn.caijiajia.fundcore.bo.clearing;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ClearingFixJobBo {

    private String bank;

    private List<String> stageOrderNoList;

    private Integer fundStatus;

    private String startDate;

    private String endDate;
}
