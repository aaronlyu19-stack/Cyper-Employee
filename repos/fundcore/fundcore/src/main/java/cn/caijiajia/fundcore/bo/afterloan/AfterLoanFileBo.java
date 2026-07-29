package cn.caijiajia.fundcore.bo.afterloan;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 *  @desc  ：贷后文件 入参 
 *  @auth  ：mickey 
 *  @date  ：2023/2/3
 **/
@AllArgsConstructor
@NoArgsConstructor
@Data
public class AfterLoanFileBo {

    /**
     * 文件类型 AfterLoanFileType
     */
    private List<String> fileGenType;

    private String bank;

    private List<String> execDateList;

    /**
     * 是否为区间日期
     */
    private Integer ifSection = 0;

}
