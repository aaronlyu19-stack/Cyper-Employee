package cn.caijiajia.fundcore.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HtFixImageBo {


    private String bizKey;

    private List<String> orderNoList;

    private List<String> bizDate;
}

