package cn.caijiajia.accountingoperation.common.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yuyizhao
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CodeName {
  private String code;
  private String name;
  private List<CodeName> subs;


  public CodeName(String code, String name) {
    this.code = code;
    this.name = name;
  }
}
